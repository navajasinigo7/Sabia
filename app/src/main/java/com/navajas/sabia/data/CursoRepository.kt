package com.navajas.sabia.data

import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.*
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Curso(
    @SerialName("id_curso")
    val idCurso: Long,
    val nombre: String,
    val nivel: String,
    @SerialName("total_lecciones")
    val totalLecciones: Int,
    val activo: Boolean
)

@Serializable
data class Leccion(
    val id: Long,
    @SerialName("id_curso")
    val idCurso: Long,
    val nombre: String,
    val contenido: String,
    val orden: Int,
    val activo: Boolean
)

object CursoRepository {
    val curso = Curso(
        idCurso = 1,
        nombre = "Historia general de la filosofía",
        nivel = "iniciacion",
        totalLecciones = 6,
        activo = true
    )

    val lecciones = listOf(
        Leccion(
            id = 1,
            idCurso = 1,
            nombre = "Grecia: el nacimiento de la filosofía",
            contenido = "En Grecia surgió la filosofía como búsqueda racional de los primeros principios y del sentido de la naturaleza. Sócrates, Platón y Aristóteles dieron forma a preguntas que todavía siguen siendo centrales.",
            orden = 1,
            activo = true
        ),
        Leccion(
            id = 2,
            idCurso = 1,
            nombre = "Roma",
            contenido = "La filosofía romana integró las tradiciones griegas y las hizo practicables para la vida cotidiana y política. El estoicismo, el epicureísmo y el escepticismo influyeron especialmente en el mundo romano.",
            orden = 2,
            activo = true
        ),
        Leccion(
            id = 3,
            idCurso = 1,
            nombre = "Séneca y la Hispania romana",
            contenido = "Séneca, nacido en Hispania romana, llevó las ideas estoicas al centro de la reflexión moral y política. Sus cartas y escritos muestran que la libertad interior puede practicarse frente a las dificultades.",
            orden = 3,
            activo = true
        ),
        Leccion(
            id = 4,
            idCurso = 1,
            nombre = "Cristianismo",
            contenido = "El cristianismo reformuló la filosofía mediante las preguntas sobre Dios, la fe, la revelación y el destino humano. Agustín y otros pensadores relacionaron la tradición clásica con la doctrina cristiana.",
            orden = 4,
            activo = true
        ),
        Leccion(
            id = 5,
            idCurso = 1,
            nombre = "Edad Media y escolástica",
            contenido = "La escolástica medieval intentó unir fe y razón mediante métodos rigurosos de diálogo y demostración. Universidades y monasterios impulsaron debates sobre el ser, el conocimiento y la moral.",
            orden = 5,
            activo = true
        ),
        Leccion(
            id = 6,
            idCurso = 1,
            nombre = "Siglo de Oro y humanismo",
            contenido = "El humanismo recuperó los autores clásicos y situó al ser humano en el centro del conocimiento y la educación. En el Siglo de Oro español, filosofía y literatura convivieron en una reflexión intensa sobre la libertad.",
            orden = 6,
            activo = true
        )
    )

    fun leccionPorId(id: Long): Leccion =
        lecciones.first { it.id == id }

    suspend fun fetchCursos(): List<Curso> =
        SupabaseClientProvider.client
            .postgrest
            .from("Cursos")
            .select {
                filter {
                    eq("activo", true)
                }
            }
            .decodeList<Curso>()

    suspend fun fetchLecciones(cursoId: Long): List<Leccion> =
        SupabaseClientProvider.client
            .postgrest
            .from("lecciones")
            .select {
                filter {
                    eq("activo", true)
                    eq("id_curso", cursoId)
                }
                order("orden", Order.ASCENDING)
            }
            .decodeList<Leccion>()
}
