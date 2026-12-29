# Modelli AI locali

Progress 1 Percent usa due reti ONNX indipendenti eseguite sul dispositivo: nessun account, nessuna chiave API e nessuna dipendenza da AI cloud per funzionare. Dalla `v3.1.0` la UI dell'assistente AI esterno è stata rimossa; tutti i dettagli su privacy e backup sono in [PRIVACY.md](PRIVACY.md).

| Modello | File | Scopo | Distribuzione |
|---------|------|-------|---------------|
| Swin Transformer Food-101 Q4 | `swin_food101_q4.onnx` | foto → piatto e confidenza | Incluso nell'APK (`60.448.784` byte, ~58 MB, 100% offline) |
| Macro estimator | `macro_estimator.onnx` | piatto/nome → calorie, macronutrienti e porzione | Incluso nell'APK (`7.398.723` byte, ~7 MB) |

Dalla versione **1.6.0** il modello Food-101 usa la variante ufficiale quantizzata **Q4 (`MatMulNBits`)** da ~58 MB (invece dei vecchi pesi FP32 da ~336 MiB rimossi dalla build): funziona **subito 100% offline** al primo scatto senza alcun download aggiuntivo, mantenendo l'APK di release compatto (~92 MB).

---

## 1. Riconoscimento alimentare

### Specifiche

| Proprietà | Valore |
|-----------|--------|
| Rete | Swin Transformer (tiny), fine-tuned su Food-101 |
| Formato | ONNX Q4 (`MatMulNBits`) |
| Dimensione | 60.448.784 byte (~57,6 MiB) |
| Input | `pixel_values`, float32 `[1, 3, 224, 224]` |
| Output | `logits`, float32 `[1, 101]` |
| Preprocessing | RGB, resize 224×224, `/255`, normalizzazione ImageNet |
| Runtime | `com.microsoft.onnxruntime:onnxruntime-android:1.23.2` |
| Implementazione | `app/src/main/java/com/progressone/nativeapp/foodvision/Food101Classifier.kt` |

La sorgente è il repository Hugging Face
[`onnx-community/swin-finetuned-food101-ONNX`](https://huggingface.co/onnx-community/swin-finetuned-food101-ONNX),
distribuito con licenza Apache-2.0. L'URL usato dallo script e dalla CI è:

```text
https://huggingface.co/onnx-community/swin-finetuned-food101-ONNX/resolve/e5e50bfc6425aa546f3b4421ca8bd79d0dd610b8/onnx/model_q4.onnx
```

La revisione Hugging Face `e5e50bfc6425aa546f3b4421ca8bd79d0dd610b8` è fissa: il
download non dipende da un branch `main` mutabile.

### Integrità del file

Il file escluso da Git è:

```text
app/src/main/assets/swin_food101_q4.onnx
```

La CI controlla sia la dimensione sia lo SHA-256:

| Proprietà | Valore |
|-----------|--------|
| Dimensione attesa | 60.448.784 byte |
| SHA-256 | `acfbf2d19eed6c5ede07c8d50c08f53efbaf2808ca74c144c154b6ba50db2881` |

Verifica manuale:

```bash
printf '%s  %s\n' \
  'acfbf2d19eed6c5ede07c8d50c08f53efbaf2808ca74c144c154b6ba50db2881' \
  'app/src/main/assets/swin_food101_q4.onnx' | sha256sum --check --strict
```

Il binario **non deve essere aggiunto al repository**; viene scaricato localmente e in CI da `./scripts/download_food_model.sh`.

### Preprocessing

1. decodifica della foto e correzione dell'orientamento EXIF;
2. resize bilineare a 224 × 224 pixel;
3. conversione in RGB e divisione di ogni canale per 255;
4. sottrazione delle medie ImageNet `(0.485, 0.456, 0.406)`;
5. divisione per le deviazioni standard `(0.229, 0.224, 0.225)`;
6. composizione del tensore float32 NCHW.

I logit ricevono una softmax; le quattro classi con confidenza più alta vengono proposte all'utente come suggerimenti.

### Etichette

`app/src/main/assets/food101_labels.txt` contiene 101 nomi di classe nello stesso ordine di `id2label` del `config.json` del modello.

### Preparazione su disco

Al primo utilizzo l'asset viene copiato in `context.noBackupFilesDir`:
1. scrittura temporanea come `swin_food101_q4.onnx.part`;
2. verifica di dimensione e SHA-256;
3. rinomina atomica;
4. apertura della sessione ONNX tramite path con memory mapping.

---

## 2. Stima di calorie e macronutrienti

| Proprietà | Valore |
|-----------|--------|
| Rete | feed-forward MLP, 3 livelli hidden `512 / 256 / 128`, ReLU |
| Formato | ONNX |
| Dimensione | 7.398.723 byte (~7 MiB) |
| SHA-256 | `a4c7ed6e196051d40b137b1277148ebd2c2d9b87f04d25ce5aeb42a2a351de26` |
| Input | `features`, float32 `[1, 2149]` |
| Output | `nutrition_per100g`, float32 `[1, 4]`; `portion_grams`, float32 `[1, 1]` |
| Runtime | `com.microsoft.onnxruntime:onnxruntime-android:1.23.2` |
| Implementazione | `app/src/main/java/com/progressone/nativeapp/foodvision/MacroModel.kt` |

Le 2.149 feature deterministiche (`unigrammi`, `bigrammi`, `trigrammi`, one-hot Food-101) sono verificate da `MacroModelFeatureTest.kt`.

---

## 3. ML Kit on-device

- **Barcode scanning** (`com.google.mlkit:barcode-scanning:17.3.0`): scansione codici a barre alimentare in locale (con cache LRU offline).
- **Subject segmentation** (`play-services-mlkit-subject-segmentation:16.0.0-beta1`): scontorno foto capi guardaroba.
- **Text recognition OCR** (`play-services-mlkit-text-recognition:19.0.1`): lettura display macchine in Gym, import offline di schede PDF/cartacee (`WorkoutPlanOcrParser.extractFromPdf()`) e fallback OCR per PDF Cultura.

---

## 4. Fallback e sicurezza

- Se un modello ONNX non può essere preparato, l'app mantiene l'inserimento manuale, la tabella locale `FoodDatabase.kt` e il catalogo italiano `ItalianFoodCatalog.kt` (269 alimenti).
- I file del modello visivo restano in `noBackupFilesDir`.
- Nessuna foto o record personale lascia il dispositivo per l'inferenza locale. Le uniche richieste esterne attive (meteo Open-Meteo e lookup codice a barre Open Food Facts, solo HTTPS) sono descritte in [PRIVACY.md](PRIVACY.md).
