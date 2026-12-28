package com.progressone.nativeapp.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.progressone.nativeapp.data.GymDefaults
import com.progressone.nativeapp.data.LocalStore
import org.json.JSONArray
import org.json.JSONObject

internal data class GymSet(val reps: Int, val weight: Double, val done: Boolean)
internal data class GymExercise(val name: String, val rest: Int, val bodyweight: Boolean, val sets: List<GymSet>)

/** The complete active-session state that must survive configuration changes. */
internal data class GymSessionState(
    val templateJson: String,
    val exercises: List<GymExercise>,
    val elapsedSeconds: Int,
    val restRemaining: Int,
    val photo: String = ""
)

/**
 * JSON-only codec for the active workout. Keeping this independent of Compose and Android
 * makes the saveable state easy to verify and prevents accidental loss of set progress.
 */
internal object GymSessionStateCodec {
    fun encode(state: GymSessionState): String = JSONObject().apply {
        put("template", state.templateJson)
        put("elapsedSeconds", state.elapsedSeconds)
        put("restRemaining", state.restRemaining)
        if (state.photo.isNotBlank()) put("photo", state.photo)
        put("exercises", JSONArray().apply {
            state.exercises.forEach { exercise ->
                put(JSONObject().apply {
                    put("name", exercise.name)
                    put("rest", exercise.rest)
                    put("bodyweight", exercise.bodyweight)
                    put("sets", JSONArray().apply {
                        exercise.sets.forEach { set ->
                            put(JSONObject().apply {
                                put("reps", set.reps)
                                put("weight", set.weight)
                                put("done", set.done)
                            })
                        }
                    })
                })
            }
        })
    }.toString()

    fun decode(encoded: String): GymSessionState? = runCatching {
        val root = JSONObject(encoded)
        val templateJson = root.getString("template")
        JSONObject(templateJson)
        val exerciseArray = root.optJSONArray("exercises") ?: JSONArray()
        val exercises = (0 until exerciseArray.length()).mapNotNull { exerciseIndex ->
            val exercise = exerciseArray.optJSONObject(exerciseIndex) ?: return@mapNotNull null
            val setArray = exercise.optJSONArray("sets") ?: JSONArray()
            GymExercise(
                name = exercise.optString("name", "Exercise"),
                rest = exercise.optInt("rest", 90).coerceAtLeast(0),
                bodyweight = exercise.optBoolean("bodyweight", false),
                sets = (0 until setArray.length()).mapNotNull { setIndex ->
                    val set = setArray.optJSONObject(setIndex) ?: return@mapNotNull null
                    GymSet(
                        reps = set.optInt("reps", 10),
                        weight = set.optDouble("weight", 0.0),
                        done = set.optBoolean("done", false)
                    )
                }
            )
        }
        GymSessionState(
            templateJson = templateJson,
            exercises = exercises,
            elapsedSeconds = root.optInt("elapsedSeconds", 0).coerceAtLeast(0),
            restRemaining = root.optInt("restRemaining", 0).coerceAtLeast(0),
            photo = root.optString("photo", "")
        )
    }.getOrNull()
}

private class GymSessionHolder(initialState: GymSessionState?) {
    var state by mutableStateOf(initialState)
}

private val gymSessionSaver = Saver<GymSessionHolder, String>(
    save = { holder -> holder.state?.let { GymSessionStateCodec.encode(it) } ?: "" },
    restore = { encoded ->
        GymSessionHolder(
            if (encoded.isBlank()) null else GymSessionStateCodec.decode(encoded)
        )
    }
)

/** Gym & calisthenics — clean 3-tab layout (Train, History, Stats & PRs) + 1-tap Photo Workout. */
@Composable
fun GymScreen(
    store: LocalStore,
    snapshot: AppSnapshot,
    onBack: () -> Unit,
    onOpen: (String) -> Unit = {},
) {
    LaunchedEffect(Unit) { GymDefaults.seedIfEmpty(store) }
    val sessionHolder = rememberSaveable(saver = gymSessionSaver) {
        GymSessionHolder(null)
    }
    val activeState = sessionHolder.state
    val activeTemplate = activeState?.let { state ->
        runCatching { JSONObject(state.templateJson) }.getOrNull()
    }
    if (activeState != null && activeTemplate != null) {
        GymSession(
            store = store,
            state = activeState,
            onStateChange = { sessionHolder.state = it },
            onExit = { sessionHolder.state = null }
        )
    } else {
        GymOverview(
            store = store,
            snapshot = snapshot,
            onBack = onBack,
            onOpen = onOpen,
            onStart = { template ->
                sessionHolder.state = GymSessionState(
                    templateJson = template.toString(),
                    exercises = parseExercises(template),
                    elapsedSeconds = 0,
                    restRemaining = 0
                )
            }
        )
    }
}
