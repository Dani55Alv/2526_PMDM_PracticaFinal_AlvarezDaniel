package com.budgetnest.Lumen.data.repository

import com.budgetnest.Lumen.data.local.dao.ImporteDao
import com.budgetnest.Lumen.data.local.entities.ImporteEntity
import com.budgetnest.Lumen.domain.model.AppError
import com.budgetnest.Lumen.domain.model.Importe
import com.budgetnest.Lumen.domain.model.Resource
import com.budgetnest.Lumen.domain.repository.ImporteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import java.text.SimpleDateFormat
import java.util.Locale
class MockImporteRepositoryImpl(
    private val importeDao: ImporteDao
) : ImporteRepository {

    override fun obtenerTodosLosImportes(): Flow<Resource<List<Importe>>> =
        importeDao.getAllImportes()
            .map { entities ->
                val domainList = entities.map { it.toDomain() }
                Resource.Success(domainList) as Resource<List<Importe>>
            }
            .onStart { emit(Resource.Loading) }
            .catch { e ->
                emit(Resource.Error(AppError.Unknown(e.message ?: "Error en DB")))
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

    override suspend fun guardarImporte(importe: Importe, idGrafico: Int): Resource<Unit> {
        return try {
            // Usamos el mapper que creamos antes pasando el idGrafico
            val entity = importe.toEntity(idGrafico)
            importeDao.insertarImporte(entity)
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(AppError.Unknown(e.message ?: "Error"))
        }
    }
    override suspend fun eliminarImporte(importe: Importe): Resource<Unit> {
        return try {

            importeDao.eliminarImporte(importe.toEntity(importe.graficoId))
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(AppError.Unknown(e.message ?: "Error al eliminar"))
        }
    }

    override fun obtenerBalanceTotal(): Flow<Resource<Double>> =
        importeDao.getSumOfImportes()
            .map { total ->
                Resource.Success(total ?: 0.0) as Resource<Double>
            }
            .onStart { emit(Resource.Loading) }
            .catch { e ->
                emit(Resource.Error(AppError.Unknown(e.message ?: "Error en balance")))
            }
}

/**
 * MAPPERS: Si 'cantidad' o 'concepto' salen en rojo,
 * cámbialos por el nombre exacto que pusiste en tus clases Importe e ImporteEntity.
 */
fun ImporteEntity.toDomain(): Importe {
    // Creamos un formateador para convertir Date a String
    val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    return Importe(
        id = this.idImporte,              // Mapea idImporte -> id
        valorImporte = this.valorImporte,
        concepto = this.concepto,
        // Convertimos el Date de la Entity al String que espera el modelo
        fechaCreacion = formatter.format(this.fechaCreacion),
        categoria = this.categoria,
        graficoId = this.graficoId
    )
}
fun Importe.toEntity(idDelGrafico: Int): ImporteEntity {
    // 1. Necesitamos convertir el String de la fecha de vuelta a un objeto Date
    val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    // Intentamos convertir la fecha, si falla usamos la fecha actual por defecto
    val fechaComoDate = try {
        formatter.parse(this.fechaCreacion) ?: java.util.Date()
    } catch (e: Exception) {
        java.util.Date()
    }

    return ImporteEntity(
        idImporte = this.id,
        valorImporte = this.valorImporte,
        concepto = this.concepto,
        fechaCreacion = fechaComoDate,      // <--- Ahora pasamos un Date, no un String
        categoria = this.categoria,
        graficoId = idDelGrafico
    )
}