package com.budgetnest.Lumen.data.repository
// Cambia esto si tu carpeta de mappers tiene otro nombre exacto
import com.budgetnest.Lumen.data.local.Mappers.toEntity
import com.budgetnest.Lumen.data.local.Mappers.toDomain
import com.budgetnest.Lumen.data.local.Mappers.toDto
import com.budgetnest.Lumen.data.local.SessionManager
import com.budgetnest.Lumen.data.local.dao.GraficoDao
import com.budgetnest.Lumen.data.local.dao.ImporteDao
import com.budgetnest.Lumen.data.local.entities.GraficoEntity
import com.budgetnest.Lumen.data.local.entities.ImporteEntity
import com.budgetnest.Lumen.data.remote.dto.GraficoDto
import com.budgetnest.Lumen.data.remote.dto.ImporteDto
import com.budgetnest.Lumen.domain.model.AppError
import com.budgetnest.Lumen.domain.model.Grafico
import com.budgetnest.Lumen.domain.model.Importe
import com.budgetnest.Lumen.domain.model.Resource
import com.budgetnest.Lumen.domain.repository.ImporteRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ImporteRepositoryImpl(
    private val importeDao: ImporteDao,
    private val graficoDao: GraficoDao,
    private val sessionManager: SessionManager,
    private val supabase: SupabaseClient
) : ImporteRepository {


    override suspend fun sincronizarTodoDesdeNube(usuarioId: Int) {
        try {
            println("DEBUG_LUMEN: 📥 Iniciando sincronización total para usuario $usuarioId...")

            //Las columnas tiene que tener el mismo nombre de la columna de la bd de supabase.

            // 1. Traer el Gráfico de Supabase
            val graficoNube = supabase.from("graficos")
                .select { filter { eq("id_usuario_fk", usuarioId) } } // O el nombre que uses en Supabase
                .decodeSingleOrNull<GraficoDto>()

            if (graficoNube != null) {
                // Guardarlo en Room
                graficoDao.insertarGrafico(graficoNube.toEntity())
                println("DEBUG_LUMEN: 📂 Gráfico restaurado en Room.")

                // 2. Traer todos los Importes vinculados
                val importesNube = supabase.from("importes")
                    .select { filter { eq("id_grafico_fk", graficoNube.idGrafico) } }
                    .decodeList<ImporteDto>()

                if (importesNube.isNotEmpty()) {
                    val entidades = importesNube.map { it.toEntity() }
                    importeDao.insertarListaImportes(entidades)
                    println("DEBUG_LUMEN: ✅ Sincronizados ${entidades.size} importes.")
                }
            }
        } catch (e: Exception) {
            println("DEBUG_LUMEN: ⚠️ Error sincronizando: ${e.message}")
        }
    }

    override fun obtenerTodosLosImportes(): Flow<Resource<List<Importe>>> =
        sessionManager.getUserId().flatMapLatest { usuarioId ->
            if (usuarioId == null || usuarioId == 0) {
                flowOf(Resource.Success(emptyList()))
            } else {
                importeDao.getImportesPorUsuario(usuarioId).map { entities ->
                    Resource.Success(entities.map { it.toDomain() })
                }
            }
        }

    override fun obtenerImportePorId(id: Int): Flow<Resource<Importe>> =
        importeDao.getImporteById(id)
            .map { entity ->
                if (entity != null) {
                    Resource.Success(entity.toDomain())
                } else {
                    Resource.Error(AppError.NotFound)
                }
            }
            .onStart { emit(Resource.Loading) }
            .catch { e ->
                emit(Resource.Error(AppError.Unknown(e.message ?: "Error al buscar")))
            }


    override suspend fun guardarImporte(importe: Importe): Resource<Unit> {
        return try {
            // 1. Identificación del Usuario
            val usuarioId = sessionManager.getUserId().firstOrNull()
            println("DEBUG_LUMEN: -----------------------------------------")
            println("DEBUG_LUMEN: 🚀 INICIO PROCESO GUARDAR")
            println("DEBUG_LUMEN: 👤 Usuario en SessionManager: $usuarioId")

            if (usuarioId == null || usuarioId == 0) {
                println("DEBUG_LUMEN: 🚨 ALERTA ROJA. ID nulo o cero. Abortando.")
                return Resource.Error(AppError.Unknown("Sesión no válida"))
            }

            // 2. Búsqueda del Gráfico
            println("DEBUG_LUMEN: 🔍 Buscando en BD gráfico para Usuario ID: $usuarioId")
            val grafico = graficoDao.getGraficoUnicoPorUsuario(usuarioId)

            // 3. Decisión y Creación
            val idGraficoFinal = if (grafico == null) {
                println("DEBUG_LUMEN: 🆕 RESULTADO: No existe gráfico. CREANDO UNO NUEVO...")

                val nuevo = GraficoEntity(
                    idGrafico = 0,
                    nombre = "Mi Presupuesto $usuarioId",
                    fechaCreacion = Date(),
                    idUsuarioFK = usuarioId
                )
                println("DEBUG_LUMEN: 🧪 Intentando INSERTAR en BD: Gráfico para Usuario $usuarioId")
                val idGenerado = graficoDao.insertarGrafico(nuevo).toInt()

                // --- ☁️ NUEVO: SINCRONIZACIÓN DEL GRÁFICO CON SUPABASE ---
                // --- ☁️ SINCRONIZACIÓN DEL GRÁFICO CON SUPABASE ---
                try {
                    println("DEBUG_LUMEN: ☁️ Subiendo el nuevo gráfico a Supabase...")

                    // 1. Creamos el objeto de dominio con los nombres correctos
                    val graficoDominio = Grafico(
                        id = idGenerado,
                        nombre = nuevo.nombre,
                        // Convertimos el Date de Room a String para el Dominio/Supabase
                        fechaCreacion = nuevo.fechaCreacion.toString(),
                        usuarioId = usuarioId // Usamos el ID que ya tenemos en la función
                    )

                    // 2. Lo mandamos a la nube
                    supabase.from("graficos").insert(graficoDominio.toDto())

                    println("DEBUG_LUMEN: ☁️ ✅ ¡Gráfico creado en la nube con éxito!")
                } catch (e: Exception) {
                    println("DEBUG_LUMEN: ☁️ ⚠️ Fallo al subir gráfico: ${e.message}")
                }
                // -------------------------------------------------------


                println("DEBUG_LUMEN: ✅ BD ASIGNÓ ID GRÁFICO: $idGenerado (para usuario $usuarioId)")
                idGenerado
            } else {
                println("DEBUG_LUMEN: 📂 RESULTADO: Gráfico YA EXISTÍA (ID: ${grafico.idGrafico}, Usuario_FK: ${grafico.idUsuarioFK})")
                grafico.idGrafico
            }

            // 4. Preparación del Importe
            val entity = importe.toEntity().copy(
                graficoId = idGraficoFinal
            )
            println("DEBUG_LUMEN: 📝 Preparando Importe: '${entity.concepto}' -> Vincular a Gráfico: $idGraficoFinal")

            // 5. Inserción Final
            val idImporteGenerado = importeDao.insertarImporte(entity).toInt()
            println("DEBUG_LUMEN: ✅ ¡ÉXITO TOTAL! Importe guardado en base de datos supabase con ID: $idImporteGenerado....")
            println("DEBUG_LUMEN: -----------------------------------------")

            // --- EL FUTURO CÓDIGO DE LA NUBE IRÍA AQUÍ ---
            try {
                println("DEBUG_LUMEN: ☁️ Intentando subir a Supabase con ID: $idImporteGenerado...")
                // Traducimos el dato, pero USANDO el ID real que nos dio  localmente el mobil y
                // creamos una copia del importe original con el ID nuevo
                val importeConIdReal = importe.copy(id = idImporteGenerado)
                val importeParaLaNube = importeConIdReal.toDto(idGraficoFinal)
                // 2. Lo enviamos directamente a la tabla "importes"
                supabase.from("importes").insert(importeParaLaNube)

                println("DEBUG_LUMEN: ☁️ ¡ÉXITO TOTAL! Importe subido a Supabase correctamente.")
            } catch(e: Exception) {
                // Si da error (ej. modo avión activado), no pasa nada.
                // Room ya ha guardado el dato en el móvil antes.
                println("DEBUG_LUMEN: ⚠️ Fallo al subir a la nube: ${e.message}")
                println("DEBUG_LUMEN: ⚠️ El importe se queda guardado localmente en Room.")
            }
            // ---------------------------------------------




            Resource.Success(Unit)

        } catch (e: Exception) {
            println("DEBUG_LUMEN: ❌ ERROR CRÍTICO: ${e.message}")
            e.printStackTrace()
            Resource.Error(AppError.Unknown(e.message ?: "Error desconocido"))
        }
    }

    override suspend fun eliminarImporte(importe: Importe): Resource<Unit> {


        return try {

            /*Hacemos val entity = importe.toEntity() una sola vez al principio.
             Así usamos esa misma entity tanto para darle el ID a Supabase como para dársela a Room.
             Es más limpio, más rápido y el código se entiende mejor.*/

            val entity = importe.toEntity()
            //  BORRAR EN SUPABASE (La Nube)
            println("DEBUG_LUMEN: 🗑️ Borrando en Supabase ID: ${entity.idImporte}")
            supabase.from("importes").delete {
                filter { eq("id_importe", entity.idImporte) } //Eliminar de la nube
            }

            importeDao.eliminarImporte(entity) //Elimina del local

            println("DEBUG_LUMEN: ✅ Borrado de ambos sitios con éxito.")
            Resource.Success(Unit)

        } catch (e: Exception) {
            println("DEBUG_LUMEN: ⚠️ Error en borrado: ${e.message}")
            Resource.Error(AppError.Unknown(e.message ?: "Error al eliminar"))
        }
    }
    override fun obtenerBalanceTotal(): Flow<Resource<Double>> =
        sessionManager.getUserId().flatMapLatest { usuarioId ->
            if (usuarioId == null || usuarioId == 0) {
                flowOf(Resource.Success(0.0))
            } else {
                println("DEBUG_LUMEN: Calculando balance real para usuario: $usuarioId")
                importeDao.getBalanceTotalUsuario(usuarioId).map { total ->
                    // Forzamos el casting a la clase base Resource para que acepte Loading/Error
                    Resource.Success(total ?: 0.0) as Resource<Double>
                }
            }
        }
            .onStart {
                // Ahora sí lo aceptará
                emit(Resource.Loading)
            }
            .catch { e ->
                println("DEBUG_LUMEN: ❌ Error en balance: ${e.message}")
                // Ahora sí lo aceptará
                emit(Resource.Error(AppError.Unknown(e.message ?: "Error en balance")))
            }





}




