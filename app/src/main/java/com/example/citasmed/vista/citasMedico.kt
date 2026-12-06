
package com.example.citasmed.vista

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.citasmed.Modelo.dataCita
import com.example.citasmed.Presentador.clsPresentadorCitasMedico
import com.example.citasmed.R

class citasMedico : AppCompatActivity() {

    private lateinit var txtDoctor1: TextView
    private lateinit var txtEspecialidad1: TextView
    private lateinit var txtEstado1: TextView
    private lateinit var txtFechaCita1: TextView

    private lateinit var txtDoctor2: TextView
    private lateinit var txtEspecialidad2: TextView
    private lateinit var txtEstado2: TextView
    private lateinit var txtFechaCita2: TextView

    private lateinit var btnRegresar: TextView
    private lateinit var btnSalir: TextView

    private lateinit var presentador: clsPresentadorCitasMedico

    private var idDoctor: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_citas_medico)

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

        txtDoctor1 = findViewById(R.id.txtDoctor1)
        txtEspecialidad1 = findViewById(R.id.txtEspecialidad1)
        txtEstado1 = findViewById(R.id.txtEstado1)
        txtFechaCita1 = findViewById(R.id.txtFechaCita1)

        txtDoctor2 = findViewById(R.id.txtDoctor2)
        txtEspecialidad2 = findViewById(R.id.txtEspecialidad2)
        txtEstado2 = findViewById(R.id.txtEstado2)
        txtFechaCita2 = findViewById(R.id.txtFechaCita2)

        btnRegresar = findViewById(R.id.btnRegresar)
        btnSalir = findViewById(R.id.btnSalir)

        idDoctor = intent.getIntExtra("ID_MEDICO", 0)

        presentador = clsPresentadorCitasMedico(this)

        btnRegresar.setOnClickListener {
            finish()
        }

        btnSalir.setOnClickListener {
            finish()
        }

        if (idDoctor > 0) {
            presentador.cargarCitas(idDoctor)
        } else {
            mostrarError("No se encontró el identificador del médico")
        }
    }

    fun mostrarCitas(listaCitas: List<dataCita>) {
        if (listaCitas.isEmpty()) {
            mostrarError("No hay citas asignadas")
            return
        }

        val cita1 = listaCitas[0]

        txtDoctor1.text = cita1.nombreMedico
        txtEspecialidad1.text =
            "${cita1.especialidad} · ${cita1.nombrePaciente}"
        txtEstado1.text = cita1.estado
        txtFechaCita1.text = "${cita1.fecha} · ${cita1.hora}"

        if (listaCitas.size > 1) {
            val cita2 = listaCitas[1]

            txtDoctor2.text = cita2.nombreMedico
            txtEspecialidad2.text =
                "${cita2.especialidad} · ${cita2.nombrePaciente}"
            txtEstado2.text = cita2.estado
            txtFechaCita2.text = "${cita2.fecha} · ${cita2.hora}"
        } else {
            txtDoctor2.text = ""
            txtEspecialidad2.text = ""
            txtEstado2.text = ""
            txtFechaCita2.text = ""
        }
    }

    fun mostrarError(mensaje: String) {
        Toast.makeText(
            this,
            mensaje,
            Toast.LENGTH_LONG
        ).show()
    }
}
