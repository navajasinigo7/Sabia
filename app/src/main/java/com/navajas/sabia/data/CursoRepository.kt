package com.navajas.sabia.data

data class Leccion(
    val id: String,
    val titulo: String,
    val contenido: String,
    val fraseClave: String
)

data class Bloque(
    val id: String,
    val orden: Int,
    val titulo: String,
    val leccionId: String
)

data class Curso(
    val id: String,
    val titulo: String,
    val descripcion: String,
    val autorPrincipal: String,
    val bloques: List<Bloque>
)

object CursoRepository {
    val lecciones = listOf(
        Leccion(
            id = "l1-raices",
            titulo = "Grecia, Roma y la Hispania antigua",
            contenido = "La tradición filosófica española se asienta sobre el legado griego y romano, que llega a Hispania a través de las instituciones, el derecho y la cultura clásica. Antes del cristianismo, las comunidades hispanas dialogan con corrientes helenistas y una idea práctica de la virtud y la ciudad.",
            fraseClave = "La filosofía española comienza con una herencia clásica compartida."
        ),
        Leccion(
            id = "l2-edad-media",
            titulo = "Cristianismo, Al-Ándalus y escolástica",
            contenido = "En la Edad Media conviven cristianismo, judaísmo y cultura islámica, dando lugar a debates y traducciones decisivas en la Península. Pensadores conectados con Toledo, Córdoba y la escolástica enlazan fe y razón para explicar el mundo.",
            fraseClave = "La convivencia cultural hizo posible una filosofía de diálogos y traducciones."
        ),
        Leccion(
            id = "l3-renacimiento",
            titulo = "Renacimiento, Imperio y Siglo de Oro",
            contenido = "El humanismo renacentista transforma la educación y recupera el estudio de textos clásicos desde una perspectiva crítica. En la literatura y la filosofía del Siglo de Oro destacan la pregunta por el libre albedrío, la libertad y el poder del Imperio.",
            fraseClave = "El Siglo de Oro lleva la reflexión sobre la libertad al centro."
        ),
        Leccion(
            id = "l4-ilustracion",
            titulo = "Ilustración y crisis del Antiguo Régimen",
            contenido = "La Ilustración española promueve la educación, la ciencia y la reforma institucional, aunque se desarrolla bajo fuertes límites políticos. Esta etapa abre una disputa entre tradición, progreso y modernización que culmina con la crisis del Antiguo Régimen.",
            fraseClave = "Ilustrar significa reformar sin perder de vista la tradición."
        ),
        Leccion(
            id = "l5-siglo-xix-xx",
            titulo = "Krausismo, regeneracionismo y generación del 98",
            contenido = "En el siglo XIX, el krausismo y la Institución Libre de Enseñanza impulsan la ética, la educación y la renovación cultural. Ortega y Gasset, Unamuno y otras voces del noventa y ocho analizan la decadencia, la historia y el papel moderno de España.",
            fraseClave = "Modernizar España exige también reflexionar sobre su identidad histórica."
        ),
        Leccion(
            id = "l6-contemporanea",
            titulo = "Del siglo XX a Gustavo Bueno",
            contenido = "El pensamiento español del siglo XX combina exilio, recuperación democrática y nuevas formas de analizar la sociedad. Gustavo Bueno desarrolla el materialismo filosófico, una teoría que afirma que la filosofía debe explicar los objetos desde sus relaciones reales.",
            fraseClave = "La filosofía contemporánea estudia España desde la práctica y la historia."
        )
    )

    val curso = Curso(
        id = "curso-filosofia-espanola",
        titulo = "Introducción a la filosofía española",
        descripcion = "Recorrido por las principales etapas del pensamiento español.",
        autorPrincipal = "Equipo Sabia",
        bloques = listOf(
            Bloque(
                id = "bloque-1",
                orden = 1,
                titulo = "BLOQUE I. Las raíces: Grecia, Roma y la Hispania antigua",
                leccionId = "l1-raices"
            ),
            Bloque(
                id = "bloque-2",
                orden = 2,
                titulo = "BLOQUE II. La Edad Media: cristianismo, Al-Ándalus y escolástica",
                leccionId = "l2-edad-media"
            ),
            Bloque(
                id = "bloque-3",
                orden = 3,
                titulo = "BLOQUE III. Renacimiento, Imperio y Siglo de Oro",
                leccionId = "l3-renacimiento"
            ),
            Bloque(
                id = "bloque-4",
                orden = 4,
                titulo = "BLOQUE IV. Ilustración y crisis del Antiguo Régimen",
                leccionId = "l4-ilustracion"
            ),
            Bloque(
                id = "bloque-5",
                orden = 5,
                titulo = "BLOQUE V. Siglo XIX y primera mitad del XX: la filosofía española moderna",
                leccionId = "l5-siglo-xix-xx"
            ),
            Bloque(
                id = "bloque-6",
                orden = 6,
                titulo = "BLOQUE VI. Filosofía contemporánea: del siglo XX a Gustavo Bueno",
                leccionId = "l6-contemporanea"
            )
        )
    )

    fun leccionPorId(id: String): Leccion =
        lecciones.first { it.id == id }
}
