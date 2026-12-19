package com.navajas.sabia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.navajas.sabia.ui.theme.SabiaTheme

private data class CourseBlock(
    val title: String,
    val lessonTitles: List<String>
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SabiaTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    SabiaApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
private fun SabiaApp(modifier: Modifier = Modifier) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Row(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF7F8FC))
    ) {
        LeftNavigation(
            selectedTab = selectedTab,
            onTabSelected = { selectedTab = it }
        )

        when (selectedTab) {
            0 -> CoursesPanel()
            1 -> MinigamePanel()
        }
    }
}

@Composable
private fun LeftNavigation(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    Surface(
        modifier = Modifier
            .width(92.dp)
            .fillMaxSize(),
        color = Color(0xFF4D3F91),
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 24.dp, bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Text(
                text = "S",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(30.dp))

            NavigationItem(
                label = "Cursos",
                initial = "C",
                selected = selectedTab == 0,
                onClick = { onTabSelected(0) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            NavigationItem(
                label = "Minijuego",
                initial = "M",
                selected = selectedTab == 1,
                onClick = { onTabSelected(1) }
            )
        }
    }
}

@Composable
private fun NavigationItem(
    label: String,
    initial: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val background = if (selected) Color(0xFFFFFFFF) else Color(0xFF6255A3)
    val foreground = if (selected) Color(0xFF4D3F91) else Color.White

    Column(
        modifier = Modifier
            .width(84.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(background),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initial,
                color = foreground,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            color = foreground,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun CoursesPanel() {
    val blocks = listOf(
        CourseBlock(
            "BLOQUE I. Las raíces: Grecia, Roma y la Hispania antigua",
            listOf("Lección introductoria")
        ),
        CourseBlock(
            "BLOQUE II. La Edad Media: cristianismo, Al-Ándalus y escolástica",
            listOf("Lección introductoria")
        ),
        CourseBlock(
            "BLOQUE III. Renacimiento, Imperio y Siglo de Oro",
            listOf("Lección introductoria")
        ),
        CourseBlock(
            "BLOQUE IV. Ilustración y crisis del Antiguo Régimen",
            listOf("Lección introductoria")
        ),
        CourseBlock(
            "BLOQUE V. Siglo XIX y primera mitad del XX: la filosofía española moderna",
            listOf("Lección introductoria")
        ),
        CourseBlock(
            "BLOQUE VI. Filosofía contemporánea: del siglo XX a Gustavo Bueno",
            listOf("Lección introductoria")
        )
    )
    val lessons = blocks.flatMap { it.lessonTitles }
    var completedLessonCount by remember { mutableIntStateOf(0) }
    var selectedLesson by remember { mutableStateOf<Int?>(null) }
    var selectedBlock by remember { mutableStateOf<Int?>(null) }
    var courseSelected by remember { mutableStateOf(false) }

    if (selectedLesson != null) {
        LessonDetail(
            lessonTitle = lessons[selectedLesson!!],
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
            val blockStart = blocks.take(blockIndex).sumOf { it.lessonTitles.size }

            CourseBlockLessons(
                block = blocks[blockIndex],
                blockNumber = blockIndex + 1,
                completedLessonCount = completedLessonCount,
                blockStartIndex = blockStart,
                onBack = { selectedBlock = null },
                onLessonSelected = { selectedLesson = blockStart + it }
            )
            return
        }

        CourseLessons(
            courseTitle = "Introducción a la filosofía española",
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                CourseCard(
                    title = "Introducción a la filosofía española",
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
    blocks: List<CourseBlock>,
    completedLessonCount: Int,
    onBack: () -> Unit,
    onBlockSelected: (Int) -> Unit
) {
    val totalLessons = blocks.sumOf { it.lessonTitles.size }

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(blocks.size) { index ->
                val blockStart = blocks.take(index).sumOf { it.lessonTitles.size }
                val blockCompleted = blockStart < completedLessonCount &&
                    blockStart + blocks[index].lessonTitles.size <= completedLessonCount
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
                                text = blocks[index].title,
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
    block: CourseBlock,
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
            text = block.title,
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(block.lessonTitles.size) { index ->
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
                                text = block.lessonTitles[index],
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
    lessonTitle: String,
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
            text = lessonTitle,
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
                    text = "Esta lección presenta los conceptos fundamentales necesarios para comprender $lessonTitle.",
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

@Composable
private fun MinigamePanel() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Text(
            text = "Minijuegos",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF26233A)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Aprende mientras juegas",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF77738A)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF4D3F91)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "M",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Próximamente",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun SabiaAppPreview() {
    SabiaTheme {
        SabiaApp()
    }
}