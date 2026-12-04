package com.example.citasmed.Interface

import com.example.citasmed.Modelo.dataCita
import com.example.citasmed.Modelo.dataDoctor
import com.example.citasmed.Modelo.dataEspecialidad
import com.example.citasmed.Modelo.dataHorario
import com.example.citasmed.Modelo.dataPaciente
import com.example.citasmed.Modelo.dataRespuesta
import com.example.citasmed.Modelo.dataUsuarios
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.Response
import kotlinx.serialization.json.JsonElement
import retrofit2.http.FieldMap
import retrofit2.http.QueryMap

interface apiService {

    @GET("obtener_citas.php")
    suspend fun obtenerCitas(): List<dataCita>

    @GET("detalle_citas.php")
    suspend fun detalleCita(
        @Query(value = "cita_id") citaId: Int
    ): List<dataCita>

    @GET("obtener_especialidades.php")
    suspend fun obtenerEspecialidades(): List<dataEspecialidad>

    @GET("obtener_horarios.php")
    suspend fun obtenerHorarios(
        @Query("id_medico") idMedico: Int,
        @Query("fecha") fecha: String? = null
    ): List<dataHorario>

    @GET("obtener_medico.php")
    suspend fun obtenerMedico(
        @Query("id_especialidad") idEspecialidad: Int
    ): List<dataDoctor>
    @GET("obtener_medico.php")
    suspend fun obtenerMedicoPorId(
        @Query("id_medico") idMedico: Int
    ): List<dataDoctor>
    @GET("obtener_paciente.php")
    suspend fun obtenerPaciente(
        @Query(value = "paciente_id") pacienteId: Int
    ): List<dataPaciente>

    @GET("obtener_usuarios.php")
    suspend fun obtenerUsuarios(): List<dataUsuarios>

    @FormUrlEncoded
    @POST("login.php")
    suspend fun iniciarSesion(
        @Field("correo") correo: String,
        @Field("contrasena") contrasena: String
    ): Response<JsonElement>

    @FormUrlEncoded
    @POST("registrar_cita.php")
    suspend fun registrarCita(
        @Field("id_medico") idMedico: Int,
        @Field("fecha") fecha: String,
        @Field("hora") hora: String,
        @Field("motivo") motivo: String
    ): Response<dataRespuesta>

    @FormUrlEncoded
    @POST("registrar_especialidad.php")
    suspend fun registrarEspecialidad(
        @Field("nombre") nombre: String,
        @Field("descripcion") descripcion: String
    ): dataRespuesta

    @FormUrlEncoded
    @POST("registrar_horario.php")
    suspend fun registrarHorarioAdministrador(
        @Field("id_medico") idMedico: Int,
        @Field("fecha") fecha: String,
        @Field("hora") hora: String
    ): Response<JsonElement>

    @FormUrlEncoded
    @POST("registrar_horario.php")
    suspend fun registrarHorario(
        @Field("id_medico") idMedico: Int,
        @Field("fecha") fecha: String,
        @Field("hora") hora: String
    ): dataRespuesta

    @FormUrlEncoded
    @POST("registrar_medico.php")
    suspend fun registrarMedico(
        @Field("nombre") nombre: String,
        @Field("apellidos") apellidos: String,
        @Field("correo") correo: String,
        @Field("contrasena") contrasena: String,
        @Field("id_especialidad") idEspecialidad: Int,
        @Field("cedula_profesional") cedulaProfesional: String,
        @Field("telefono") telefono: String,
        @Field("consultorio") consultorio: String
    ): dataRespuesta

    @FormUrlEncoded
    @POST("registrar_paciente.php")
    suspend fun registrarPaciente(
        @Field("nombre") nombre: String,
        @Field("apellidos") apellidos: String,
        @Field("correo") correo: String,
        @Field("contrasena") contrasena: String,
        @Field("curp") curp: String,
        @Field("telefono") telefono: String,
        @Field("fecha_nacimiento") fechaNacimiento: String
    ): dataRespuesta

    @FormUrlEncoded
    @POST("registrar_usuario.php")
    suspend fun registrarUsuario(
        @Field("rol") rol: String,
        @Field("nombre") nombre: String,
        @Field("apellidos") apellidos: String,
        @Field("correo") correo: String,
        @Field("contrasena") contrasena: String,
        @Field("telefono") telefono: String
    ): dataRespuesta
    @FormUrlEncoded
    @POST("cancelar_cita.php")
    suspend fun cancelarCita(
        @Field("id_cita") idCita: Int
    ): Response<JsonElement>

    @FormUrlEncoded
    @POST("modificar_cita.php")
    suspend fun modificarCita(
        @Field("id_cita") idCita: Int,
        @Field("fecha") fecha: String,
        @Field("hora") hora: String
    ): Response<JsonElement>

    @GET("obtener_citas.php")
    suspend fun obtenerCitasDoctor(
        @Query("id_medico") idMedico: Int
    ): List<dataCita>
    @GET("buscar_paciente.php")
    suspend fun buscarPaciente(
        @Query("buscar") texto: String
    ): Response<JsonElement>
    @FormUrlEncoded
    @POST("actualizar_paciente.php")
    suspend fun actualizarPaciente(
        @Field("id_paciente") idPaciente: Int,
        @Field("nombre") nombre: String,
        @Field("apellidos") apellidos: String,
        @Field("correo") correo: String,
        @Field("curp") curp: String,
        @Field("telefono") telefono: String,
        @Field("fecha_nacimiento") fechaNacimiento: String
    ): dataRespuesta

    @GET("buscar_paciente.php")
    suspend fun buscarPaciente(
        @QueryMap parametros: Map<String, String>
    ): Response<JsonElement>

    @FormUrlEncoded
    @POST("registrar_paciente.php")
    suspend fun registrarPaciente(
        @FieldMap datos: Map<String, String>
    ): Response<JsonElement>

    @FormUrlEncoded
    @POST("actualizar_paciente.php")
    suspend fun actualizarPaciente(
        @FieldMap datos: Map<String, String>
    ): Response<JsonElement>
    @GET("obtener_citas.php")
    suspend fun obtenerCitasEmpleadoJson(): Response<JsonElement>

    @GET("obtener_medico.php")
    suspend fun obtenerMedicosEmpleadoJson(): Response<JsonElement>

    @GET("obtener_horarios.php")
    suspend fun obtenerHorariosEmpleadoJson(
        @Query("id_medico") idMedico: Int
    ): Response<JsonElement>

    @GET("obtener_especialidades.php")
    suspend fun obtenerEspecialidadesEmpleadoJson(): Response<JsonElement>


    @FormUrlEncoded
    @POST("registrar_cita.php")
    suspend fun registrarCitaEmpleado(
        @FieldMap datos: Map<String, String>
    ): Response<JsonElement>
}
