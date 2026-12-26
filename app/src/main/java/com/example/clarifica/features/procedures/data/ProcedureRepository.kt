package com.example.clarifica.features.procedures.data

import com.example.clarifica.core.result.Resource
import com.example.clarifica.features.procedures.data.datasource.ProcedureDataSource
import com.example.clarifica.features.procedures.data.datasource.ProcedureChecklistProgressDataSource
import javax.inject.Inject

interface ProcedureRepository {
    suspend fun getProcedures(category: String? = null, tag: String? = null): Resource<List<Procedure>>
    suspend fun getProcedureBySlug(slug: String): Resource<Procedure?>
    suspend fun getChecklistInstances(userId: String): List<ProcedureChecklistInstance>
    suspend fun saveChecklistInstance(userId: String, instance: ProcedureChecklistInstance)
}

class ProcedureRepositoryImpl @Inject constructor(
    private val dataSource: ProcedureDataSource,
    private val checklistProgressDataSource: ProcedureChecklistProgressDataSource
) : ProcedureRepository {

    override suspend fun getChecklistInstances(userId: String): List<ProcedureChecklistInstance> =
        checklistProgressDataSource.getAll(userId)

    override suspend fun saveChecklistInstance(userId: String, instance: ProcedureChecklistInstance) =
        checklistProgressDataSource.save(userId, instance)
    override suspend fun getProcedures(category: String?, tag: String?): Resource<List<Procedure>> = try {
        val procedures = dataSource.fetchProcedures().filter { procedure ->
            (category.isNullOrBlank() || procedure.category.equals(category, ignoreCase = true)) &&
                (tag.isNullOrBlank() || procedure.tags.contains(tag))
        }
        Resource.Success(procedures)
    } catch (error: Exception) {
        Resource.Error("Erro ao carregar procedimentos do Firestore.", error)
    }

    override suspend fun getProcedureBySlug(slug: String): Resource<Procedure?> = try {
        Resource.Success(dataSource.fetchProcedureBySlug(slug))
    } catch (error: Exception) {
        Resource.Error("Erro ao obter o procedimento do Firestore.", error)
    }
}
