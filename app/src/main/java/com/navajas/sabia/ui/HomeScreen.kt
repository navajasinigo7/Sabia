package com.navajas.sabia.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.navajas.sabia.ui.theme.SabiaTheme
import com.navajas.sabia.data.ProgresoLocalRepository
import com.navajas.sabia.data.CursoRepository
import com.navajas.sabia.ui.theme.SabiaPaper
import com.navajas.sabia.ui.theme.SabiaPrimary
import com.navajas.sabia.ui.theme.SabiaCard
import com.navajas.sabia.ui.theme.SabiaSidebar
import com.navajas.sabia.ui.theme.SabiaAccent

@Composable
fun SabiaApp(modifier: Modifier = Modifier) {
    var selectedTab by remember { mutableIntStateOf(0) }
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

    LaunchedEffect(Unit) {
        CursoRepository.fetchCursoCompleto()
    }

    Row(
        modifier = modifier
            .fillMaxSize()
            .background(SabiaPaper)
    ) {
        if (!courseOpen) {
            LeftNavigation(
                selectedTab = selectedTab,
                monedas = monedas,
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
    monedas: Int,
    onTabSelected: (Int) -> Unit
) {
    Surface(
        modifier = Modifier
            .width(76.dp)
            .fillMaxSize(),
        color = SabiaSidebar,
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
                text = "",
                style = MaterialTheme.typography.titleLarge,
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "$monedas reales",
                color = SabiaAccent,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(30.dp))

            NavigationItem(
                initial = "C",
                selected = selectedTab == 0,
                onClick = { onTabSelected(0) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            NavigationItem(
                initial = "J",
                selected = selectedTab == 1,
                onClick = { onTabSelected(1) }
            )
        }
    }
}

@Composable
private fun NavigationItem(
    initial: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val background = if (selected) SabiaCard else SabiaSidebar
    val foreground = if (selected) SabiaSidebar else Color.White

    Column(
        modifier = Modifier
            .width(68.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(background)
                .then(
                    if (!selected) {
                        Modifier.border(1.dp, Color.White, CircleShape)
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initial,
                color = foreground,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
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
