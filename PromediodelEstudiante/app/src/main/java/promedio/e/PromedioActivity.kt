package promedio.e

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.text.DecimalFormat

class PromedioActivity : AppCompatActivity() {

    private lateinit var etNombre: TextInputEditText
    private lateinit var etNota1: TextInputEditText
    private lateinit var etNota2: TextInputEditText
    private lateinit var etNota3: TextInputEditText
    private lateinit var etNota4: TextInputEditText
    private lateinit var etNota5: TextInputEditText
    private lateinit var etPond1: TextInputEditText
    private lateinit var etPond2: TextInputEditText
    private lateinit var etPond3: TextInputEditText
    private lateinit var etPond4: TextInputEditText
    private lateinit var etPond5: TextInputEditText

    private val CHANNEL_ID = "promedio_channel"
    private val NOTIFICATION_ID = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_promedio)

        initViews()
        setupButtons()
        createNotificationChannel()
    }

    private fun initViews() {
        etNombre = findViewById(R.id.etNombre)
        etNota1 = findViewById(R.id.etNota1)
        etNota2 = findViewById(R.id.etNota2)
        etNota3 = findViewById(R.id.etNota3)
        etNota4 = findViewById(R.id.etNota4)
        etNota5 = findViewById(R.id.etNota5)
        etPond1 = findViewById(R.id.etPonderacion1)
        etPond2 = findViewById(R.id.etPonderacion2)
        etPond3 = findViewById(R.id.etPonderacion3)
        etPond4 = findViewById(R.id.etPonderacion4)
        etPond5 = findViewById(R.id.etPonderacion5)
    }

    private fun setupButtons() {
        findViewById<MaterialButton>(R.id.btnCalcular).setOnClickListener {
            calcularPromedio()
        }

        findViewById<MaterialButton>(R.id.btnVolver).setOnClickListener {
            finish()
        }
    }

    private fun calcularPromedio() {
        // Validar nombre
        val nombre = etNombre.text.toString().trim()
        if (nombre.isEmpty()) {
            etNombre.error = getString(R.string.error_nombre_vacio)
            return
        }

        // Validar y obtener notas y ponderaciones
        val notas = listOf(
            etNota1 to etPond1,
            etNota2 to etPond2,
            etNota3 to etPond3,
            etNota4 to etPond4,
            etNota5 to etPond5
        )

        val notasValidas = mutableListOf<Pair<Double, Double>>()

        for ((notaView, pondView) in notas) {
            val notaStr = notaView.text.toString().trim()
            val pondStr = pondView.text.toString().trim()

            // Validar campos vacíos
            if (notaStr.isEmpty()) {
                notaView.error = getString(R.string.error_nota_vacia)
                return
            }
            if (pondStr.isEmpty()) {
                pondView.error = getString(R.string.error_ponderacion_vacia)
                return
            }

            val nota = notaStr.toDoubleOrNull()
            val ponderacion = pondStr.toDoubleOrNull()

            // Validar valores
            if (nota == null || nota < 0.0 || nota > 10.0) {
                notaView.error = getString(R.string.error_nota_invalida)
                return
            }
            if (ponderacion == null || ponderacion <= 0.0) {
                pondView.error = getString(R.string.error_ponderacion_invalida)
                return
            }

            notasValidas.add(nota to ponderacion)
        }

        // Calcular promedio ponderado
        val promedio = calcularPromedioPonderado(notasValidas)
        val estado = if (promedio >= 6.0) "Aprobado" else "Reprobado"

        // Formatear con 2 decimales
        val df = DecimalFormat("#.##")
        val promedioFormateado = df.format(promedio)

        // Mostrar resultado en AlertDialog
        mostrarResultado(nombre, promedio, promedioFormateado, estado)

        // Enviar notificación
        enviarNotificacion(nombre, promedio, estado)
    }

    private fun calcularPromedioPonderado(notas: List<Pair<Double, Double>>): Double {
        var sumaPonderada = 0.0
        var sumaPonderaciones = 0.0

        for ((nota, ponderacion) in notas) {
            sumaPonderada += nota * (ponderacion / 100.0)
            sumaPonderaciones += ponderacion
        }

        // Normalizar si la suma de ponderaciones no es 100%
        return if (sumaPonderaciones != 100.0) {
            (sumaPonderada / sumaPonderaciones) * 100.0
        } else {
            sumaPonderada
        }
    }

    private fun mostrarResultado(nombre: String, promedio: Double, promedioStr: String, estado: String) {
        val mensaje = getString(
            R.string.resultado_detalle,
            nombre,
            promedio,
            if (estado == "Aprobado") getString(R.string.resultado_aprobado)
            else getString(R.string.resultado_reprobado)
        )

        AlertDialog.Builder(this)
            .setTitle(R.string.resultado_titulo)
            .setMessage(mensaje)
            .setPositiveButton("Aceptar", null)
            .show()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Promedio Channel"
            val descriptionText = "Canal para notificaciones de promedio"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun enviarNotificacion(nombre: String, promedio: Double, estado: String) {
        val mensaje = getString(
            R.string.notificacion_mensaje,
            nombre,
            promedio,
            estado
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(getString(R.string.notificacion_titulo))
            .setContentText(mensaje)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notification)
    }
}