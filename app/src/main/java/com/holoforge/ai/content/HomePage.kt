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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.holoforge.ai.content.neural.NeuralExplorer
import com.holoforge.ai.content.neural.NeuralLesson
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text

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
    when (destination) {
        Destination.Dashboard -> Dashboard(onLaunchNeuralNetwork = { destination = Destination.NeuralNetwork })
        Destination.NeuralNetwork -> NeuralExplorer(onBack = { destination = Destination.Dashboard })
    }
}

@Composable
private fun Dashboard(onLaunchNeuralNetwork: () -> Unit) {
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
