package com.example.onibusclt2000

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.sqrt

class apiolhovivo {

    private var sl: Int = 0
    private var linha: String? = null
    private var token = "6748bef31eb4105cee39e1d1a051c3c5e909927986379528b1377d7f9a8b0980"
    private val url = "http://api.olhovivo.sptrans.com.br/v2.1"

    private val client = OkHttpClient()

    private var cookie: String? = null

    // LOGIN
    fun login(): Boolean {
        val request = Request.Builder()
            .url("$url/Login/Autenticar?token=$token")
            .post(RequestBody.Companion.create(null, ByteArray(0)))
            .build()

        val response = client.newCall(request).execute()
        val body = response.body?.string()

        // pega cookie (importante nessa API)
        cookie = response.header("Set-Cookie")

        return body == "true"
    }

    // BUSCAR CL (código da linha)
    fun getCl(): Int {
        val request = Request.Builder()
            .url("$url/Linha/Buscar?termosBusca=$linha")
            .addHeader("Cookie", cookie ?: "")
            .build()

        val response = client.newCall(request).execute()
        val jsonArray = JSONArray(response.body?.string())

        val obj = jsonArray.getJSONObject(sl)
        return obj.getInt("cl")
    }

    // POSIÇÃO DOS ÔNIBUS
    fun getPosition(codigoLinha: Int): Double? {
        val request = Request.Builder()
            .url("$url/Posicao/Linha?codigoLinha=$codigoLinha")
            .addHeader("Cookie", cookie ?: "")
            .build()

        val response = client.newCall(request).execute()
        val json = JSONObject(response.body?.string())

        val onibus = json.getJSONArray("vs")

        val minhaPos = getPositionUsuario()
        val py = minhaPos.first
        val px = minhaPos.second

        val distancias = mutableListOf<Double>()

        for (i in 0 until onibus.length()) {
            val bus = onibus.getJSONObject(i)

            val busPy = bus.getDouble("py")
            val busPx = bus.getDouble("px")

            if (busPy > py) {
                val dx = px - busPx
                val dy = py - busPy
                distancias.add(calcularDistancia(dx, dy))
            }
        }

        return if (distancias.isNotEmpty()) distancias.minOrNull() else null
    }

    fun getDis(linha: String, sl: Int = 0): Double? {
        this.linha = linha
        this.sl = sl

        if (cookie == null) {
            val ok = login()
            if (!ok) return null
        }

        val cl = getCl()
        val distancia = getPosition(cl)

        return distancia
    }

    fun calcularDistancia(x: Double, y: Double): Double {
        return sqrt(x * x + y * y)
    }

    // SIMULA SUA FUNÇÃO getposition.get_position()
    fun getPositionUsuario(): Pair<Double, Double> {
        // coloca aqui GPS depois
        return Pair(-23.663554, -46.708008) // exemplo SP
    }
}