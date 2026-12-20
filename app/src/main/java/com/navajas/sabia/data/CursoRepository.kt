package com.navajas.sabia.data

import android.util.Log
import com.navajas.sabia.BuildConfig
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.*
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Curso(
    @SerialName("id_curso")
    val idCurso: Long,
    @SerialName("nombre")
    val nombre: String,
    @SerialName("nivel")
    val nivel: String,
    @SerialName("total_lecciones")
    val totalLecciones: Int = 0,
    @SerialName("activo")
    val activo: Boolean
)

@Serializable
data class Leccion(
    @SerialName("id")
    val id: Long,
    @SerialName("id_curso")
    val idCurso: Long,
    @SerialName("id_bloque")
    val idBloque: Long = 0,
    @SerialName("nombre")
    val nombre: String,
    @SerialName("contenido")
    val contenido: String,
    @SerialName("orden")
    val orden: Int,
    @SerialName("activo")
    val activo: Boolean
)

@Serializable
data class Bloque(
    @SerialName("id")
    val id: Long,
    @SerialName("id_curso")
    val idCurso: Long,
    @SerialName("nombre")
    val nombre: String,
    @SerialName("orden")
    val orden: Int,
    @SerialName("activo")
    val activo: Boolean
)

@Serializable
data class Pregunta(
    @SerialName("id")
    val id: Long,
    @SerialName("id_bloque")
    val idBloque: Long,
    @SerialName("pregunta")
    val pregunta: String,
    @SerialName("opcion_a")
    val opcionA: String,
    @SerialName("opcion_b")
    val opcionB: String,
    @SerialName("opcion_c")
    val opcionC: String,
    @SerialName("opcion_d")
    val opcionD: String,
    @SerialName("correcta")
    val correcta: String,
    @SerialName("activo")
    val activo: Boolean,
    @SerialName("explicacion")
    val explicacion: String = "",
    @SerialName("orden")
    val orden: Int = 0
)

