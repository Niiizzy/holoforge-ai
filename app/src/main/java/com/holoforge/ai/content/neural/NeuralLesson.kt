package com.holoforge.ai.content.neural

import com.holoforge.ai.domain.scene.SceneEntityKind
import com.holoforge.ai.domain.scene.SceneRelationshipKind
import com.holoforge.ai.domain.scene.ValidatedScene

data class NeuralNode(
    val id: String,
    val label: String,
    val layer: Layer,
    val x: Float,
    val y: Float,
)

enum class Layer { INPUT, HIDDEN, OUTPUT }

data class NeuralConnection(val from: String, val to: String)

data class NeuralLesson(val nodes: List<NeuralNode>, val connections: List<NeuralConnection>) {
    fun explanation(nodeId: String): String = nodes.firstOrNull { it.id == nodeId }?.let { node ->
        when (node.layer) {
            Layer.INPUT -> "${node.label} receives one part of the example. Input neurons pass the observed values into the network."
            Layer.HIDDEN -> "${node.label} combines weighted signals from the input layer, then an activation function shapes the result."
            Layer.OUTPUT -> "${node.label} represents a possible prediction. The network compares output values to choose a result."
        }
    } ?: "Select a neuron to inspect how information moves through this network."

    companion object {
        /** Converts only a validator-approved directed network scene into lesson presentation data. */
        fun fromValidatedScene(scene: ValidatedScene): NeuralLesson? {
            val spec = scene.spec
            if (spec.entities.isEmpty() || spec.entities.any { SceneEntityKind.fromWireValue(it.kind) != SceneEntityKind.SPHERE }) {
                return null
            }
            if (spec.relationships.any { SceneRelationshipKind.fromWireValue(it.kind) != SceneRelationshipKind.CONNECTION }) {
                return null
            }

            val entityIds = spec.entities.map { it.id }
            val connections = spec.relationships.map { NeuralConnection(it.fromEntityId, it.toEntityId) }
            if (connections.distinct().size != connections.size) return null

            val idsWithIncomingConnections = connections.mapTo(mutableSetOf()) { it.to }
            val idsWithOutgoingConnections = connections.mapTo(mutableSetOf()) { it.from }
            val inputIds = entityIds.filterNot { it in idsWithIncomingConnections }.toSet()
            val outputIds = entityIds.filterNot { it in idsWithOutgoingConnections }.toSet()
            if (inputIds.intersect(outputIds).isNotEmpty()) return null

            val nodes = spec.entities.map { entity ->
                val layer = when (entity.id) {
                    in inputIds -> Layer.INPUT
                    in outputIds -> Layer.OUTPUT
                    else -> Layer.HIDDEN
                }
                NeuralNode(
                    id = entity.id,
                    label = entity.label ?: entity.id,
                    layer = layer,
                    x = entity.positionMeters.x,
                    y = entity.positionMeters.y,
                )
            }
            return NeuralLesson(nodes = nodes, connections = connections)
        }

        fun introductory(): NeuralLesson {
            val inputs = listOf("Feature A", "Feature B", "Feature C")
            val hidden = listOf("Pattern 1", "Pattern 2", "Pattern 3")
            val outputs = listOf("Class A", "Class B")
            val nodes = buildList {
                inputs.forEachIndexed { i, label -> add(NeuralNode("input_$i", label, Layer.INPUT, -0.23f, 0.15f - i * 0.15f)) }
                hidden.forEachIndexed { i, label -> add(NeuralNode("hidden_$i", label, Layer.HIDDEN, 0f, 0.15f - i * 0.15f)) }
                outputs.forEachIndexed { i, label -> add(NeuralNode("output_$i", label, Layer.OUTPUT, 0.23f, 0.075f - i * 0.15f)) }
            }
            val connections = buildList {
                nodes.filter { it.layer == Layer.INPUT }.forEach { input ->
                    nodes.filter { it.layer == Layer.HIDDEN }.forEach { hiddenNode ->
                        add(NeuralConnection(input.id, hiddenNode.id))
                    }
                }
                nodes.filter { it.layer == Layer.HIDDEN }.forEach { hiddenNode ->
                    nodes.filter { it.layer == Layer.OUTPUT }.forEach { output ->
                        add(NeuralConnection(hiddenNode.id, output.id))
                    }
                }
            }
            return NeuralLesson(nodes, connections)
        }
    }
}
