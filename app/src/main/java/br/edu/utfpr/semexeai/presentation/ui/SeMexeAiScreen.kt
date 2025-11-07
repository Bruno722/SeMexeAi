package br.edu.utfpr.semexeai.presentation.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.*
import androidx.wear.tooling.preview.devices.WearDevices
import br.edu.utfpr.semexeai.R

@Composable
fun SeMexeAiScreen(mensagem: String, ativo: Boolean, batimentos: Float, onToggle: ()->Unit) {
    //parada para fazer o "pulse" enquanto monitoramento ativo
    val pulse = rememberInfiniteTransition(label="pulse")
    val scale by pulse.animateFloat(1f,1.3f,infiniteRepeatable(tween(800),RepeatMode.Reverse), label="s")

    Scaffold(timeText={ TimeText() }) {
        Box(Modifier
            .fillMaxSize()
            .padding(16.dp), contentAlignment=Alignment.Center) {
            if (ativo) Box(Modifier
                .size(100.dp)
                .scale(scale)
                .background(
                    if (mensagem == stringResource(R.string.se_mexe_ai)) Color.Red.copy(.5f) else Color(
                        0xFF4CAF50
                    ).copy(.4f), CircleShape
                ))

            Column(horizontalAlignment=Alignment.CenterHorizontally) {
                Text(
                    text = mensagem,
                    color = if (mensagem == stringResource(R.string.se_mexe_ai))
                        Color.Red else Color.White,
                    style = MaterialTheme.typography.body1
                )

                Spacer(Modifier.height(16.dp))

                if (ativo && batimentos > 0f) {
                    Text(
                        text = "❤️ ${batimentos.toInt()} bpm",
                        color = Color.White,
                        style = MaterialTheme.typography.title3
                    )
                    Spacer(Modifier.height(8.dp))
                }

                Button(onClick = onToggle) {
                    Text(if (ativo) "Parar" else "Ativar")
                }
            }
        }
    }
}

@Preview(device= WearDevices.SMALL_ROUND, showSystemUi=true)
@Composable fun SeMexeAiPreview(){ SeMexeAiScreen("Parado há 12s", true, 87f,{}) }

