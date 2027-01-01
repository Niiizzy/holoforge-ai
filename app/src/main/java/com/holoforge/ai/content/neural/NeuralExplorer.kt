package com.holoforge.ai.content.neural

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.core.ecs.AccessibilityComponent
import com.pico.spatial.core.ecs.CollisionComponent
import com.pico.spatial.core.ecs.InteractableComponent
import com.pico.spatial.core.ecs.ModelEntity
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.PhysicsMaterialResource
import com.pico.spatial.core.ecs.resource.ShapeResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.content.setAccessibilityActions
import com.pico.spatial.ui.foundation.gesture.TargetEntity
import com.pico.spatial.ui.foundation.gesture.detectSpatialTapGesture

private val Canvas = Color(0xFF081426)
private val Panel = Color(0xFF12233A)
private val Cyan = Color(0xFF47E3F0)
private val Blue = Color(0xFF287BFF)
private val Violet = Color(0xFF8067FF)
private val White = Color(0xFFF4F8FF)
private val Muted = Color(0xFFB6C4D8)

private val Concepts = listOf(
    "Weights" to "Each connection has a weight that controls how strongly one neuron's signal affects the next.",
    "Activation" to "An activation function transforms a neuron's combined input and helps the network model patterns.",
    "Prediction" to "Output neurons score possible answers. The largest score can be chosen as the prediction.",
)

