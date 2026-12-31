package com.holoforge.ai.content.neural

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NeuralLessonTest {
    private val lesson = NeuralLesson.introductory()

    @Test
    fun introductoryGraphHasThreeLayersAndCompleteConnections() {
        assertEquals(8, lesson.nodes.size)
        assertEquals(3, lesson.nodes.count { it.layer == Layer.INPUT })
        assertEquals(3, lesson.nodes.count { it.layer == Layer.HIDDEN })
        assertEquals(2, lesson.nodes.count { it.layer == Layer.OUTPUT })
        assertEquals(15, lesson.connections.size)
        assertTrue(lesson.connections.all { edge ->
            lesson.nodes.any { it.id == edge.from } && lesson.nodes.any { it.id == edge.to }
        })
        assertTrue(lesson.connections.all { edge ->
            val from = lesson.nodes.first { it.id == edge.from }
            val to = lesson.nodes.first { it.id == edge.to }
            (from.layer == Layer.INPUT && to.layer == Layer.HIDDEN) ||
                (from.layer == Layer.HIDDEN && to.layer == Layer.OUTPUT)
        })
    }

    @Test
    fun nodeExplanationsDescribeTheirLayerAndUnknownSelectionHasGuidance() {
        assertTrue(lesson.explanation("input_0").contains("receives"))
        assertTrue(lesson.explanation("hidden_1").contains("activation function"))
        assertTrue(lesson.explanation("output_0").contains("prediction"))
        assertTrue(lesson.explanation("missing").contains("Select a neuron"))
    }
}
