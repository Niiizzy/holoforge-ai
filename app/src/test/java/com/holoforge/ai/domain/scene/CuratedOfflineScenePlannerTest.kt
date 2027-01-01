package com.holoforge.ai.domain.scene

import com.holoforge.ai.content.neural.Layer
import com.holoforge.ai.content.neural.NeuralLesson
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CuratedOfflineScenePlannerTest {
    private val planner = CuratedOfflineScenePlanner()

    @Test
    fun neuralPromptReturnsValidatedSceneThatMapsToEightNodesAndFifteenConnections() = runBlocking {
        val result = planner.plan("Explain how a neural network makes a prediction")

        assertTrue(result is ScenePlanningResult.Ready)
        result as ScenePlanningResult.Ready
        assertEquals(PlanOrigin.CURATED_OFFLINE, result.origin)
        assertEquals(8, result.scene.spec.entities.size)
        assertEquals(15, result.scene.spec.relationships.size)

        val lesson = NeuralLesson.fromValidatedScene(result.scene)
        assertTrue(lesson != null)
        assertEquals(8, lesson?.nodes?.size)
        assertEquals(15, lesson?.connections?.size)
        assertEquals(3, lesson?.nodes?.count { it.layer == Layer.INPUT })
        assertEquals(3, lesson?.nodes?.count { it.layer == Layer.HIDDEN })
        assertEquals(2, lesson?.nodes?.count { it.layer == Layer.OUTPUT })
    }

    @Test
    fun rejectsEmptyUnsupportedAndOversizedPrompts() = runBlocking {
        assertEquals(PlanningRejection.EMPTY_PROMPT, rejectionFor("   "))
        assertEquals(PlanningRejection.UNSUPPORTED_TOPIC, rejectionFor("Explain photosynthesis"))
        assertEquals(
            PlanningRejection.PROMPT_TOO_LONG,
            rejectionFor("x".repeat(CuratedOfflineScenePlanner.MAX_PROMPT_LENGTH + 1)),
        )
    }

    private suspend fun rejectionFor(prompt: String): PlanningRejection? =
        (planner.plan(prompt) as? ScenePlanningResult.Rejected)?.reason
}
