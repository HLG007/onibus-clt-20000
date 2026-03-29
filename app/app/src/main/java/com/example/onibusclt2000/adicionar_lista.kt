package com.example.onibusclt2000

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.json.JSONArray
import org.json.JSONObject

class adicionar_lista : AppCompatActivity() {

    private val listaBus = mutableListOf<String>()
    private val dicSentidos = mutableMapOf<String, Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_adicionar_lista)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    // ADICIONAR BUS
    fun addBus(codigo: String, sentido: String) {
        if (codigo.isNotBlank() && codigo.length >= 3) {
            val cod = codigo.trim()
            listaBus.add(cod)

            val valor = if (sentido == "p -> s") 1 else 2
            dicSentidos[cod] = valor
        }
    }

    // REMOVER ÚLTIMO
    fun removeBus() {
        if (listaBus.isNotEmpty()) {
            val ultimo = listaBus.removeLast()
            dicSentidos.remove(ultimo)
        }
    }

    // CRIAR LISTA
    fun addLista(nome: String) {
        if (nome.isNotBlank() && listaBus.size > 1) {

            val json = JSONObject()
            json.put("nome", nome)
            json.put("onibus", JSONArray(listaBus))

            val sentidosJson = JSONObject()
            for ((k, v) in dicSentidos) {
                sentidosJson.put(k, v)
            }

            json.put("sentidos", sentidosJson)

            salvar(json)
        }
    }

    // SALVAR JSON
    private fun salvar(novoItem: JSONObject) {
        val fileName = "dados.json"

        val jsonArray: JSONArray = try {
            val file = openFileInput(fileName)
            val texto = file.bufferedReader().readText()
            JSONArray(texto)
        } catch (e: Exception) {
            JSONArray()
        }

        jsonArray.put(novoItem)

        openFileOutput(fileName, MODE_PRIVATE).use {
            it.write(jsonArray.toString().toByteArray())
        }

        listaBus.clear()
        dicSentidos.clear()
    }
}