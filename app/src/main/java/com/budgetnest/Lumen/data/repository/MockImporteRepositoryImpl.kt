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
    override suspend fun guardarImporte(importe: Importe): Resource<Unit> {
        return try {
            // 1. Usamos tu función mapper toEntity() para traducir el dato
            val entity = importe.toEntity()

            // 2. Le decimos al DAO de Room que lo guarde en la base de datos
            importeDao.insertarImporte(entity)

            // 3. Devolvemos un éxito si todo ha ido bien
            Resource.Success(Unit)
        } catch (e: Exception) {
            // 4. Si algo falla, devolvemos el error atrapado
            Resource.Error(AppError.Unknown(e.message ?: "Error al guardar el importe"))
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
 * MAPPERS: Transforman entre Entity de Room y Modelo de la UI
 */
fun ImporteEntity.toDomain(): Importe {
    val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    return Importe(
        id = this.idImporte,
        valorImporte = this.valorImporte,
        concepto = this.concepto,
        fechaCreacion = formatter.format(this.fechaCreacion),
        categoria = this.categoria,
        graficoId = this.graficoId
    )
}

fun Importe.toEntity(): ImporteEntity {
    val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    val fechaComoDate = try {
        formatter.parse(this.fechaCreacion) ?: java.util.Date()
    } catch (e: Exception) {
        java.util.Date()
    }

    return ImporteEntity(
        idImporte = this.id,
        valorImporte = this.valorImporte,
        concepto = this.concepto,
        fechaCreacion = fechaComoDate,
        categoria = this.categoria,
        graficoId = this.graficoId // Lo sacamos directo de tu modelo
    )
}