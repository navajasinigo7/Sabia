package com.navajas.sabia.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.navajas.sabia.ui.theme.SabiaTheme
import com.navajas.sabia.data.ProgresoLocalRepository

@Composable
fun SabiaApp(modifier: Modifier = Modifier) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var navigationExpanded by remember { mutableStateOf(true) }
    var courseOpen by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val progresoRepository = remember { ProgresoLocalRepository(context.applicationContext) }
    val completedLessonIds = remember {
        mutableStateSetOf<Long>().apply {
            progresoRepository.getCompletedLessonIds()
                .mapNotNull { it.toLongOrNull() }
                .forEach { add(it) }
        }
    }
    var monedas by remember { mutableIntStateOf(progresoRepository.getCoins()) }
    val completedTestBlockIds = remember {
        mutableStateSetOf<Long>().apply {
            progresoRepository.getCompletedTestBlockIds()
                .mapNotNull { it.toLongOrNull() }
                .forEach { add(it) }
        }
    }

    Row(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF7F8FC))
    ) {
        if (!courseOpen) {
            LeftNavigation(
                selectedTab = selectedTab,
                expanded = navigationExpanded,
                monedas = monedas,
                onExpandedChange = { navigationExpanded = it },
                onTabSelected = { selectedTab = it }
            )
        }

        when (selectedTab) {
            0 -> CursoScreen(
                completedLessonIds = completedLessonIds,
                monedas = monedas,
                completedTestBlockIds = completedTestBlockIds,
                onCompletedLessonChange = { lessonId ->
                    completedLessonIds.add(lessonId)
                    progresoRepository.setCompletedLessonIds(
                        completedLessonIds.map { it.toString() }.toSet()
                    )
                },
                onTestCompleted = { blockId, aciertos, total ->
                    if (completedTestBlockIds.add(blockId)) {
                        monedas += aciertos
                        progresoRepository.setCoins(monedas)
                        progresoRepository.setCompletedTestBlockIds(
                            completedTestBlockIds.map { it.toString() }.toSet()
                        )
                        progresoRepository.setBlockTestResult(blockId, aciertos, total)
                    }
                },
                getBlockTestResult = { blockId ->
                    progresoRepository.getBlockTestResult(blockId)
                },
                onCourseOpenChange = { courseOpen = it }
            )
            1 -> MinigameScreen(completedLessonIds = completedLessonIds)
        }
    }
}

@Composable
private fun LeftNavigation(
    selectedTab: Int,
    expanded: Boolean,
    monedas: Int,
    onExpandedChange: (Boolean) -> Unit,
    onTabSelected: (Int) -> Unit
) {
    Surface(
        modifier = Modifier
            .width(if (expanded) 92.dp else 52.dp)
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
                text = if (expanded) "S" else "›",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onExpandedChange(!expanded) }
            )

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (expanded) "$monedas reales" else "$monedas",
                color = Color.White,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(30.dp))

            NavigationItem(
                label = "Cursos",
                initial = "C",
                expanded = expanded,
                selected = selectedTab == 0,
                onClick = { onTabSelected(0) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            NavigationItem(
                label = "Minijuego",
                initial = "M",
                expanded = expanded,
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
    expanded: Boolean,
    selected: Boolean,
    onClick: () -> Unit
) {
    val background = if (selected) Color(0xFFFFFFFF) else Color(0xFF6255A3)
    val foreground = if (selected) Color(0xFF4D3F91) else Color.White

    Column(
        modifier = Modifier
            .width(if (expanded) 84.dp else 44.dp)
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
        if (expanded) {
            Text(
                text = label,
                color = foreground,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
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
