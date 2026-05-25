package com.postureapp.postureguard.ui.monitoring

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.postureapp.postureguard.ui.theme.Yellow

@Composable
fun PostureAlertOverlay(onDismiss: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.Black.copy(alpha = 0.8f)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.ArrowUpward,
                contentDescription = null,
                tint = Yellow,
                modifier = Modifier.size(80.dp)
            )

            Spacer(Modifier.height(28.dp))

            Text("Lift your phone",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White)

            Spacer(Modifier.height(12.dp))

            Text(
                "Raise your phone to chest or eye level\nand relax your neck.",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(40.dp))

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                shape = RoundedCornerShape(50),
                modifier = Modifier.height(52.dp)
            ) {
                Text("Got it — I'll fix it",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.Black)
            }
        }
    }
}
