package com.example.reto10.ui

import com.example.reto10.auth.AuthUser
import com.example.reto10.data.PosconsumoPoint

enum class MainTab {
    LISTA,
    MAPA,
    ESTADISTICAS,
    FAVORITOS
}

data class MainState(
    val currentUser: AuthUser = AuthUser(),
    val puntos: List<PosconsumoPoint> = emptyList(),
    val favorites: List<PosconsumoPoint> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val selectedDepartamento: String = "Todos",
    val selectedCategoria: String = "Todos",
    val searchQuery: String = "",
    val currentPage: Int = 1,
    val pageSize: Int = 100,
    val activeTab: MainTab = MainTab.LISTA,
    val selectedPoint: PosconsumoPoint? = null,
    val showAuthProfileDialog: Boolean = false
)
