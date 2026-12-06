package com.example.citasmed.vista

import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.citasmed.R

class medicosPaciente : AppCompatActivity() {

    private lateinit var txtBuscarMedico: EditText
    private lateinit var txtRegresarMedicos: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_medicos_paciente)

        txtBuscarMedico = findViewById(R.id.txtBuscarMedico)
        txtRegresarMedicos = findViewById(R.id.txtRegresarMedicos)

        txtRegresarMedicos.setOnClickListener {
            finish()
        }
    }
}
