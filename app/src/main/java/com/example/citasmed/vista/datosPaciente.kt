
package com.example.citasmed.vista

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.citasmed.R

class datosPaciente : AppCompatActivity() {

    private var idDoctor: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_datos_paciente)

        idDoctor = intent.getIntExtra("ID_MEDICO", 0)

        val btnSalir = findViewById<TextView>(R.id.btnSalir)
        val btnRegresar = findViewById<TextView>(R.id.btnRegresar)

        val navInicio = findViewById<LinearLayout>(R.id.navInicio)
        val navCitas = findViewById<LinearLayout>(R.id.navCitas)
        val navDatos = findViewById<LinearLayout>(R.id.navDatos)
        val navHorario = findViewById<LinearLayout>(R.id.navHorario)

        btnSalir.setOnClickListener {
            finishAffinity()
        }

        btnRegresar.setOnClickListener {
            finish()
        }

        navInicio.setOnClickListener {
            val intent = Intent(this, menuDoctor::class.java)
            intent.putExtra("ID_MEDICO", idDoctor)
            startActivity(intent)
            finish()
        }

        navCitas.setOnClickListener {
            val intent = Intent(this, citasMedico::class.java)
            intent.putExtra("ID_MEDICO", idDoctor)
            startActivity(intent)
            finish()
        }

        navDatos.setOnClickListener {
            findViewById<ScrollView>(R.id.scrollDatosPaciente)
                .smoothScrollTo(0, 0)
        }

        navHorario.setOnClickListener {
            Toast.makeText(
                this,
                "Horario",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