object CursoRepository {
    private const val TAG = "SabiaRepo"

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
            idBloque = 1,
            nombre = "Grecia: el nacimiento de la filosofía",
            contenido = "En Grecia surgió la filosofía como búsqueda racional de los primeros principios y del sentido de la naturaleza. Sócrates, Platón y Aristóteles dieron forma a preguntas que todavía siguen siendo centrales.",
            orden = 1,
            activo = true
        ),
        Leccion(
            id = 2,
            idCurso = 1,
            idBloque = 2,
            nombre = "Roma",
            contenido = "La filosofía romana integró las tradiciones griegas y las hizo practicables para la vida cotidiana y política. El estoicismo, el epicureísmo y el escepticismo influyeron especialmente en el mundo romano.",
            orden = 2,
            activo = true
        ),
        Leccion(
            id = 3,
            idCurso = 1,
            idBloque = 3,
            nombre = "Séneca y la Hispania romana",
            contenido = "Séneca, nacido en Hispania romana, llevó las ideas estoicas al centro de la reflexión moral y política. Sus cartas y escritos muestran que la libertad interior puede practicarse frente a las dificultades.",
            orden = 3,
            activo = true
        ),
        Leccion(
            id = 4,
            idCurso = 1,
            idBloque = 4,
            nombre = "Cristianismo",
            contenido = "El cristianismo reformuló la filosofía mediante las preguntas sobre Dios, la fe, la revelación y el destino humano. Agustín y otros pensadores relacionaron la tradición clásica con la doctrina cristiana.",
            orden = 4,
            activo = true
        ),
        Leccion(
            id = 5,
            idCurso = 1,
            idBloque = 5,
            nombre = "Edad Media y escolástica",
            contenido = "La escolástica medieval intentó unir fe y razón mediante métodos rigurosos de diálogo y demostración. Universidades y monasterios impulsaron debates sobre el ser, el conocimiento y la moral.",
            orden = 5,
            activo = true
        ),
        Leccion(
            id = 6,
            idCurso = 1,
            idBloque = 6,
            nombre = "Siglo de Oro y humanismo",
            contenido = "El humanismo recuperó los autores clásicos y situó al ser humano en el centro del conocimiento y la educación. En el Siglo de Oro español, filosofía y literatura convivieron en una reflexión intensa sobre la libertad.",
            orden = 6,
            activo = true
        )
    )

    fun leccionPorId(id: Long): Leccion =
        lecciones.first { it.id == id }

    suspend fun fetchBloques(): List<Bloque> {
        Log.d(
            TAG,
            "Consultando Supabase tabla bloques"
        )

        return try {
            val result = SupabaseClientProvider.client
                .postgrest
                .from("bloques")
                .select(Columns.raw("id,id_curso,nombre,orden,activo"))

            Log.d(
                TAG,
                "Bloques recibidos: ${result.data}"
            )

            val bloques = result.decodeList<Bloque>()
                .sortedBy { it.orden }

            Log.d(
                "SabiaRepo",
                "Bloques recibidos: ${bloques.map { it.nombre }}"
            )

            Log.d(
                TAG,
                "Datos recibidos desde Supabase (bloques): " +
                    bloques.joinToString { "${it.id}:${it.nombre}" }
            )
            bloques
        } catch (error: Throwable) {
            Log.e(
                TAG,
                "Error exacto al consultar Supabase bloques: " +
                    "${error.javaClass.simpleName}: ${error.message}",
                error
            )
            emptyList()
        }
    }

    suspend fun fetchCursos(): List<Curso> {
        Log.d(
            TAG,
            "URL=${BuildConfig.SUPABASE_URL} KEY_LEN=${BuildConfig.SUPABASE_PUBLISHABLE_KEY.length}"
        )
        Log.d(
            TAG,
            "Consultando Supabase Cursos en ${BuildConfig.SUPABASE_URL}; filtro activo=true"
        )

        return try {
            val result = SupabaseClientProvider.client
                .postgrest
                .from("Cursos")
                .select(Columns.raw("id_curso,nombre,nivel,total_lecciones,activo")) {
                    filter { eq("activo", true) }
                }

            Log.d(
                TAG,
                "Cuerpo crudo recibido de Supabase tabla Cursos: ${result.data}"
            )

            val cursos = try {
                result.decodeList<Curso>()
            } catch (decodeError: Throwable) {
                Log.e(
                    TAG,
                    "Error exacto de decodificacion Supabase Cursos: " +
                        "${decodeError.javaClass.simpleName}: ${decodeError.message}",
                    decodeError
                )
                throw decodeError
            }

            if (cursos.isEmpty()) {
                Log.w(
                    TAG,
                    "Supabase devolvió una lista vacía para Cursos activo=true; no se usa fallback remoto."
                )
                throw IllegalStateException("Supabase Cursos devolvió una lista vacía")
            }

            Log.d(
                TAG,
                "Datos recibidos desde Supabase (Cursos): ${cursos.size} curso(s); " +
                    "primer nombre=${cursos.first().nombre}"
            )
            cursos
        } catch (error: Throwable) {
            Log.e(
                TAG,
                "Error exacto al consultar Supabase Cursos: ${error.javaClass.simpleName}: ${error.message}",
                error
            )
            Log.w(TAG, "Fallback local disponible en CursoRepository.curso")
            throw error
        }
    }

    suspend fun fetchLecciones(cursoId: Long): List<Leccion> {
        Log.d(
            TAG,
            "Consultando Supabase lecciones: id_curso=$cursoId, activo=true, orden=asc"
        )

        return try {
            val result = SupabaseClientProvider.client
                .postgrest
                .from("lecciones")
                .select(Columns.raw("id,id_curso,id_bloque,nombre,contenido,orden,activo")) {
                    filter {
                        eq("activo", true)
                        eq("id_curso", cursoId)
                    }
                    order("orden", Order.ASCENDING)
                }

            Log.d(
                TAG,
                "Lecciones recibidas: ${result.data}"
            )

            val leccionesRemotas = try {
                result.decodeList<Leccion>()
            } catch (decodeError: Throwable) {
                Log.e(
                    TAG,
                    "Error exacto de decodificacion Supabase lecciones: " +
                        "${decodeError.javaClass.simpleName}: ${decodeError.message}",
                    decodeError
                )
                throw decodeError
            }

            if (leccionesRemotas.isEmpty()) {
                Log.w(
                    TAG,
                    "Supabase devolvió una lista vacía para lecciones activo=true e id_curso=$cursoId"
                )
                throw IllegalStateException("Supabase lecciones devolvió una lista vacía")
            }

            val leccionesOrdenadas = leccionesRemotas.sortedBy { it.orden }
            Log.d(
                TAG,
                "Datos recibidos desde Supabase (lecciones): " +
                    "${leccionesOrdenadas.size}; orden=${leccionesOrdenadas.joinToString { it.orden.toString() }}"
            )
            leccionesOrdenadas
        } catch (error: Throwable) {
            Log.e(
                TAG,
                "Error exacto al consultar Supabase lecciones: ${error.javaClass.simpleName}: ${error.message}",
                error
            )
            Log.w(TAG, "Fallback local disponible en CursoRepository.lecciones")
            throw error
        }
    }

    suspend fun fetchPreguntasPorBloque(idBloque: Long): List<Pregunta> {
        Log.d(
            TAG,
            "Consultando preguntas: id_bloque=$idBloque, activo=true"
        )

        return try {
            val result = SupabaseClientProvider.client
                .postgrest
                .from("preguntas")
                .select(
                    Columns.raw(
                        "id,id_bloque,pregunta,opcion_a,opcion_b,opcion_c,opcion_d,correcta,activo,explicacion,orden"
                    )
                ) {
                    filter {
                        eq("activo", true)
                        eq("id_bloque", idBloque)
                    }
                    order("orden", Order.ASCENDING)
                }

            Log.d(
                "SabiaRepo",
                "Preguntas bloque $idBloque: ${result.data}"
            )

            val preguntas = result.decodeList<Pregunta>()
                .sortedBy { it.orden }

            Log.d(
                "SabiaRepo",
                "Preguntas recibidas bloque $idBloque: ${preguntas.size}"
            )
            preguntas
        } catch (error: Throwable) {
            Log.e(
                TAG,
                "Error exacto al consultar preguntas del bloque $idBloque: " +
                    "${error.javaClass.simpleName}: ${error.message}",
                error
            )
            emptyList()
        }
    }
}
