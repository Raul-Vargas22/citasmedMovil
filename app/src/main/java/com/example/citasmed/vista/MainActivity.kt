
package com.example.citasmed.vista

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.citasmed.Presentador.clsPresentadorLogin
import com.example.citasmed.R

class MainActivity : AppCompatActivity() {

    private lateinit var txtUsuario: EditText
    private lateinit var txtContra: EditText
    private lateinit var txtMostrarPerfiles: TextView
    private lateinit var btnInicioSesion: Button
    private lateinit var btnSalir: Button
    private lateinit var presentador: clsPresentadorLogin

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        txtUsuario = findViewById(R.id.txtUsuario)
        txtContra = findViewById(R.id.txtContra)
        txtMostrarPerfiles = findViewById(R.id.txtMostrarPerfiles)
        btnInicioSesion = findViewById(R.id.btnInicioSesion)
        btnSalir = findViewById(R.id.btnSalir)

        presentador = clsPresentadorLogin(this)

        txtMostrarPerfiles.text =
            "Paciente  |  Médico  |  Empleado  |  Administrador"

        btnInicioSesion.setOnClickListener {
            val correo = txtUsuario.text.toString().trim()
            val contrasena = txtContra.text.toString().trim()

            presentador.realizarLogin(
                correo,
                contrasena,
                "automatico"
            )
        }

        btnSalir.setOnClickListener {
            finish()
        }
    }

    fun abrirVentana(perfil: String, idMedico: Int = 0) {

        val destino = when (perfil.lowercase()) {
            "administrador" -> menuAdministrador::class.java
            "medico" -> menuDoctor::class.java
            "personal_asistencia_medica", "empleado" -> menuEmpleado::class.java
            "paciente" -> menuPaciente::class.java
            else -> {
                mostrarMensaje("Perfil no válido")
                return
            }
        }

        val intent = Intent(this, destino)

        if (perfil.lowercase() == "medico") {
            if (idMedico <= 0) {
                mostrarMensaje("ID médico inválido")
                return
            }

            intent.putExtra("ID_MEDICO", idMedico)
        }

        startActivity(intent)
        finish()
    }

    fun mostrarMensaje(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }
}
