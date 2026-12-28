#!/usr/bin/env python3
"""Safe zero-dependency multi-backend LLM delegation helper for Progress 1 Percent.

Supports:
  - local       (on-demand llama.cpp Qwen4-35B-H4-E8 on 127.0.0.1:8080)
  - nvidia      (NVIDIA NIM OpenAI-compatible cloud endpoint; public prompts only)
  - freellmapi  (local FreeLLMAPI router on 127.0.0.1:3001; public prompts only)

Safety guarantees for local Qwen:
  - Serializes local requests with an exclusive fcntl.flock lock
  - Checks /proc/meminfo MemAvailable >= min_free_mem_mb before calling local
  - Refuses local calls while GradleDaemon or Android Emulator (qemu-system) runs
  - Sends chat_template_kwargs.enable_thinking=false and strips <think> blocks
  - Never prints, echoes, or writes API keys to stdout/stderr
"""
import argparse
import fcntl
import json
import os
import re
import subprocess
import sys
import urllib.error
import urllib.request
from pathlib import Path

CONFIG_PATH = Path(__file__).with_name("qwen_delegate.json")
ENV_PATH = Path.home() / ".config" / "nvidia-nim" / "env"
THINK_RE = re.compile(r"<think>.*?</think>\s*", re.DOTALL | re.IGNORECASE)


def load_config() -> dict:
    return json.loads(CONFIG_PATH.read_text(encoding="utf-8"))


def load_env_file() -> dict[str, str]:
    values: dict[str, str] = {}
    if ENV_PATH.is_file():
        for raw_line in ENV_PATH.read_text(encoding="utf-8").splitlines():
            line = raw_line.strip()
            if not line or line.startswith("#") or "=" not in line:
                continue
            k, v = line.split("=", 1)
            values[k.strip()] = v.strip().strip('"').strip("'")
    return values


def available_mem_mb() -> int:
    try:
        for line in Path("/proc/meminfo").read_text(encoding="utf-8").splitlines():
            if line.startswith("MemAvailable:"):
                kb = int(line.split()[1])
                return kb // 1024
    except Exception:
        return -1
    return -1


def running_blocked_processes(blocked: list[str]) -> list[str]:
    found: list[str] = []
    try:
        out = subprocess.run(
            ["ps", "-eo", "args="], capture_output=True, text=True, timeout=5
        ).stdout
        for needle in blocked:
            if any(needle in line and "qwen_delegate" not in line for line in out.splitlines()):
                found.append(needle)
    except Exception:
        pass
    return found


def resolve_provider_creds(name: str, cfg: dict, file_env: dict[str, str]) -> tuple[str, str, str]:
    spec = cfg["providers"][name]
    base_url = (
        os.environ.get(f"{name.upper()}_BASE_URL")
        or (os.environ.get("LOCAL_LLM_BASE_URL") if name == "local" else None)
        or (file_env.get("LOCAL_LLM_BASE_URL") if name == "local" else None)
        or file_env.get(f"{name.upper()}_BASE_URL")
        or spec["base_url"]
    ).rstrip("/")
    model = (
        (os.environ.get("LOCAL_LLM_MODEL") or file_env.get("LOCAL_LLM_MODEL"))
        if name == "local"
        else None
    ) or spec["model"]
    key_var = spec["api_key_env"]
    api_key = os.environ.get(key_var) or file_env.get(key_var, "")
    return base_url, model, api_key


def strip_thinking(text: str) -> str:
    return THINK_RE.sub("", text).strip()


def http_json(method: str, url: str, api_key: str, payload: dict | None, timeout: int) -> dict:
    headers = {"Accept": "application/json"}
    if api_key:
        headers["Authorization"] = f"Bearer {api_key}"
    data = None
    if payload is not None:
        headers["Content-Type"] = "application/json"
        data = json.dumps(payload).encode("utf-8")
    req = urllib.request.Request(url, data=data, headers=headers, method=method)
    with urllib.request.urlopen(req, timeout=timeout) as resp:
        return json.loads(resp.read().decode("utf-8"))


def cmd_health(cfg: dict, file_env: dict[str, str]) -> int:
    mem_mb = available_mem_mb()
    min_mb = cfg["safety"]["min_free_mem_mb"]
    blocked = running_blocked_processes(cfg["safety"]["blocked_processes_for_local"])
    report = {
        "mem_available_mb": mem_mb,
        "min_free_mem_mb": min_mb,
        "local_safe_now": (mem_mb >= min_mb) and not blocked,
        "blocked_processes": blocked,
        "providers": {},
    }
    for name, spec in cfg["providers"].items():
        base_url, model, api_key = resolve_provider_creds(name, cfg, file_env)
        has_key = bool(api_key) or not spec["require_key"]
        report["providers"][name] = {
            "base_url": base_url,
            "model": model,
            "configured": has_key,
            "private_allowed": name == "local",
        }
    print(json.dumps(report, indent=2))
    return 0


