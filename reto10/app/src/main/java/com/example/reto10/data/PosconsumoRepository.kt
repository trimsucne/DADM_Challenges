package com.example.reto10.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PosconsumoRepository(context: Context) {
    private val service = DatosGovService()
    private val preferencesManager = PreferencesManager(context)

    val departamentosList = listOf(
        "Todos",
        "BOYACA",
        "CUNDINAMARCA",
        "ANTIOQUIA",
        "VALLE",
        "SANTANDER",
        "ATLANTICO"
    )

    val categoriasList = listOf(
        "Todos",
        "HORTALIZAS",
        "CEREALES",
        "FRUTALES",
        "TUBERCULOS Y PLATANOS",
        "LEGUMINOSAS"
    )

    suspend fun getPuntosPosconsumo(
        departamento: String,
        tipoResiduo: String,
        query: String,
        page: Int = 1,
        pageSize: Int = 100
    ): Result<List<PosconsumoPoint>> = withContext(Dispatchers.IO) {
        val result = service.fetchPuntos(departamento, tipoResiduo, query, page, pageSize)
        val favIds = preferencesManager.getFavoriteIds()
        result.map { list ->
            list.map { pt ->
                pt.copy(isFavorite = favIds.contains(pt.id))
            }
        }
    }

    fun toggleFavorite(pointId: String): Boolean {
        return preferencesManager.toggleFavoriteId(pointId)
    }

    fun getFavoritesList(allPoints: List<PosconsumoPoint>): List<PosconsumoPoint> {
        val favIds = preferencesManager.getFavoriteIds()
        return allPoints.filter { favIds.contains(it.id) || it.isFavorite }
    }
}
