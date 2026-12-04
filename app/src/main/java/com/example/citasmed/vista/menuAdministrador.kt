package com.example.citasmed.vista

import android.content.res.ColorStateList
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import com.example.citasmed.Red.Retrofit as RedRetrofit
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.citasmed.Modelo.dataDoctor
import com.example.citasmed.Modelo.dataEspecialidad
import com.example.citasmed.Modelo.dataEspecialidadHorariosAdmin
import com.example.citasmed.Modelo.dataUsuariosAdmin
import com.example.citasmed.Presentador.clsPresentadorAdmin
import com.example.citasmed.Presentador.clsPresentadorAgendaAdm
import com.example.citasmed.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class menuAdministrador : AppCompatActivity() {

    private val presentadorAdmin = clsPresentadorAdmin()
    private val agendaAdm = clsPresentadorAgendaAdm()
    private var listagestion_medicos_admin: List<dataDoctor> = emptyList()
    private var solicitudCitas: Job?= null
    private var solicitudMedicos: Job? = null
    private var solicitudEspecialidades: Job?=null
    private var listaEspecHorariosAdmin: List<dataEspecialidadHorariosAdmin> = emptyList()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var pantalla = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mostrarInicio()
    }
    private fun abrir(layout: Int, seccion: Int) {
        if(seccion!= 0) solicitudCitas?.cancel()
        if(seccion!=2) solicitudMedicos?.cancel()
        if(seccion!=3) solicitudEspecialidades?.cancel()
        pantalla = seccion
        setContentView(layout)
        findViewById<TextView>(R.id.txtCerrarSesionEmpleado).setOnClickListener {
            finish()
        }
        findViewById<LinearLayout>(R.id.navInicioAdmin).setOnClickListener { mostrarInicio() }
        findViewById<LinearLayout>(R.id.navMedicosAdmin).setOnClickListener { mostrarMedicos() }
        findViewById<LinearLayout>(R.id.navEspecialidadesAdmin).setOnClickListener { mostrarEspecHorarios() }
        findViewById<LinearLayout>(R.id.navUsuariosAdmin).setOnClickListener { mostrarUsuarios() }

        val nombres = intArrayOf(R.id.labelNavInicioAdmin, R.id.labelNavMedicosAdmin,
            R.id.labelNavEspecialidadesAdmin, R.id.labelNavUsuariosAdmin)
        val iconos = intArrayOf(R.id.iconNavInicioAdmin, R.id.iconNavMedicosAdmin,
            R.id.iconNavEspecialidadesAdmin, R.id.iconNavUsuarioAdmin)
        for (i in 0..3) {
            val color =
                if (i == seccion) Color.parseColor("#2F80B7") else Color.parseColor("#8796A4")
            findViewById<TextView>(nombres[i]).setTextColor(color)
            findViewById<TextView>(iconos[i]).setTextColor(color)
        }
        // val nombre = clsModeloAdmin.seccion?.nombre.orEmpty().trim()
    }
    private fun mostrarInicio(){
        abrir(R.layout.activity_menu_administrador,  0)
        findViewById<LinearLayout>(R.id.btnMedicosAdmin).setOnClickListener { mostrarMedicos() }
        findViewById<LinearLayout>(R.id.btnEspecialidaades_horarios).setOnClickListener { mostrarEspecHorarios() }
        findViewById<LinearLayout>(R.id.btnUsuarios_permisos).setOnClickListener { (mostrarUsuarios()) }
        mostrarResumenAdmin()
    }
    private fun regresar() = findViewById<TextView>(R.id.btnRegresarAdmin).setOnClickListener { mostrarInicio() }

    private fun mostrarResumenAdmin() {
        scope.launch {
            if (pantalla != 0) return@launch

            try {
                val citas = agendaAdm.citas()
                val citasActivas = citas.count {
                    val estado = it.estado.trim().lowercase()
                    estado == "pendiente" || estado == "confirmada"
                }
                if (pantalla == 0) {
                    findViewById<TextView>(R.id.txtResumenCitasAdmin).text = citasActivas.toString()
                }
            } catch (_: Exception) {
                /* Se mantiene el valor anterior */
            }

            try {
                val medicos = agendaAdm.medicos()
                if (pantalla == 0) {
                    findViewById<TextView>(R.id.txtResumenMedicosAdmin).text =
                        medicos.size.toString()
                }
            } catch (e: Exception) {
                if (pantalla == 0) aviso(e)
            }

            try {
                val especialidades = RedRetrofit.apiService.obtenerEspecialidades()
                if (pantalla == 0) {
                    findViewById<TextView>(R.id.txtResumenEspecialidadesAdmin).text =
                        especialidades.size.toString()
                }
            } catch (_: Exception) {
                /* Se mantiene el valor anterior */
            }
        }
    }
    private fun mostrarMedicos(medicos: List<dataDoctor> = emptyList()) {
        abrir(layout = R.layout.activity_gestion_medicos_admin, seccion = 1)
        regresar()
        findViewById<Button>(R.id.btnRegistrarMedicoAdmin).setOnClickListener { formularioMedico(null) }

        val buscar = findViewById<EditText>(R.id.txtBuscarMedicoEspec)
        val tarjetas = intArrayOf(
            R.id.tarjetaMedicoAdmin1,
            R.id.tarjetaMedicoAdmin2,
            R.id.tarjetaMedicoAdmin3
        )

        for (i in tarjetas.indices) {
            val tarjeta = findViewById<View>(tarjetas[i])
            if (i < medicos.size) {
                val doc = medicos[i]
                tarjeta.visibility = View.VISIBLE
                // Aquí rellenas los TextView de cada tarjeta con doc.nombre, doc.apellidos, doc.especialidad, etc.
            } else {
                tarjeta.visibility = View.GONE
            }
        }

        buscar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val busqueda = s?.toString()?.trim().orEmpty()
                cargarMedicos(busqueda)
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }
    private fun pintarMedicos(filtro: String) {
        val consulta = filtro.trim()
        val filtrados = if (consulta.isEmpty()) {
            listagestion_medicos_admin
        } else {
            listagestion_medicos_admin.filter { medico ->
                medico.nombre.contains(consulta, ignoreCase = true) ||
                        medico.especialidad.contains(consulta, ignoreCase = true) ||
                        medico.consultorio.contains(consulta, ignoreCase = true)
            }
        }

        val tarjetas = intArrayOf(
            R.id.tarjetaMedicoAdmin1,
            R.id.tarjetaMedicoAdmin2,
            R.id.tarjetaMedicoAdmin3
        )
        val nombresId = intArrayOf(
            R.id.txtNombreMedicoAdmin1,
            R.id.txtNombreMedicoAdmin2,
            R.id.txtNombreMedicoAdmin3
        )
        val especialidadesId = intArrayOf(
            R.id.txtEspecialidadMedicoAdmin1,
            R.id.txtEspecialidadMedicoAdmin2,
            R.id.txtEspecialidadMedicoAdmin3
        )
        val horariosId = intArrayOf(
            R.id.txtHorarioMedicoAdmin1,
            R.id.txtHorarioMedicoAdmin2,
            R.id.txtHorarioMedicoAdmin3
        )

        for (i in tarjetas.indices) {
            val tarjeta = findViewById<View>(tarjetas[i])
            val medico = filtrados.getOrNull(i)
            if (medico == null) {
                tarjeta.visibility = View.GONE
            } else {
                tarjeta.visibility = View.VISIBLE
                findViewById<TextView>(nombresId[i]).text = medico.nombre
                findViewById<TextView>(especialidadesId[i]).text = medico.especialidad
                findViewById<TextView>(horariosId[i]).text = medico.consultorio
                tarjeta.setOnClickListener { formularioMedico(medico) }
            }
        }
    }
    private fun cargarMedicos(texto: String = "") {
        solicitudMedicos?.cancel()
        solicitudMedicos = scope.launch {
            try {
                delay(220)
                val medicos = presentadorAdmin.buscarMedicos(texto)
                if (pantalla == 1) mostrarMedicos(medicos)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (pantalla == 1) {
                    Toast.makeText(
                        this@menuAdministrador,
                        e.message ?: "Error de conexión",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
    private fun mostrarListaEspecHorarios() {
        val lista = findViewById<LinearLayout>(R.id.contenedorEspecialidadesHorarios)
        lista.removeAllViews()

        val registros = presentadorAdmin.obtenerEspecialidades()

        if (registros.isEmpty()) {
            lista.addView(TextView(this).apply {
                text = "No se encontraron especialidades o horarios"
                textSize = 14f
                setTextColor(Color.parseColor("#7A8F9E"))
            })
            return
        }

        for (item in registros) {
            val fila = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
                setPadding(12, 12, 12, 12)
                background = GradientDrawable().apply {
                    setColor(Color.WHITE)
                    cornerRadius = 15f
                    setStroke(1, Color.parseColor("#DFEAF1"))
                }
            }

            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 10
            }

            val datos = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            val p = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)

            datos.addView(TextView(this).apply {
                text = "◉  ${item.nombre}"
                textSize = 15f
                setTextColor(Color.parseColor("#273F50"))
                setTypeface(null, Typeface.BOLD)
            })

            datos.addView(TextView(this).apply {
                text = "     ${item.descripcion}"
                textSize = 12f
                setTextColor(Color.parseColor("#80919F"))
            })

            fila.addView(datos, p)

            val boton = Button(this).apply {
                text = "Actualizar"
                isAllCaps = false
                textSize = 11f
                minHeight = 40
                setTextColor(Color.parseColor("#2F80B7"))
                backgroundTintList = ColorStateList.valueOf(Color.parseColor("#E7F3FB"))
                setOnClickListener { formularioEspecHorario(item) }
            }

            fila.addView(boton)
            lista.addView(fila, params)
        }
    }

    private fun mostrarEspecHorarios(){
        abrir(layout = R.layout.activity_menu_especialidades_horarios_admin, seccion = 2)
        regresar()
        findViewById<Button>(R.id.btnAgregarInfo).setOnClickListener {
            formularioEspecHorario(null)
        }

        solicitudEspecialidades?.cancel()
        solicitudEspecialidades = scope.launch {
            try {
                listaEspecHorariosAdmin = agendaAdm.especialidadesHorarios()
                if (pantalla == 2) pintarEspecHorarios()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (pantalla == 2) {
                    aviso(e)
                }
            }
        }
    }
    private fun pintarEspecHorarios() {
        val contenedor = findViewById<LinearLayout>(R.id.contenedorEspecialidadesHorarios)
        contenedor.removeAllViews()

        val inflater = LayoutInflater.from(this)
        presentadorAdmin.obtenerEspecialidades().forEach { item ->
            val vista = inflater.inflate(R.layout.item_especialidad_horario, contenedor, false)
            vista.findViewById<TextView>(R.id.txtNombreEspec).text = item.nombre
            vista.findViewById<TextView>(R.id.txtDescripcionEspec).text = item.descripcion
            vista.setOnClickListener {
                formularioEspecHorario(item)
            }
            contenedor.addView(vista)
        }
    }
    private fun formularioEspecHorario(especHorario: dataEspecialidadHorariosAdmin?) {
        val contenedor = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding((20), (5), (20), 0)
        }
        val nombre = EditText(this).apply {
            hint= "nombre de la espcecialidad"
            setSingleLine(true)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            setText(especHorario?.nombre.orEmpty())
        }
        val descripcion = EditText(this). apply {
            hint = "Descripcion de la especialidad"
            setSingleLine(true)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            setText(especHorario?.descripcion.orEmpty())
        }
        contenedor.addView(nombre)
        contenedor.addView(descripcion)
        val dialogo = AlertDialog.Builder(this)
            .setTitle(if (especHorario == null) "Registrar la especilidad" else "Actualizar especialidad")
            .setView(contenedor)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Guardar", null)
            .create()
        dialogo.setOnShowListener {
            dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val error = presentadorAdmin.guardarEspecHorarios(especHorario?.id, nombre.text.toString(), descripcion.text.toString())
                if (error != null) Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
                else {
                    dialogo.dismiss()
                    Toast.makeText(this, "Guardado en demostración (no MySQL)", Toast.LENGTH_SHORT).show()
                }
            }
        }
        dialogo.show()
    }
    private fun formularioMedico(medico: dataDoctor?) {
        val contenedor = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding((20), (5), (20), 0)
        }

        val nombre = EditText(this).apply {
            hint = "Nombre del médico"
            setSingleLine(true)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            setText(medico?.nombre.orEmpty())
        }

        val spinnerEspecialidad = Spinner(this)
        var especialidades = emptyList<dataEspecialidad>()

        val consultorio = EditText(this).apply {
            hint = "Consultorio"
            setSingleLine(true)
            inputType = InputType.TYPE_CLASS_TEXT
            setText(medico?.consultorio.orEmpty())
        }

        contenedor.addView(nombre)
        contenedor.addView(spinnerEspecialidad)
        contenedor.addView(consultorio)

        val dialogo = AlertDialog.Builder(this)
            .setTitle(if (medico == null) "Registrar médico" else "Actualizar médico")
            .setView(contenedor)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Guardar", null)
            .create()

        dialogo.setOnShowListener {
            scope.launch {
                try {
                    especialidades = RedRetrofit.apiService.obtenerEspecialidades()
                    val nombresEspecialidades = especialidades.map { it.nombre }
                    spinnerEspecialidad.adapter = ArrayAdapter(
                        this@menuAdministrador,
                        android.R.layout.simple_spinner_dropdown_item,
                        nombresEspecialidades
                    )
                    if (medico != null) {
                        val idx = especialidades.indexOfFirst {
                            it.nombre.equals(medico.especialidad, ignoreCase = true)
                        }
                        if (idx >= 0) spinnerEspecialidad.setSelection(idx)
                    }
                } catch (_: Exception) {
                    Toast.makeText(
                        this@menuAdministrador,
                        "No se pudieron cargar las especialidades",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val especialidadElegida = especialidades.getOrNull(spinnerEspecialidad.selectedItemPosition)
                if (especialidadElegida == null) {
                    Toast.makeText(
                        this@menuAdministrador,
                        "Selecciona una especialidad",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }

                scope.launch {
                    val error = presentadorAdmin.guardarMedico(
                        medico = medico,
                        nombre = nombre.text.toString().trim(),
                        especialidad = especialidadElegida.nombre,
                        consultorio = consultorio.text.toString().trim()
                    )
                    if (error != null) {
                        Toast.makeText(this@menuAdministrador, error, Toast.LENGTH_SHORT).show()
                    } else {
                        dialogo.dismiss()
                        val filtroActual = findViewById<EditText>(R.id.txtBuscarMedicoEspec)
                            .text.toString().trim()
                        cargarMedicos(filtroActual)
                    }
                }
            }
        }
        dialogo.show()
    }
    private fun mostrarUsuarios(){
        abrir(layout = R.layout.activity_usuarios_permisos_admin, 3)
        regresar()

        val tarjetas = intArrayOf(R.id.tarjetaPaciente, R.id.tarjetaEmpleado, R.id.tarjetaMedico, R.id.tarjetaAdmin)
        tarjetas.forEach { idTarjeta ->
            findViewById<View>(idTarjeta).setOnClickListener {
                when (idTarjeta) {
                    R.id.tarjetaPaciente -> abrirPermisosRol("Paciente")
                    R.id.tarjetaEmpleado -> abrirPermisosRol("Empleado")
                    R.id.tarjetaMedicoAdmin1 -> abrirPermisosRol("Medico")
                    R.id.tarjetaAdmin -> abrirPermisosRol("Administrador")
                }
            }
        }
        pintarUsuarios()
    }
    private fun pintarUsuarios(filtro: String = "") {
        val consulta = filtro.trim()
        val roles = listOf(
            R.id.tarjetaPaciente to "Paciente",
            R.id.tarjetaEmpleado to "Empleado",
            R.id.tarjetaMedico to "Medico",
            R.id.tarjetaAdmin to "Administrador"
        )

        roles.forEach { (idTarjeta, nombreRol) ->
            val tarjeta = findViewById<View>(idTarjeta)
            val coincide = consulta.isEmpty() || nombreRol.contains(consulta, ignoreCase = true)
            tarjeta.visibility = if (coincide) View.VISIBLE else View.GONE
            tarjeta.setOnClickListener {
                abrirPermisosRol(nombreRol)
            }
        }
    }
    private fun aviso(error: Throwable) {
        Toast.makeText(this, error.message ?: "No se pudo consultar el servidor", Toast.LENGTH_LONG).show()
    }
    private fun abrirPermisosRol(rol: String) {
        AlertDialog.Builder(this)
            .setTitle("Permisos: $rol")
            .setMessage("Configurar permisos para el perfil $rol")
            .setPositiveButton("Aceptar", null)
            .show()
    }
    private fun tarjeta() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(14), dp(12), dp(14), dp(12))
        background = GradientDrawable().apply {
            setColor(Color.WHITE)
            cornerRadius = dp(12).toFloat()
            setStroke(dp(1), Color.parseColor("#DFEAF1"))
        }
    }
    private fun boton(titulo: String, accion: () -> Unit) = Button(this).apply {
        text = titulo
        isAllCaps = false
        textSize = 12f
        setTextColor(Color.parseColor("#2F80B7"))
        backgroundTintList = ColorStateList.valueOf(Color.parseColor("#E7F3FB"))
        setOnClickListener { accion() }
    }
    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}