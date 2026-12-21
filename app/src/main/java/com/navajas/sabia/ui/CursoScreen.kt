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
import androidx.compose.material3.HorizontalDivider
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
import com.navajas.sabia.data.Curso
import com.navajas.sabia.data.CursoRepository
import com.navajas.sabia.ui.theme.SabiaCard
import com.navajas.sabia.ui.theme.SabiaPaper
import com.navajas.sabia.ui.theme.SabiaPrimary
import com.navajas.sabia.ui.theme.SabiaSurfaceMuted
import com.navajas.sabia.ui.theme.SabiaTextPrimary
import com.navajas.sabia.ui.theme.SabiaTextSecondary
import com.navajas.sabia.ui.theme.SabiaCourseCard
import com.navajas.sabia.ui.theme.SabiaLockedCard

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
    var curso by remember { mutableStateOf<Curso?>(CursoRepository.cachedCurso) }
    var cursos by remember { mutableStateOf(CursoRepository.cachedCursos) }
    var cursoSeleccionado by remember { mutableStateOf<Curso?>(CursoRepository.cachedCurso) }
    var lessons by remember { mutableStateOf(CursoRepository.cachedLecciones) }
    var bloques by remember {
        mutableStateOf(
            if (CursoRepository.remoteDataLoaded) CursoRepository.cachedBloques
            else emptyList()
        )
    }
    val completedLessonCount = completedLessonIds.size
    var selectedLesson by remember { mutableStateOf<Int?>(null) }
    var selectedBlock by remember { mutableStateOf<Long?>(null) }
    var testBlockId by remember { mutableStateOf<Long?>(null) }
    var testPreguntas by remember { mutableStateOf(emptyList<Pregunta>()) }
    var testLoading by remember { mutableStateOf(false) }
    var courseSelected by remember { mutableStateOf(false) }
    var dataLoaded by remember { mutableStateOf(CursoRepository.remoteDataLoaded) }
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
        if (!CursoRepository.remoteDataLoaded) {
            val loaded = CursoRepository.fetchCursoCompleto()
            if (loaded) {
                curso = CursoRepository.cachedCurso
                cursos = CursoRepository.cachedCursos
                cursoSeleccionado = CursoRepository.cachedCurso
                bloques = CursoRepository.cachedBloques
                lessons = CursoRepository.cachedLecciones
            }
        }
        dataLoaded = CursoRepository.remoteDataLoaded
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
                    color = SabiaPrimary,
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
        if (!dataLoaded) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Text(
                    text = "← Volver",
                    modifier = Modifier.clickable {
                        courseSelected = false
                        onCourseOpenChange(false)
                    },
                    color = SabiaPrimary,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "Cargando curso...",
                    style = MaterialTheme.typography.titleMedium,
                    color = SabiaTextSecondary
                )
            }
            return
        }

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
            courseTitle = cursoSeleccionado?.nombre ?: "",
            blocks = lessonBlocks,
            completedLessonCount = completedLessonCount,
            completedLessonIds = completedLessonIds,
            onBack = {
                courseSelected = false
                onCourseOpenChange(false)
            },
            onBlockSelected = { selectedBlock = it }
        )
        return
    }

    if (!dataLoaded || cursos.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Cargando...",
                style = MaterialTheme.typography.titleMedium,
                color = SabiaTextSecondary
            )
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Text(
            text = "Cursos",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = SabiaTextPrimary,
            modifier = Modifier.padding(top = 24.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val orderedCursos = cursos.sortedWith(
                compareBy<Curso> { curso ->
                    when (curso.categoria.trim().lowercase()) {
                        "iniciacion", "iniciación" -> 0
                        "autores" -> 1
                        "debate" -> 2
                        else -> 3
                    }
                }.thenBy { it.orden }
            )

            orderedCursos
                .groupBy { it.categoria.trim().lowercase() }
                .toSortedMap(
                    compareBy<String> { category ->
                        when (category) {
                            "iniciacion", "iniciación" -> 0
                            "autores" -> 1
                            "debate" -> 2
                            else -> 3
                        }
                    }
                )
                .forEach { (category, categoryCursos) ->
                    val displayCategory = when (category) {
                        "iniciacion", "iniciación" -> "Iniciación"
                        "autores" -> "Autores"
                        "debate" -> "Debate"
                        else -> category.replaceFirstChar { it.titlecase() }
                    }

                    item(key = "header-$category") {
                        Text(
                            text = displayCategory,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = SabiaTextPrimary,
                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                        )
                    }

                    items(categoryCursos.size, key = { categoryCursos[it].idCurso }) { index ->
                        val cursoItem = categoryCursos[index]
                val lessonCount =
                    CursoRepository.cachedLeccionesPorCurso[cursoItem.idCurso]?.size ?: 0
                CourseCard(
                    title = cursoItem.nombre,
                            courseNumber = (orderedCursos.indexOf(cursoItem) + 1)
                                .toString()
                                .padStart(2, '0'),
                    themeLabel = cursoItem.categoria.uppercase(),
                    lessonCount = lessonCount,
                    progress = if (lessonCount > 0)
                        (completedLessonCount * 100) / lessonCount
                    else 0,
                    onClick = {
                        cursoSeleccionado = cursoItem
                        curso = cursoItem
                        bloques = CursoRepository.cachedBloquesPorCurso[cursoItem.idCurso]
                            ?: emptyList()
                        lessons = CursoRepository.cachedLeccionesPorCurso[cursoItem.idCurso]
                            ?: emptyList()
                        selectedLesson = null
                        selectedBlock = null
                        courseSelected = true
                        onCourseOpenChange(true)
                    }
                )
                    }
            }
        }

        HorizontalDivider(
            color = SabiaTextSecondary.copy(alpha = 0.25f),
            thickness = 1.dp
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${cursos.size} cursos",
                style = MaterialTheme.typography.labelLarge,
                color = SabiaTextSecondary
            )
            Text(
                text = "${cursos.sumOf { cursoItem ->
                    CursoRepository.cachedLeccionesPorCurso[cursoItem.idCurso]?.size ?: 0
                }} lecciones",
                style = MaterialTheme.typography.labelLarge,
                color = SabiaTextSecondary
            )
        }
    }
}

