package com.holoforge.ai.content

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.holoforge.ai.content.neural.NeuralExplorer
import com.holoforge.ai.content.neural.NeuralLesson
import com.holoforge.ai.domain.scene.CuratedOfflineScenePlanner
import com.holoforge.ai.domain.scene.PlanningRejection
import com.holoforge.ai.domain.scene.ScenePlanningResult
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.TextField
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private val Navy = Color(0xFF07111F)
private val Panel = Color(0xFF101F34)
private val Blue = Color(0xFF287BFF)
private val Violet = Color(0xFF8067FF)
private val Cyan = Color(0xFF47E3F0)
private val Muted = Color(0xFFAAB9CC)

private sealed interface Destination {
    data object Dashboard : Destination
    data object NeuralNetwork : Destination
}

@Composable
fun HomePage() {
    var destination by remember { mutableStateOf<Destination>(Destination.Dashboard) }
    var activeLesson by remember { mutableStateOf<NeuralLesson?>(null) }
    when (destination) {
        Destination.Dashboard -> Dashboard(
            onLaunchNeuralNetwork = {
                activeLesson = NeuralLesson.introductory()
                destination = Destination.NeuralNetwork
            },
            onGeneratedLesson = { lesson ->
                activeLesson = lesson
                destination = Destination.NeuralNetwork
            },
        )
        Destination.NeuralNetwork -> NeuralExplorer(
            onBack = { destination = Destination.Dashboard },
            lesson = activeLesson ?: NeuralLesson.introductory(),
        )
    }
}

@Composable
private fun Dashboard(
    onLaunchNeuralNetwork: () -> Unit,
    onGeneratedLesson: (NeuralLesson) -> Unit,
) {
    var prompt by remember { mutableStateOf("") }
    var planningMessage by remember { mutableStateOf<String?>(null) }
    var isPlanning by remember { mutableStateOf(false) }
    val planner = remember { CuratedOfflineScenePlanner() }
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().background(Navy).verticalScroll(rememberScrollState()).padding(28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(42.dp).background(Blue, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                Text("H", color = Color.White, fontSize = 24.sp)
            }
            Column {
                Text("HOLOFORGE AI", color = Color.White, fontSize = 20.sp)
                Text("SPATIAL LEARNING LAB", color = Cyan, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(4.dp))
        Text("Learn by stepping inside the idea.", color = Color.White, fontSize = 29.sp)
        Text("Choose a guided space to explore how complex systems work.", color = Muted, fontSize = 15.sp)
        Text("DESCRIBE A LEARNING TOPIC", color = Cyan, fontSize = 12.sp)
        TextField(
            value = prompt,
            onValueChange = { updated ->
                prompt = updated.take(CuratedOfflineScenePlanner.MAX_PROMPT_LENGTH)
                planningMessage = null
            },
            placeholder = { Text("Try: explain how a neural network makes a prediction") },
            supportingText = {
                Text(
                    "Offline prototype: neural-network prompts use a curated lesson; live AI is not connected.",
                    color = Muted,
                    fontSize = 11.sp,
                )
            },
            enabled = !isPlanning,
            singleLine = false,
            maxLines = 3,
        )
        Button(
            onClick = {
                val submittedPrompt = prompt
                isPlanning = true
                planningMessage = null
                coroutineScope.launch {
                    try {
                        when (val result = planner.plan(submittedPrompt)) {
                            is ScenePlanningResult.Ready -> {
                                val lesson = NeuralLesson.fromValidatedScene(result.scene)
                                if (lesson == null) {
                                    planningMessage = "This starter scene could not be opened. Please try again."
                                } else {
                                    onGeneratedLesson(lesson)
                                }
                            }
                            is ScenePlanningResult.Rejected -> {
                                planningMessage = when (result.reason) {
                                    PlanningRejection.EMPTY_PROMPT -> "Enter a topic to plan a lesson."
                                    PlanningRejection.PROMPT_TOO_LONG -> "Keep the prompt under 500 characters."
                                    PlanningRejection.UNSUPPORTED_TOPIC ->
                                        "The offline starter currently supports neural-network topics."
                                    PlanningRejection.INVALID_CURATED_SCENE ->
                                        "The lesson plan did not pass scene validation."
                                }
                            }
                        }
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        planningMessage = "The lesson could not be planned. Please try again."
                    } finally {
                        isPlanning = false
                    }
                }
            },
            enabled = prompt.isNotBlank() && !isPlanning,
            size = ButtonDefaults.Regular,
            colors = ButtonDefaults.buttonColors(containerColor = Blue, contentColor = Color.White),
        ) {
            Text(if (isPlanning) "Planning lesson…" else "Generate offline lesson")
        }
        planningMessage?.let { Text(it, color = Muted, fontSize = 12.sp) }
        Text("YOUR LEARNING SPACES", color = Cyan, fontSize = 12.sp)

        TopicCard(
            title = "Neural Network Explorer",
            description = "Trace inputs through hidden neurons to a prediction. Select any neuron to inspect its role.",
            accent = Blue,
            action = "Launch explorer",
            enabled = true,
            onClick = onLaunchNeuralNetwork,
        )
        TopicCard(
            title = "Solar System Explorer",
            description = "A guided spatial model of the Sun, planets, and their orbits.",
            accent = Violet,
            action = "Coming Soon",
            enabled = false,
            onClick = {},
        )
        TopicCard(
            title = "Cybersecurity Network Explorer",
            description = "Explore clients, a firewall, and protected server relationships.",
            accent = Cyan,
            action = "Coming Soon",
            enabled = false,
            onClick = {},
        )
        Text("Offline-ready lessons · PICO Spatial SDK", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun TopicCard(
    title: String,
    description: String,
    accent: Color,
    action: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(title, color = Color.White, fontSize = 19.sp)
        Text(description, color = Muted, fontSize = 14.sp)
        Button(
            onClick = onClick,
            enabled = enabled,
            size = ButtonDefaults.Regular,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (enabled) accent else Color(0xFF334156),
                contentColor = Color.White,
            ),
        ) { Text(action) }
    }
}