@Composable
fun NeuralExplorer(onBack: () -> Unit, lesson: NeuralLesson) {
    val nodeMaterials = remember { mutableStateMapOf<String, UnlitMaterial>() }
    val nodeEntities = remember { mutableStateMapOf<String, ModelEntity>() }
    // Owns scene resources (bead + neuron meshes/materials) so they stay alive for the
    // entities' lifetime and are released through one verified disposal path.
    val ownedResources = remember { mutableListOf<() -> Unit>() }
    var selectedNode by remember { mutableStateOf<String?>(null) }
    var conceptIndex by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    val selected = lesson.nodes.firstOrNull { it.id == selectedNode }

    DisposableEffect(nodeMaterials, ownedResources) {
        onDispose {
            nodeMaterials.values.forEach { it.close() }
            ownedResources.forEach { it() }
            nodeMaterials.clear()
            nodeEntities.clear()
            ownedResources.clear()
        }
    }
    val selectNode: (String) -> Unit = { nodeId -> selectedNode = nodeId }

    Column(
        modifier = Modifier.fillMaxSize().background(Canvas).padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onBack, size = ButtonDefaults.Small) { Text("Dashboard") }
            Column {
                Text("Neural Network Explorer", color = White, fontSize = 20.sp)
                Text("Tap a neuron in 3D to learn its role", color = Cyan, fontSize = 12.sp)
            }
            Spacer(Modifier.weight(1f))
            Button(onClick = { selectedNode = null; conceptIndex = 0 }, size = ButtonDefaults.Small) { Text("Reset") }
        }

        Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.weight(1.6f).fillMaxSize().background(Panel, RoundedCornerShape(18.dp)).padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                LayerLegend()
                val context = LocalContext.current
                SpatialView(
                    modifier = Modifier.weight(1f).fillMaxWidth().pointerInput(Unit) {
                        detectSpatialTapGesture(
                            context = context,
                            targetedToEntity = TargetEntity.any { entity -> entity.getName().startsWith("neuron_") },
                        ) { tap ->
                            tap.targetEntity?.getName()?.removePrefix("neuron_")?.let(selectNode)
                        }
                    },
                    initial = { content, _ ->
                        lesson.connections.forEach { connection ->
                            val from = lesson.nodes.first { it.id == connection.from }
                            val to = lesson.nodes.first { it.id == connection.to }
                            // Small code-owned 3D beads make each weighted link visible without model assets.
                            repeat(5) { segment ->
                                val t = (segment + 1) / 6f
                                val bead = makeSphere(0.0045f, Color4(0.20f, 0.48f, 0.75f, 1f), ownedResources).apply {
                                    components[TransformComponent::class.java]?.setPosition(
                                        Vector3(from.x + (to.x - from.x) * t, from.y + (to.y - from.y) * t, 0f)
                                    )
                                }
                                content.addEntity(bead)
                            }
                        }
                        lesson.nodes.forEach { node ->
                            val color = when (node.layer) {
                                Layer.INPUT -> Color4(0.16f, 0.48f, 1f, 1f)
                                Layer.HIDDEN -> Color4(0.50f, 0.37f, 1f, 1f)
                                Layer.OUTPUT -> Color4(0.12f, 0.83f, 0.87f, 1f)
                            }
                            val material = UnlitMaterial.create(BlendingMode.OPAQUE).apply { setBaseColor(color) }
                            nodeMaterials[node.id] = material
                            val mesh = MeshResource.createSphere(0.027f)
                            ownedResources += { mesh.close() }
                            val neuron = ModelEntity(mesh, material).apply {
                                setName("neuron_${node.id}")
                                components[TransformComponent::class.java]?.setPosition(Vector3(node.x, node.y, 0f))
                                components.set(
                                    AccessibilityComponent(
                                        label = node.label,
                                        value = if (node.id == selectedNode) "Selected" else "Not selected",
                                    ).apply { isAccessibilityElement = true }
                                )
                                components.set(InteractableComponent())
                                components.set(
                                    CollisionComponent(
                                        collisionShape = listOf(ShapeResource.createSphere(0.035f)),
                                        physicsMaterial = PhysicsMaterialResource(),
                                    )
                                )
                            }
                            nodeEntities[node.id] = neuron
                            content.setAccessibilityActions(neuron, semanticId = "holoforge.neuron.${node.id}") {
                                onClick(label = "Select neuron") {
                                    selectNode(node.id)
                                    true
                                }
                            }
                            content.addEntity(neuron)
                        }
                    },
                    update = { _, _ ->
                        lesson.nodes.forEach { node ->
                            val base = when (node.layer) {
                                Layer.INPUT -> Color4(0.16f, 0.48f, 1f, 1f)
                                Layer.HIDDEN -> Color4(0.50f, 0.37f, 1f, 1f)
                                Layer.OUTPUT -> Color4(0.12f, 0.83f, 0.87f, 1f)
                            }
                            nodeMaterials[node.id]?.setBaseColor(
                                if (node.id == selectedNode) Color4(0.98f, 0.78f, 0.25f, 1f) else base
                            )
                            nodeEntities[node.id]?.components?.get<AccessibilityComponent>()?.value =
                                if (node.id == selectedNode) "Selected" else "Not selected"
                        }
                    },
                )
            }

            Column(
                modifier = Modifier.weight(1f).fillMaxSize().background(Panel, RoundedCornerShape(18.dp)).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("LEARNING GUIDE", color = Cyan, fontSize = 12.sp)
                Text(selected?.label ?: "Information flows left to right", color = White, fontSize = 18.sp)
                Text(
                    selected?.let { lesson.explanation(it.id) } ?: "This model has three input neurons, three hidden neurons, and two output neurons. The small beads show connections that carry weighted signals.",
                    color = Muted,
                    fontSize = 14.sp,
                )
                Spacer(Modifier.height(2.dp))
                Text(Concepts[conceptIndex].first, color = White, fontSize = 16.sp)
                Text(Concepts[conceptIndex].second, color = Muted, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { conceptIndex = (conceptIndex - 1 + Concepts.size) % Concepts.size }, size = ButtonDefaults.Small) {
                        Text("Previous")
                    }
                    Button(
                        onClick = { conceptIndex = (conceptIndex + 1) % Concepts.size },
                        size = ButtonDefaults.Small,
                        colors = ButtonDefaults.buttonColors(containerColor = Blue, contentColor = Color.White),
                    ) { Text("Next concept") }
                }
                Text("Tap one of the 8 neurons to highlight it and open its explanation.", color = Muted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun LayerLegend() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        Legend("INPUT", Blue)
        Legend("HIDDEN", Violet)
        Legend("OUTPUT", Cyan)
    }
}

@Composable
private fun Legend(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(8.dp).background(color, RoundedCornerShape(50)))
        Text(label, color = White, fontSize = 10.sp)
    }
}

private fun makeSphere(radius: Float, color: Color4, ownedResources: MutableList<() -> Unit>): ModelEntity {
    val mesh = MeshResource.createSphere(radius)
    val material = UnlitMaterial.create(BlendingMode.OPAQUE).apply { setBaseColor(color) }
    val entity = ModelEntity(mesh, material)
    // The entity owns the mesh/material: keep them alive and release them only on disposal.
    ownedResources += {
        mesh.close()
        material.close()
    }
    return entity
}
