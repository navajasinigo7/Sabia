package com.navajas.sabia.ui

import android.util.Log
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.navajas.sabia.data.Leccion
import com.navajas.sabia.data.Bloque
import com.navajas.sabia.data.Pregunta
import com.navajas.sabia.data.CursoRepository

private data class LessonBlock(
    val idBloque: Long,
    val title: String,
    val lessons: List<Leccion>
)

@Composable
fun CursoScreen(
    completedLessonIds: Set<Long> = emptySet(),
    monedas: Int = 0,
    completedTestBlockIds: Set<Long> = emptySet(),
    onCompletedLessonChange: (Long) -> Unit = {},
    onTestCompleted: (Long, Int, Int) -> Unit = { _, _, _ -> },
    getBlockTestResult: (Long) -> Pair<Int, Int>? = { null },
    onCourseOpenChange: (Boolean) -> Unit = {}
) {
    var curso by remember { mutableStateOf(CursoRepository.curso) }
    var lessons by remember { mutableStateOf(CursoRepository.lecciones) }
    var bloques by remember { mutableStateOf(emptyList<Bloque>()) }
    val completedLessonCount = completedLessonIds.size
    var selectedLesson by remember { mutableStateOf<Int?>(null) }
    var selectedBlock by remember { mutableStateOf<Long?>(null) }
    var testBlockId by remember { mutableStateOf<Long?>(null) }
    var testPreguntas by remember { mutableStateOf(emptyList<Pregunta>()) }
    var testLoading by remember { mutableStateOf(false) }
    var courseSelected by remember { mutableStateOf(false) }
    val lessonBlocks = remember(lessons, bloques) {
        lessons
            .groupBy { it.idBloque }
            .toSortedMap()
            .map { (idBloque, lessonsInBlock) ->
                LessonBlock(
                    idBloque = idBloque,
                    title = bloques.firstOrNull { it.id == idBloque }?.nombre
                        ?: "BLOQUE $idBloque",
                    lessons = lessonsInBlock.sortedBy { it.orden }
                )
            }
            .also { blocks ->
                Log.d(
                    "SabiaRepo",
                    "Lecciones agrupadas por id_bloque: " +
                        blocks.joinToString { block ->
                            "bloque=${block.idBloque},lecciones=${block.lessons.joinToString { it.id.toString() }}"
                        }
                )
            }
    }

    LaunchedEffect(courseSelected) {
        onCourseOpenChange(courseSelected)
    }

    LaunchedEffect(testBlockId) {
        val blockId = testBlockId
        if (blockId != null) {
            testLoading = true
            testPreguntas = emptyList()
            testPreguntas = CursoRepository.fetchPreguntasPorBloque(blockId)
                .sortedBy { it.orden }
            testLoading = false
        } else {
            testPreguntas = emptyList()
            testLoading = false
        }
    }

    LaunchedEffect(Unit) {
        try {
            val cursosRemotos = CursoRepository.fetchCursos()
            val cursoRemoto = cursosRemotos.firstOrNull()
            if (cursoRemoto != null) {
                curso = cursoRemoto
                bloques = CursoRepository.fetchBloques()
                val leccionesRemotas =
                    CursoRepository.fetchLecciones(cursoRemoto.idCurso)
                if (leccionesRemotas.isNotEmpty()) {
                    lessons = leccionesRemotas.sortedBy { it.orden }
                }
            } else {
                Log.w("SabiaRepo", "UI conservó el fallback local: Supabase Cursos no devolvió cursos")
            }
        } catch (error: Throwable) {
            Log.e(
                "SabiaRepo",
                "UI conservó el fallback local tras error: ${error.javaClass.simpleName}: ${error.message}",
                error
            )
        }
    }

    if (testBlockId != null) {
        if (testLoading) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Text(
                    text = "← Volver al bloque",
                    modifier = Modifier.clickable { testBlockId = null },
                    color = Color(0xFF4D3F91),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "Cargando test...",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF77738A)
                )
            }
        } else {
            TestScreen(
                idBloque = testBlockId!!,
                preguntas = testPreguntas,
                onTestCompleted = onTestCompleted,
                onBack = { testBlockId = null }
            )
        }
        return
    }

    if (selectedLesson != null) {
        LessonDetail(
            lesson = lessons[selectedLesson!!],
            lessonNumber = selectedLesson!! + 1,
            isCompleted = lessonIdCompleted(selectedLesson!!, lessons, completedLessonIds),
            onBack = { selectedLesson = null },
            onComplete = {
                val lesson = lessons[selectedLesson!!]
                val unlocked = lesson.orden <= completedLessonCount + 1
                if (unlocked) onCompletedLessonChange(lesson.id)
                selectedLesson = null
            }
        )
        return
    }

    if (courseSelected) {
        val blockId = selectedBlock
        if (blockId != null) {
            val lessonsInBlock = lessons.filter { it.idBloque == blockId }
                .sortedBy { it.orden }
            val blockStart = lessons.indexOfFirst {
                it.idBloque == blockId
            }.coerceAtLeast(0)

            CourseBlockLessons(
                lessons = lessonsInBlock,
                blockNumber = blockId,
                blockTitle = lessonBlocks.firstOrNull { it.idBloque == blockId }?.title
                    ?: "BLOQUE $blockId",
                completedLessonCount = completedLessonCount,
                completedLessonIds = completedLessonIds,
                testCompleted = completedTestBlockIds.contains(blockId),
                testResult = getBlockTestResult(blockId),
                blockStartIndex = blockStart,
                onBack = { selectedBlock = null },
                onTest = { testBlockId = blockId },
                onLessonSelected = { selectedLesson = blockStart + it }
            )
            return
        }

        CourseLessons(
            courseTitle = curso.nombre,
            blocks = lessonBlocks,
            completedLessonCount = completedLessonCount,
            completedLessonIds = completedLessonIds,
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
                    title = curso.nombre,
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
    blocks: List<LessonBlock>,
    completedLessonCount: Int,
    completedLessonIds: Set<Long>,
    onBack: () -> Unit,
    onBlockSelected: (Long) -> Unit
) {
    val totalLessons = blocks.sumOf { it.lessons.size }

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
                val block = blocks[index]
                val blockCompleted = block.lessons.all {
                    completedLessonIds.contains(it.id)
                }
                val firstLesson = block.lessons.firstOrNull()
                val unlocked = firstLesson != null &&
                    firstLesson.orden <= completedLessonCount + 1

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (unlocked) Modifier.clickable { onBlockSelected(block.idBloque) }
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
                                text = block.title,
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
    lessons: List<Leccion>,
    blockNumber: Long,
    blockTitle: String,
    completedLessonCount: Int,
    completedLessonIds: Set<Long>,
    testCompleted: Boolean,
    testResult: Pair<Int, Int>?,
    blockStartIndex: Int,
    onBack: () -> Unit,
    onTest: () -> Unit,
    onLessonSelected: (Int) -> Unit
) {
    val allLessonsCompleted = lessons.all { completedLessonIds.contains(it.id) }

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
            text = blockTitle,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF26233A)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF77738A)
        )

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(lessons.size) { index ->
                val lesson = lessons[index]
                val globalIndex = blockStartIndex + index
                val completed = completedLessonIds.contains(lesson.id)
                val unlocked = lesson.orden <= completedLessonCount + 1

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
                                text = lesson.nombre,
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
        if (allLessonsCompleted) {
            Spacer(modifier = Modifier.height(12.dp))
            if (testCompleted) {
                val result = testResult
                Text(
                    text = if (result != null)
                        "Test realizado: ${result.first}/${result.second} aciertos, ${result.first} reales ganadas"
                    else "Test realizado",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF4D3F91)
                )
            } else {
                Button(
                    onClick = onTest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4D3F91))
                ) {
                    Text(
                        text = "Hacer test del bloque",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private fun lessonIdCompleted(
    lessonIndex: Int,
    lessons: List<Leccion>,
    completedLessonIds: Set<Long>
): Boolean {
    return lessonIndex in lessons.indices &&
        completedLessonIds.contains(lessons[lessonIndex].id)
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
            .verticalScroll(rememberScrollState())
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
            text = lesson.nombre,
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