@Composable
private fun CourseCard(
    title: String,
    courseNumber: String,
    themeLabel: String,
    lessonCount: Int,
    progress: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SabiaCourseCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = courseNumber,
                    style = MaterialTheme.typography.labelLarge,
                    color = SabiaTextSecondary,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = themeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = SabiaTextSecondary,
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = SabiaTextPrimary
            )
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "$lessonCount lecciones",
                    style = MaterialTheme.typography.bodySmall,
                    color = SabiaTextSecondary
                )
                Text(
                    text = "↗",
                    style = MaterialTheme.typography.titleLarge,
                    color = SabiaTextPrimary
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
            color = SabiaPrimary,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = courseTitle,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = SabiaTextPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "$completedLessonCount de $totalLessons lecciones completadas",
            style = MaterialTheme.typography.bodyMedium,
            color = SabiaTextSecondary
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
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            blockCompleted -> SabiaCourseCard
                            unlocked -> SabiaCard
                            else -> SabiaLockedCard
                        }
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = if (blockCompleted || unlocked) 2.dp else 0.dp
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
                                        blockCompleted -> SabiaPrimary
                                        unlocked -> SabiaPrimary
                                        else -> SabiaLockedCard
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (blockCompleted) "✓" else "${index + 1}",
                                color = if (blockCompleted || unlocked) Color.White
                                else SabiaTextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = block.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (unlocked) SabiaTextPrimary else SabiaTextSecondary.copy(alpha = 0.72f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = when {
                                    blockCompleted -> "Completado"
                                    unlocked -> "Disponible"
                                    else -> "Bloqueada"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (unlocked) SabiaPrimary else Color(0xFF9794A3)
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
            color = SabiaPrimary,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = blockTitle,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = SabiaTextPrimary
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
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            completed -> SabiaCourseCard
                            unlocked -> SabiaCard
                            else -> SabiaLockedCard
                        }
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = if (completed || unlocked) 2.dp else 0.dp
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
                                        completed -> SabiaPrimary
                                        unlocked -> SabiaPrimary
                                        else -> SabiaLockedCard
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (completed) "✓" else "${index + 1}",
                                color = if (completed || unlocked) Color.White else SabiaTextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lesson.nombre,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (unlocked) SabiaTextPrimary
                                else SabiaTextSecondary.copy(alpha = 0.72f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = when {
                                    completed -> "Completada"
                                    unlocked -> "Disponible"
                                    else -> "Bloqueada"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (unlocked) SabiaPrimary else Color(0xFF9794A3)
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
                    color = SabiaPrimary
                )
            } else {
                Button(
                    onClick = onTest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SabiaPrimary)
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
            color = SabiaPrimary,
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
                containerColor = SabiaPrimary,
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
