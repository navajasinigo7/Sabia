package com.navajas.sabia.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.navajas.sabia.data.Bloque
import com.navajas.sabia.data.Leccion
import com.navajas.sabia.data.CursoRepository

@Composable
fun CursoScreen() {
    val curso = CursoRepository.curso
    val blocks = curso.bloques
    val lessons = blocks.map { CursoRepository.leccionPorId(it.leccionId) }
    var completedLessonCount by remember { mutableIntStateOf(0) }
    var selectedLesson by remember { mutableStateOf<Int?>(null) }
    var selectedBlock by remember { mutableStateOf<Int?>(null) }
    var courseSelected by remember { mutableStateOf(false) }

    if (selectedLesson != null) {
        LessonDetail(
            lesson = lessons[selectedLesson!!],
            lessonNumber = selectedLesson!! + 1,
            isCompleted = selectedLesson!! < completedLessonCount,
            onBack = { selectedLesson = null },
            onComplete = {
                if (selectedLesson!! == completedLessonCount) {
                    completedLessonCount++
                }
                selectedLesson = null
            }
        )
        return
    }

    if (courseSelected) {
        val blockIndex = selectedBlock
        if (blockIndex != null) {
            val blockStart = blocks.take(blockIndex).size

            CourseBlockLessons(
                block = blocks[blockIndex],
                lesson = CursoRepository.leccionPorId(blocks[blockIndex].leccionId),
                blockNumber = blockIndex + 1,
                completedLessonCount = completedLessonCount,
                blockStartIndex = blockStart,
                onBack = { selectedBlock = null },
                onLessonSelected = { selectedLesson = blockStart + it }
            )
            return
        }

        CourseLessons(
            courseTitle = curso.titulo,
            blocks = blocks,
            completedLessonCount = completedLessonCount,
            onBack = { courseSelected = false },
            onBlockSelected = { selectedBlock = it }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Text(
            text = "Mis cursos",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF26233A)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Continúa aprendiendo",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF77738A)
        )

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                CourseCard(
                    title = curso.titulo,
                    progress = (completedLessonCount * 100) / lessons.size,
                    onClick = { courseSelected = true }
                )
            }
        }
    }
}

@Composable
private fun CourseCard(title: String, progress: Int, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFEDEAFB)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$progress%",
                    color = Color(0xFF4D3F91),
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF26233A)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "$progress% completado",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF77738A)
                )
            }
        }
    }
}

@Composable
private fun CourseLessons(
    courseTitle: String,
    blocks: List<Bloque>,
    completedLessonCount: Int,
    onBack: () -> Unit,
    onBlockSelected: (Int) -> Unit
) {
    val totalLessons = blocks.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Text(
            text = "← Volver",
            modifier = Modifier.clickable(onClick = onBack),
            color = Color(0xFF4D3F91),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = courseTitle,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF26233A)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "$completedLessonCount de $totalLessons lecciones completadas",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF77738A)
        )

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(blocks.size) { index ->
                val blockStart = blocks.take(index).size
                val blockCompleted = blockStart < completedLessonCount &&
                    blockStart + 1 <= completedLessonCount
                val unlocked = blockStart <= completedLessonCount

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (unlocked) Modifier.clickable { onBlockSelected(index) }
                            else Modifier
                        ),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (unlocked) Color.White else Color(0xFFF0EFF4)
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = if (unlocked) 2.dp else 0.dp
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        blockCompleted -> Color(0xFF4D3F91)
                                        unlocked -> Color(0xFFEDEAFB)
                                        else -> Color(0xFFDAD8E2)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (blockCompleted) "✓" else "${index + 1}",
                                color = if (blockCompleted) Color.White else Color(0xFF77738A),
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = blocks[index].titulo,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (unlocked) Color(0xFF26233A) else Color(0xFF9794A3)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = when {
                                    blockCompleted -> "Completado"
                                    unlocked -> "Disponible"
                                    else -> "Bloqueada"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (unlocked) Color(0xFF4D3F91) else Color(0xFF9794A3)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CourseBlockLessons(
    block: Bloque,
    lesson: Leccion,
    blockNumber: Int,
    completedLessonCount: Int,
    blockStartIndex: Int,
    onBack: () -> Unit,
    onLessonSelected: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Text(
            text = "← Volver a los bloques",
            modifier = Modifier.clickable(onClick = onBack),
            color = Color(0xFF4D3F91),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = block.titulo,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF26233A)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "BLOQUE $blockNumber",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF77738A)
        )

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(1) { index ->
                val globalIndex = blockStartIndex + index
                val completed = globalIndex < completedLessonCount
                val unlocked = globalIndex <= completedLessonCount

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (unlocked) Modifier.clickable { onLessonSelected(index) }
                            else Modifier
                        ),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (unlocked) Color.White else Color(0xFFF0EFF4)
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = if (unlocked) 2.dp else 0.dp
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        completed -> Color(0xFF4D3F91)
                                        unlocked -> Color(0xFFEDEAFB)
                                        else -> Color(0xFFDAD8E2)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (completed) "✓" else "${index + 1}",
                                color = if (completed) Color.White else Color(0xFF77738A),
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lesson.titulo,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (unlocked) Color(0xFF26233A) else Color(0xFF9794A3)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = when {
                                    completed -> "Completada"
                                    unlocked -> "Disponible"
                                    else -> "Bloqueada"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (unlocked) Color(0xFF4D3F91) else Color(0xFF9794A3)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonDetail(
    lesson: Leccion,
    lessonNumber: Int,
    isCompleted: Boolean,
    onBack: () -> Unit,
    onComplete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Text(
            text = "← Volver a las lecciones",
            modifier = Modifier.clickable(onClick = onBack),
            color = Color(0xFF4D3F91),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Lección $lessonNumber",
            style = MaterialTheme.typography.labelLarge,
            color = Color(0xFF77738A),
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = lesson.titulo,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF26233A)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Contenido de la lección",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF26233A)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = lesson.contenido,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF77738A)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = lesson.fraseClave,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF4D3F91)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onComplete,
            enabled = !isCompleted,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF4D3F91),
                disabledContainerColor = Color(0xFFDAD8E2)
            )
        ) {
            Text(
                text = if (isCompleted) "Lección completada" else "Completar lección",
                fontWeight = FontWeight.Bold
            )
        }
    }
}
