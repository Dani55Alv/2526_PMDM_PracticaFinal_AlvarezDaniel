package com.budgetnest.Lumen.data.repository
// Cambia esto si tu carpeta de mappers tiene otro nombre exacto
import com.budgetnest.Lumen.data.local.Mappers.toEntity
import com.budgetnest.Lumen.data.local.Mappers.toDomain
import com.budgetnest.Lumen.data.local.SessionManager
import com.budgetnest.Lumen.data.local.dao.GraficoDao
import com.budgetnest.Lumen.data.local.dao.ImporteDao
import com.budgetnest.Lumen.data.local.entities.GraficoEntity
import com.budgetnest.Lumen.data.local.entities.ImporteEntity
import com.budgetnest.Lumen.domain.model.AppError
import com.budgetnest.Lumen.domain.model.Importe
import com.budgetnest.Lumen.domain.model.Resource
import com.budgetnest.Lumen.domain.repository.ImporteRepository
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
    private val sessionManager: SessionManager
) : ImporteRepository {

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
            importeDao.insertarImporte(entity)
            println("DEBUG_LUMEN: ✅ ¡ÉXITO TOTAL! Importe guardado en base de datos.")
            println("DEBUG_LUMEN: -----------------------------------------")

            Resource.Success(Unit)

        } catch (e: Exception) {
            println("DEBUG_LUMEN: ❌ ERROR CRÍTICO: ${e.message}")
            e.printStackTrace()
            Resource.Error(AppError.Unknown(e.message ?: "Error desconocido"))
        }
    }

    override suspend fun eliminarImporte(importe: Importe): Resource<Unit> {
        return try {
            importeDao.eliminarImporte(importe.toEntity())
            Resource.Success(Unit)
        } catch (e: Exception) {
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




