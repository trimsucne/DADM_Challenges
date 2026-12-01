package com.example.reto10.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface DatosGovApi {
    @GET("resource/2pnw-mmge.json")
    suspend fun getEvaluacionesAgropecuarias(
        @Query("\$limit") limit: Int = 100,
        @Query("\$offset") offset: Int = 0,
        @Query("departamento") departamento: String? = null,
        @Query("grupo_de_cultivo") grupoCultivo: String? = null,
        @Query("\$q") searchQuery: String? = null,
        @Header("User-Agent") userAgent: String = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/128.0.0.0 Safari/537.36"
    ): List<PosconsumoPoint>
}

class DatosGovService {

    private val api: DatosGovApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://www.datos.gov.co/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(DatosGovApi::class.java)
    }

    private val municipioCoordinatesMap = mapOf(
        "UBATÉ" to Pair(5.3081, -73.8144),
        "GRANADA" to Pair(4.5167, -74.3500),
        "ZIPAQUIRÁ" to Pair(5.0225, -74.0042),
        "SOACHA" to Pair(4.5794, -74.2169),
        "CHÍA" to Pair(4.8631, -74.0531),
        "BOGOTÁ" to Pair(4.6097, -74.0817),
        "MEDELLÍN" to Pair(6.2442, -75.5812),
        "CALI" to Pair(3.4516, -76.5320),
        "BUCARAMANGA" to Pair(7.1254, -73.1198),
        "BARRANQUILLA" to Pair(10.9685, -74.7813),
        "TUNJA" to Pair(5.5353, -73.3678)
    )

    private val departmentCoordinatesMap = mapOf(
        "AMAZONAS" to Pair(-4.2078, -69.9406),
        "ANTIOQUIA" to Pair(6.2442, -75.5812),
        "ARAUCA" to Pair(7.0847, -70.7592),
        "ATLANTICO" to Pair(10.9685, -74.7813),
        "BOLIVAR" to Pair(10.3997, -75.5144),
        "BOYACA" to Pair(5.5353, -73.3678),
        "CALDAS" to Pair(5.0689, -75.5173),
        "CASANARE" to Pair(5.3378, -72.3958),
        "CAUCA" to Pair(2.4448, -76.6147),
        "CORDOBA" to Pair(8.7511, -75.8822),
        "CUNDINAMARCA" to Pair(5.0000, -74.1000),
        "HUILA" to Pair(2.9273, -75.2819),
        "META" to Pair(4.1420, -73.6266),
        "NARIÑO" to Pair(1.2136, -77.2811),
        "SANTANDER" to Pair(7.1254, -73.1198),
        "TOLIMA" to Pair(4.4389, -75.2322),
        "VALLE" to Pair(3.4516, -76.5320)
    )

    suspend fun fetchPuntos(
        departamento: String = "Todos",
        tipoResiduo: String = "Todos",
        query: String = "",
        page: Int = 1,
        pageSize: Int = 100
    ): Result<List<PosconsumoPoint>> {
        return try {
            val depParam = if (departamento != "Todos") departamento.uppercase() else null
            val catParam = if (tipoResiduo != "Todos") tipoResiduo.uppercase() else null
            val qParam = if (query.isNotBlank()) query else null
            val offset = (page - 1) * pageSize

            val remoteResults = api.getEvaluacionesAgropecuarias(
                limit = pageSize,
                offset = offset,
                departamento = depParam,
                grupoCultivo = catParam,
                searchQuery = qParam
            )

            val pointsWithGps = remoteResults.mapIndexed { idx, pt ->
                val (lat, lon) = getMunicipioCoordinates(pt.municipio, pt.departamento, idx)
                pt.copy(
                    id = if (pt.id.isNotBlank()) pt.id + "_p${page}_$idx" else "id_p${page}_$idx",
                    latitud = lat,
                    longitud = lon
                )
            }

            Result.success(pointsWithGps)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    private fun getMunicipioCoordinates(muni: String, dep: String, index: Int): Pair<Double, Double> {
        val muniClean = muni.trim().uppercase()
        val exactMatch = municipioCoordinatesMap[muniClean]
        if (exactMatch != null) {
            val scatterLat = (index % 5 - 2) * 0.005
            val scatterLon = (index % 7 - 3) * 0.005
            return Pair(exactMatch.first + scatterLat, exactMatch.second + scatterLon)
        }

        val depClean = dep.trim().uppercase()
        val depMatch = departmentCoordinatesMap[depClean]
        if (depMatch != null) {
            val scatterLat = (index % 5 - 2) * 0.012
            val scatterLon = (index % 7 - 3) * 0.012
            return Pair(depMatch.first + scatterLat, depMatch.second + scatterLon)
        }

        val scatterLat = (index % 5 - 2) * 0.02
        val scatterLon = (index % 7 - 3) * 0.02
        return Pair(4.5709 + scatterLat, -74.2973 + scatterLon)
    }
}
