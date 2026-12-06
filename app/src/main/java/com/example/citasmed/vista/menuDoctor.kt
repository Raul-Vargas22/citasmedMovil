
package com.example.citasmed.vista

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.citasmed.Modelo.dataCita
import com.example.citasmed.Modelo.dataDoctor
import com.example.citasmed.Modelo.dataHorario
import com.example.citasmed.Presentador.clsPresentadorMedico
import com.example.citasmed.R

class menuDoctor : AppCompatActivity() {

    private lateinit var txtCitasActivas: TextView
    private lateinit var txtMedicosRegistrados: TextView
    private lateinit var txtEspecialidades: TextView
    private lateinit var txtIniciales: TextView
    private lateinit var presentador: clsPresentadorMedico

    private var idDoctor: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_menu_doctor)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        txtCitasActivas = findViewById(R.id.txtCitasActivas)
        txtMedicosRegistrados = findViewById(R.id.txtMedicosRegistrados)
        txtEspecialidades = findViewById(R.id.txtEspecialidades)
        txtIniciales = findViewById(R.id.txtIniciales)

        idDoctor = intent.getIntExtra("ID_MEDICO", 0)

        presentador = clsPresentadorMedico(this)

        if (idDoctor > 0) {
            presentador.cargarDoctor(idDoctor)
            presentador.cargarCitas(idDoctor)
            presentador.cargarHorarios(idDoctor)
        } else {
            mostrarError("No se encontró el identificador del médico")
        }

        findViewById<TextView>(R.id.btnSalir).setOnClickListener {
            finish()
        }

        findViewById<LinearLayout>(R.id.btnCitasAsignadas).setOnClickListener {
            abrirCitas()
        }

        findViewById<LinearLayout>(R.id.btnDatosPaciente).setOnClickListener {
            Toast.makeText(this, "Datos del paciente", Toast.LENGTH_SHORT).show()
        }

        findViewById<LinearLayout>(R.id.btnHorario).setOnClickListener {
            Toast.makeText(this, "Horario", Toast.LENGTH_SHORT).show()
        }

        findViewById<LinearLayout>(R.id.navInicio).setOnClickListener {
            findViewById<ScrollView>(R.id.scrollDoctor).smoothScrollTo(0, 0)
        }

        findViewById<LinearLayout>(R.id.navCitas).setOnClickListener {
            abrirCitas()
        }

        findViewById<LinearLayout>(R.id.navDatos).setOnClickListener {
            Toast.makeText(this, "Datos del paciente", Toast.LENGTH_SHORT).show()
        }

        findViewById<LinearLayout>(R.id.navHorario).setOnClickListener {
            Toast.makeText(this, "Horario", Toast.LENGTH_SHORT).show()
        }
    }

    private fun abrirCitas() {
        if (idDoctor <= 0) {
            mostrarError("No se encontró el médico")
            return
        }

        val intent = Intent(this, citasMedico::class.java)
        intent.putExtra("ID_MEDICO", idDoctor)
        startActivity(intent)
    }

    fun mostrarDoctor(doctor: List<dataDoctor>) {
        if (doctor.isNotEmpty()) {
            val nombreCompleto = "${doctor[0].nombre} ${doctor[0].apellidos}".trim()

            val iniciales = nombreCompleto
                .split(" ")
                .filter { it.isNotBlank() }
                .take(2)
                .joinToString("") {
                    it.first().uppercase()
                }

            txtIniciales.text = iniciales

            Toast.makeText(
                this,
                "Bienvenido $nombreCompleto",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun mostrarCitas(citas: List<dataCita>) {
        val activas = citas.count {
            it.estado.equals("pendiente", true) ||
                    it.estado.equals("confirmada", true)
        }

        txtCitasActivas.text = activas.toString()
    }

    fun mostrarHorarios(horarios: List<dataHorario>) {
        Toast.makeText(
            this,
            "Horarios encontrados: ${horarios.size}",
            Toast.LENGTH_SHORT
        ).show()
    }

    fun mostrarMedicos(cantidad: Int) {
        txtMedicosRegistrados.text = cantidad.toString()
    }

    fun mostrarEspecialidades(cantidad: Int) {
        txtEspecialidades.text = cantidad.toString()
    }

    fun mostrarError(mensaje: String) {
        Toast.makeText(
            this,
            mensaje,
            Toast.LENGTH_LONG
        ).show()
    }
}
