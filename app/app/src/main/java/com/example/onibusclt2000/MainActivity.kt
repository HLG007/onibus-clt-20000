package com.example.onibusclt2000

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.json.JSONArray
import org.json.JSONObject
import com.example.onibusclt2000.apiolhovivo
import kotlin.math.min
import android.util.Log
import java.util.Objects

class MainActivity : AppCompatActivity() {


    lateinit var listas_view : Spinner
    lateinit var resultado_text : TextView


    override fun onCreate(savedInstanceState: Bundle?) {


        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        listas_view = findViewById<Spinner>(R.id.listas_listas)
        resultado_text = findViewById<TextView>(R.id.resultado)

        val arquivo = "listas.json"

        var jsonArray: JSONArray

        try {

            val texto = openFileInput(arquivo)
                .bufferedReader()
                .readText()

            jsonArray = JSONArray(texto)
        } catch (e: Exception) {
            jsonArray = JSONArray()
        }
        val lista_nomes = mutableListOf<String>()
        for (i in 0 until jsonArray.length()){
            val objeto = jsonArray.getJSONObject(i)

            lista_nomes.add(objeto.getString("nome"))
        }

        update_list(lista_nomes)

    }

    fun update_list(lista : MutableList<String>) {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, lista)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        listas_view.adapter = adapter
    }


    fun pegar_resultado(view: View){
        val api = apiolhovivo()
        val lista_index = listas_view.selectedItemPosition
        val arquivo = "listas.json"

        var jsonArray: JSONArray

        try {

            val texto = openFileInput(arquivo)
                .bufferedReader()
                .readText()

            jsonArray = JSONArray(texto)

        } catch (e: Exception) {

            jsonArray = JSONArray()
        }

        Log.d("resultado123", "leu o json")

        val lista = jsonArray.getJSONObject(lista_index)
        Log.d("resultado123", "1")
        val onibus_listas = lista.getJSONArray("onibus")
        Log.d("resultado123", "2")
        Thread {

            val lista_distancia = mutableListOf<Double>()
            val lista_codigo = mutableListOf<String>()

            for (i in 0 until onibus_listas.length()){
                val onibus = onibus_listas.getJSONObject(i)

                val distance = api.getDis(
                    onibus.getString("codigo"),
                    onibus.getInt("sentido")
                )

                if (distance != null){
                    lista_codigo.add(onibus.getString("codigo"))
                    lista_distancia.add(distance)
                }
            }

            runOnUiThread {

                if (lista_distancia.isEmpty()){
                    resultado_text.text = "Nenhum ônibus encontrado"
                } else {
                    val min = lista_distancia.minOrNull()
                    val indexMin = lista_distancia.indexOf(min)
                    resultado_text.text = lista_codigo[indexMin]
                }

            }

        }.start()




    }

    fun editar(view: View){

    }

    fun excluir_linha(view: View){

        val lista_pos = listas_view.selectedItemPosition

        val arquivo = "listas.json"

        var jsonArray: JSONArray

        try {

            val texto = openFileInput(arquivo)
                .bufferedReader()
                .readText()

            jsonArray = JSONArray(texto)

        } catch (e: Exception) {

            jsonArray = JSONArray()
        }

        jsonArray.remove(lista_pos)

        val tamanho = jsonArray.length()

        val lista_nomes = mutableListOf<String>()

        for (i in 0 until tamanho){
            val objeto = jsonArray.getJSONObject(i)

            lista_nomes.add(objeto.getString("nome"))
        }

        update_list(lista_nomes)


        openFileOutput(arquivo, MODE_PRIVATE).use {
            it.write(jsonArray.toString().toByteArray())
        }
    }



    fun criar_lista(view: View){
        val intent = Intent(this, adicionar_lista::class.java)
        startActivity(intent)
    }


}