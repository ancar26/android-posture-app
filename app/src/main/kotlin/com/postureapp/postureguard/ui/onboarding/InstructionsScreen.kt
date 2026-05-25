package com.postureapp.postureguard.ui.onboarding

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.postureapp.postureguard.ui.theme.Green
import com.postureapp.postureguard.ui.theme.Red

@Composable
fun InstructionsScreen(onContinue: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(Modifier.height(40.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("How to hold your phone",
                style = MaterialTheme.typography.titleLarge, color = Color.White)
            Spacer(Modifier.height(6.dp))
            Text("This position will be your calibration baseline.",
                style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.55f),
                textAlign = TextAlign.Center)
        }

        // Side-by-side illustration
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            PostureCard(
                isCorrect = false,
                label = "Wrong",
                description = "Phone at waist,\nhead bent down",
                color = Red,
                modifier = Modifier.weight(1f)
            )
            PostureCard(
                isCorrect = true,
                label = "Correct",
                description = "Phone at eye level,\nhead upright",
                color = Green,
                modifier = Modifier.weight(1f)
            )
        }

        // Tips
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TipRow("1", "Hold phone about arm's length away")
            TipRow("2", "Raise it toward eye or chest level")
            TipRow("3", "Keep chin parallel to the floor")
            TipRow("4", "Relax shoulders — don't hunch")
        }

        Button(
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Green)
        ) {
            Text("I'm ready — set my baseline", style = MaterialTheme.typography.titleMedium)
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun PostureCard(isCorrect: Boolean, label: String, description: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.size(64.dp)
            )
            Icon(
                imageVector = Icons.Default.PhoneAndroid,
                contentDescription = null,
                tint = color,
                modifier = Modifier
                    .size(22.dp)
                    .offset(x = 24.dp, y = if (isCorrect) (-8).dp else 20.dp)
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(
                imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(16.dp)
            )
            Text(label, style = MaterialTheme.typography.labelLarge, color = color)
        }
        Text(description, style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.55f), textAlign = TextAlign.Center)
    }
}

@Composable
private fun TipRow(number: String, text: String) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(shape = androidx.compose.foundation.shape.CircleShape,
            color = Green.copy(alpha = 0.15f), modifier = Modifier.size(22.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Text(number, style = MaterialTheme.typography.labelSmall, color = Green)
            }
        }
        Text(text, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.75f))
        Spacer(Modifier.weight(1f))
    }
}
