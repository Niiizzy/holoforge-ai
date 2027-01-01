package com.holoforge.ai.domain.scene

/** Provider-independent entry point for turning a bounded learner prompt into scene data. */
fun interface ScenePlanner {
    suspend fun plan(prompt: String): ScenePlanningResult
}

sealed interface ScenePlanningResult {
    data class Ready(val scene: ValidatedScene, val origin: PlanOrigin) : ScenePlanningResult
    data class Rejected(val reason: PlanningRejection) : ScenePlanningResult
}

enum class PlanOrigin { CURATED_OFFLINE }

enum class PlanningRejection {
    EMPTY_PROMPT,
    PROMPT_TOO_LONG,
    UNSUPPORTED_TOPIC,
    INVALID_CURATED_SCENE,
}

/**
 * Deterministic offline starter planner. It does not call an AI provider and makes no claim
 * that arbitrary prompts are generated; supported neural-network prompts map to a curated
 * starter lesson until a remote provider can be introduced behind the same interface.
 */
class CuratedOfflineScenePlanner : ScenePlanner {
    override suspend fun plan(prompt: String): ScenePlanningResult {
        if (prompt.length > MAX_PROMPT_LENGTH) {
            return ScenePlanningResult.Rejected(PlanningRejection.PROMPT_TOO_LONG)
        }
        val normalizedPrompt = prompt.trim()
        if (normalizedPrompt.isEmpty()) return ScenePlanningResult.Rejected(PlanningRejection.EMPTY_PROMPT)

        val searchText = normalizedPrompt.lowercase()
        if (NEURAL_TOPIC_TERMS.none { term -> searchText.contains(term) }) {
            return ScenePlanningResult.Rejected(PlanningRejection.UNSUPPORTED_TOPIC)
        }

        return when (val validation = SceneValidator.validate(neuralNetworkScene())) {
            is SceneValidationResult.Valid -> ScenePlanningResult.Ready(
                scene = validation.scene,
                origin = PlanOrigin.CURATED_OFFLINE,
            )
            is SceneValidationResult.Invalid -> ScenePlanningResult.Rejected(PlanningRejection.INVALID_CURATED_SCENE)
        }
    }

    private fun neuralNetworkScene(): SceneSpec {
        val inputs = listOf("Feature A", "Feature B", "Feature C")
        val hidden = listOf("Pattern 1", "Pattern 2", "Pattern 3")
        val outputs = listOf("Class A", "Class B")
        val entities = buildList {
            inputs.forEachIndexed { index, label ->
                add(SceneEntitySpec("input_$index", "sphere", Position3(-0.23f, 0.15f - index * 0.15f, 0f), label = label))
            }
            hidden.forEachIndexed { index, label ->
                add(SceneEntitySpec("hidden_$index", "sphere", Position3(0f, 0.15f - index * 0.15f, 0f), label = label))
            }
            outputs.forEachIndexed { index, label ->
                add(SceneEntitySpec("output_$index", "sphere", Position3(0.23f, 0.075f - index * 0.15f, 0f), label = label))
            }
        }
        val inputToHidden = inputs.indices.flatMap { inputIndex ->
            hidden.indices.map { hiddenIndex ->
                SceneRelationshipSpec(
                    id = "input_${inputIndex}_to_hidden_$hiddenIndex",
                    kind = "connection",
                    fromEntityId = "input_$inputIndex",
                    toEntityId = "hidden_$hiddenIndex",
                    strength = 0.5f,
                )
            }
        }
        val hiddenToOutput = hidden.indices.flatMap { hiddenIndex ->
            outputs.indices.map { outputIndex ->
                SceneRelationshipSpec(
                    id = "hidden_${hiddenIndex}_to_output_$outputIndex",
                    kind = "connection",
                    fromEntityId = "hidden_$hiddenIndex",
                    toEntityId = "output_$outputIndex",
                    strength = 0.5f,
                )
            }
        }
        return SceneSpec(
            schemaVersion = SceneValidator.CURRENT_SCHEMA_VERSION,
            id = "intro_neural_network",
            title = "Neural Network Explorer",
            subject = "How information flows through a small neural network",
            entities = entities,
            objectives = listOf(
                "Follow information from input features through hidden patterns to an output.",
                "Explain how connections carry signals between layers.",
            ),
            steps = listOf(
                LessonStepSpec("inspect_inputs", "Input neurons receive the example's observed features.", listOf("input_0", "input_1", "input_2")),
                LessonStepSpec("inspect_hidden", "Hidden neurons combine weighted signals and apply an activation function.", listOf("hidden_0", "hidden_1", "hidden_2")),
                LessonStepSpec("inspect_outputs", "Output neurons represent candidate predictions.", listOf("output_0", "output_1")),
            ),
            relationships = inputToHidden + hiddenToOutput,
        )
    }

    companion object {
        const val MAX_PROMPT_LENGTH = 500
        private val NEURAL_TOPIC_TERMS = setOf("neural", "network", "brain", "classification")
    }
}
