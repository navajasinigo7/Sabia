package com.navajas.sabia.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.navajas.sabia.data.Pregunta
import com.navajas.sabia.ui.theme.SabiaCard
import com.navajas.sabia.ui.theme.SabiaPrimary
import com.navajas.sabia.ui.theme.SabiaTextPrimary
import com.navajas.sabia.ui.theme.SabiaTextSecondary

@Composable
fun TestScreen(
    idBloque: Long,
    preguntas: List<Pregunta>,
    onTestCompleted: (Long, Int, Int) -> Unit = { _, _, _ -> },
    onBack: () -> Unit
) {
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var correctAnswers by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var rewardSaved by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "← Volver al bloque",
            modifier = Modifier
                .padding(bottom = 18.dp)
                .clickable(onClick = onBack),
            color = SabiaPrimary,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )

        if (finished) {
            Text(
                text = "Resultado",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF26233A)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Has acertado $correctAnswers de ${preguntas.size}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF26233A)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "¡Has ganado $correctAnswers reales!",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = SabiaPrimary
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SabiaPrimary)
            ) {
                Text(
                    text = "Volver al curso",
                    fontWeight = FontWeight.Bold
                )
            }
            return
        }

        if (preguntas.isEmpty()) {
            Text(
                text = "No hay preguntas disponibles para este bloque",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF77738A)
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SabiaPrimary)
            ) {
                Text("Volver al curso", fontWeight = FontWeight.Bold)
            }
            return
        }

        val pregunta = preguntas[currentIndex]
        val options = listOf(
            "A" to pregunta.opcionA,
            "B" to pregunta.opcionB,
            "C" to pregunta.opcionC,
            "D" to pregunta.opcionD
        )
        val answered = selectedOption != null

        Text(
            text = "Pregunta ${currentIndex + 1} de ${preguntas.size}",
            style = MaterialTheme.typography.labelLarge,
            color = Color(0xFF77738A)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = pregunta.pregunta,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF26233A)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            options.forEach { (letter, text) ->
                val isCorrect = letter == pregunta.correcta.uppercase()
                val isSelected = letter == selectedOption
                val optionColor = when {
                    answered && isCorrect -> SabiaPrimary
                    answered && isSelected -> Color(0xFFB3261E)
                    else -> Color(0xFF26233A)
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(
                        width = if (answered && (isCorrect || isSelected)) 2.dp else 1.dp,
                        color = if (answered && (isCorrect || isSelected)) optionColor
                        else Color(0xFFE0DEE7)
                    )
                ) {
                    Button(
                        onClick = {
                            if (!answered) {
                                selectedOption = letter
                                if (letter == pregunta.correcta.uppercase()) {
                                    correctAnswers++
                                }
                            }
                        },
                        enabled = !answered,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            disabledContainerColor =
                                if (answered && isCorrect) Color(0xFFEDEAFB)
                                else if (answered && isSelected) Color(0xFFFBEAE8)
                                else Color.White,
                            disabledContentColor = optionColor
                        )
                    ) {
                        Text(
                            text = "$letter. $text",
                            color = if (answered) optionColor else Color(0xFF26233A),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        if (answered) {
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SabiaCard),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Text(
                    text = pregunta.explicacion.ifBlank { "Respuesta registrada." },
                    modifier = Modifier.padding(18.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF77738A)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    if (currentIndex + 1 < preguntas.size) {
                        currentIndex++
                        selectedOption = null
                    } else {
                        finished = true
                        if (!rewardSaved) {
                            onTestCompleted(idBloque, correctAnswers, preguntas.size)
                            rewardSaved = true
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SabiaPrimary)
            ) {
                Text(
                    text = if (currentIndex + 1 < preguntas.size)
                        "Siguiente pregunta"
                    else "Ver resultado",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
