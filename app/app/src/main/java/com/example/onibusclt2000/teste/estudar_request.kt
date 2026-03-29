package com.example.onibusclt2000.teste

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.onibusclt2000.R
import android.util.Log
import android.view.View
import com.example.onibusclt2000.adicionar_lista
import okhttp3.OkHttpClient
import okhttp3.Request
import com.example.onibusclt2000.apiolhovivo
import kotlin.math.log

class estudar_request : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_estudar_request)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

    }
    fun trocar_pagina(view: View){
        val intent = Intent(this, adicionar_lista::class.java)
        startActivity(intent)
    }


}