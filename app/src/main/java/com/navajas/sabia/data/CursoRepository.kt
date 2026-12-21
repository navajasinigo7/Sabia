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
    @SerialName("categoria")
    val categoria: String,
    @SerialName("total_lecciones")
    val totalLecciones: Int = 0,
    @SerialName("orden")
    val orden: Int = 0,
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

    var cachedCurso: Curso? = null
    var cachedCursos: List<Curso> = emptyList()
    var cachedBloques: List<Bloque> = emptyList()
    var cachedLecciones: List<Leccion> = emptyList()
    var cachedBloquesPorCurso: Map<Long, List<Bloque>> = emptyMap()
    var cachedLeccionesPorCurso: Map<Long, List<Leccion>> = emptyMap()
    var remoteDataLoaded = false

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

    suspend fun fetchBloquesPorCurso(cursoId: Long): List<Bloque> =
        try {
            val result = SupabaseClientProvider.client
                .postgrest
                .from("bloques")
                .select(Columns.raw("id,id_curso,nombre,orden,activo")) {
                    filter {
                        eq("id_curso", cursoId)
                        eq("activo", true)
                    }
                    order("orden", Order.ASCENDING)
                }

            Log.d(
                TAG,
                "Bloques recibidos curso $cursoId: ${result.data}"
            )

            result.decodeList<Bloque>().sortedBy { it.orden }
        } catch (error: Throwable) {
            Log.e(
                TAG,
                "Error exacto al consultar bloques del curso $cursoId: " +
                    "${error.javaClass.simpleName}: ${error.message}",
                error
            )
            emptyList()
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
                .select(Columns.raw("id_curso,nombre,categoria,total_lecciones,orden,activo")) {
                    filter { eq("activo", true) }
                    order("orden", Order.ASCENDING)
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
            cursos.sortedWith(
                compareBy<Curso> { curso ->
                    when (curso.categoria.trim().lowercase()) {
                        "iniciacion", "iniciación" -> 0
                        "autores" -> 1
                        "debate" -> 2
                        else -> 3
                    }
                }.thenBy { it.orden }
            )
        } catch (error: Throwable) {
            Log.e(
                TAG,
                "Error exacto al consultar Supabase Cursos: ${error.javaClass.simpleName}: ${error.message}",
                error
            )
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
                return emptyList()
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
            throw error
        }
    }

    suspend fun fetchCursoCompleto(): Boolean {
        if (remoteDataLoaded) return true

        return try {
            val cursosRemotos = fetchCursos()
            if (cursosRemotos.isEmpty()) return false

            val bloquesPorCurso = mutableMapOf<Long, List<Bloque>>()
            val leccionesPorCurso = mutableMapOf<Long, List<Leccion>>()

            cursosRemotos.forEach { cursoRemoto ->
                val bloquesRemotos = fetchBloquesPorCurso(cursoRemoto.idCurso)
                val leccionesRemotas = fetchLecciones(cursoRemoto.idCurso)
                bloquesPorCurso[cursoRemoto.idCurso] = bloquesRemotos
                leccionesPorCurso[cursoRemoto.idCurso] =
                    leccionesRemotas.sortedBy { it.orden }
            }

            cachedCursos = cursosRemotos
            cachedCurso = cursosRemotos.firstOrNull()
            cachedBloquesPorCurso = bloquesPorCurso
            cachedLeccionesPorCurso = leccionesPorCurso
            cachedBloques = bloquesPorCurso[cachedCurso?.idCurso] ?: emptyList()
            cachedLecciones = leccionesPorCurso[cachedCurso?.idCurso] ?: emptyList()
            remoteDataLoaded = true
            true
        } catch (error: Throwable) {
            Log.e(
                TAG,
                "Error cargando datos completos del curso: " +
                    "${error.javaClass.simpleName}: ${error.message}",
                error
            )
            false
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
