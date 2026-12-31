package com.holoforge.ai.content.neural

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
