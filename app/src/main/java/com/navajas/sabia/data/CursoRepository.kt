package com.navajas.sabia.data

data class CourseBlock(
    val title: String,
    val lessonTitles: List<String>
)

object CursoRepository {
    val courseTitle = "Introducción a la filosofía española"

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
}