def invoke_provider(
    name: str,
    cfg: dict,
    file_env: dict[str, str],
    prompt: str,
    system: str | None,
    model_override: str | None,
    temperature: float,
    max_tokens: int,
    timeout: int,
    raw: bool,
) -> str:
    spec = cfg["providers"][name]
    base_url, default_model, api_key = resolve_provider_creds(name, cfg, file_env)
    model = model_override or default_model
    if spec["require_key"] and not api_key:
        raise RuntimeError(f"Provider '{name}' missing API key ({spec['api_key_env']})")

    messages = []
    if system:
        messages.append({"role": "system", "content": system})
    messages.append({"role": "user", "content": prompt})

    payload: dict = {
        "model": model,
        "messages": messages,
        "temperature": temperature,
        "max_tokens": max_tokens,
    }
    if spec.get("disable_thinking"):
        payload["chat_template_kwargs"] = {"enable_thinking": False}

    def _call() -> dict:
        return http_json("POST", f"{base_url}/chat/completions", api_key, payload, timeout)

    if name == "local":
        min_mb = cfg["safety"]["min_free_mem_mb"]
        mem_mb = available_mem_mb()
        if mem_mb < min_mb:
            raise RuntimeError(
                f"Refusing local Qwen call: MemAvailable {mem_mb} MiB < guard {min_mb} MiB"
            )
        blocked = running_blocked_processes(cfg["safety"]["blocked_processes_for_local"])
        if blocked:
            raise RuntimeError(
                f"Refusing local Qwen call while heavy process(es) active: {', '.join(blocked)}"
            )
        lock_path = cfg["safety"]["lock_file"]
        with open(lock_path, "w", encoding="utf-8") as lock_file:
            fcntl.flock(lock_file.fileno(), fcntl.LOCK_EX)
            try:
                res = _call()
            finally:
                fcntl.flock(lock_file.fileno(), fcntl.LOCK_UN)
    else:
        res = _call()

    if raw:
        return json.dumps(res, ensure_ascii=False, indent=2)
    msg = res["choices"][0]["message"]
    content = strip_thinking(msg.get("content") or "")
    if not content:
        raise RuntimeError(f"Provider '{name}' returned empty content (finish={res['choices'][0].get('finish_reason')})")
    return content


def main() -> int:
    cfg = load_config()
    file_env = load_env_file()

    parser = argparse.ArgumentParser(description="Safe multi-backend LLM delegation CLI")
    parser.add_argument("--health", action="store_true", help="Report RAM guard & configured providers")
    parser.add_argument(
        "--provider",
        choices=("auto", "local", "nvidia", "freellmapi"),
        default="auto",
        help="Target backend (default: auto)",
    )
    parser.add_argument(
        "--privacy",
        choices=("private", "public"),
        default="private",
        help="Data sensitivity; 'private' strictly allows local only (default: private)",
    )
    parser.add_argument("--model", help="Optional model override")
    parser.add_argument("--system", help="Optional system prompt")
    parser.add_argument("--prompt", help="User prompt (reads stdin if omitted)")
    parser.add_argument("--temperature", type=float, default=cfg["default_temperature"])
    parser.add_argument("--max-tokens", type=int, default=cfg["default_max_tokens"])
    parser.add_argument("--timeout", type=int, default=cfg["default_timeout_sec"])
    parser.add_argument("--raw", action="store_true", help="Emit full JSON response")
    args = parser.parse_args()

    if args.health:
        return cmd_health(cfg, file_env)

    prompt = args.prompt if args.prompt is not None else sys.stdin.read()
    if not prompt.strip():
        print("ERROR: empty prompt", file=sys.stderr)
        return 2

    if args.privacy == "private":
        if args.provider not in ("auto", "local"):
            print("ERROR: privacy=private strictly forbids cloud/router providers", file=sys.stderr)
            return 2
        candidates = ["local"]
    elif args.provider == "auto":
        candidates = ["freellmapi", "nvidia", "local"]
    else:
        candidates = [args.provider]

    errors: list[str] = []
    for candidate in candidates:
        spec = cfg["providers"][candidate]
        _, _, api_key = resolve_provider_creds(candidate, cfg, file_env)
        if spec["require_key"] and not api_key:
            errors.append(f"{candidate}: unconfigured ({spec['api_key_env']} empty)")
            continue
        try:
            out = invoke_provider(
                candidate, cfg, file_env, prompt, args.system,
                args.model, args.temperature, args.max_tokens, args.timeout, args.raw
            )
            print(out)
            return 0
        except urllib.error.HTTPError as exc:
            body = exc.read().decode("utf-8", errors="replace")[:300]
            errors.append(f"{candidate}: HTTP {exc.code} {body}")
        except Exception as exc:
            errors.append(f"{candidate}: {exc}")

    print("ERROR: all candidate providers failed:\n  - " + "\n  - ".join(errors), file=sys.stderr)
    return 1


if __name__ == "__main__":
    raise SystemExit(main())
