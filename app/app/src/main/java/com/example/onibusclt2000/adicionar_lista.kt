package com.example.onibusclt2000

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Spinner
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONArray
import org.json.JSONObject
import org.w3c.dom.Text

class adicionar_lista : AppCompatActivity() {

    lateinit var nome_da_lista : EditText
    lateinit var codigo_view : EditText
    lateinit var sentido_view : Spinner
    lateinit var lista_view : ListView
    val dadosdalistview = mutableListOf<String>()
    val onibuslista = mutableListOf<Map<String, Any>>()
    val sentidos = listOf<String>("p --> s", "s --> s")


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_adicionar_lista)



        nome_da_lista = findViewById<EditText>(R.id.add_nomelista)
        codigo_view = findViewById<EditText>(R.id.codigo_linha)
        sentido_view = findViewById<Spinner>(R.id.sentido)
        lista_view = findViewById<ListView>(R.id.lista_onibus)


        //region adapter spinner
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            sentidos
        )

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        sentido_view.adapter = adapter

        //endregion




        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    fun adicionar(view: View) : Int {
        val codigo = codigo_view.text.toString()
        val sentido = sentido_view.selectedItemPosition
        val sentido_text = sentido_view.selectedItem.toString()

        if (codigo.length <= 4) {
            return 404
        }

        val map = mapOf<String, Any>("codigo" to codigo, "sentido" to sentido)
        onibuslista.add(map)
        add_listview(codigo, sentido_text)
        return 200
    }

    fun remover(view: View){
        val tamanho = onibuslista.size
        if (tamanho <= 0){
            return
        }
        onibuslista.removeLastOrNull()
        dadosdalistview.removeLastOrNull()
        adapter_list()
    }


    fun add_listview(onibus : String, sentido : String){
        dadosdalistview.add(onibus + "  " + sentido)
        adapter_list()
    }

    fun adapter_list(){
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            dadosdalistview
        )


        lista_view.adapter = adapter
    }


    fun add_lista(view: View){

        val nome = nome_da_lista.text.toString()

        val jsonOnibus = JSONArray()

        for (onibus in onibuslista){

            val obj = JSONObject()

            obj.put("codigo", onibus["codigo"])
            obj.put("sentido", onibus["sentido"])

            jsonOnibus.put(obj)
        }

        val listaObj = JSONObject()

        listaObj.put("nome", nome)
        listaObj.put("onibus", jsonOnibus)

        salvarLista(listaObj)
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
    }

    fun salvarLista(novaLista: JSONObject){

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

        jsonArray.put(novaLista)

        openFileOutput(arquivo, MODE_PRIVATE).use {
            it.write(jsonArray.toString().toByteArray())
        }
    }


}