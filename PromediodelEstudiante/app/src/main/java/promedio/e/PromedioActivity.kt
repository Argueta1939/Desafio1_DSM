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

    private val CHANNEL_ID = "promedio_channel"
    private val NOTIFICATION_ID = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_promedio)

        etNombre = findViewById(R.id.etNombre)
        etNota1 = findViewById(R.id.etNota1)

        findViewById<MaterialButton>(R.id.btnCalcular).setOnClickListener {
            calcularPromedio()
        }

        findViewById<MaterialButton>(R.id.btnVolver).setOnClickListener {
            finish()
        }

        createNotificationChannel()
    }

    private fun calcularPromedio() {
        val nombre = etNombre.text.toString().trim()
        if (nombre.isEmpty()) {
            etNombre.error = getString(R.string.error_nombre_vacio)
            return
        }

        val nota1Str = etNota1.text.toString().trim()
        if (nota1Str.isEmpty()) {
            etNota1.error = getString(R.string.error_nota_vacia)
            return
        }

        val nota1 = nota1Str.toDoubleOrNull()
        if (nota1 == null || nota1 < 0.0 || nota1 > 10.0) {
            etNota1.error = getString(R.string.error_nota_invalida)
            return
        }

        val promedio = nota1
        val estado = if (promedio >= 6.0) "Aprobado" else "Reprobado"

        val df = DecimalFormat("#.##")
        val promedioFormateado = df.format(promedio)

        mostrarResultado(nombre, promedio, promedioFormateado, estado)
        enviarNotificacion(nombre, promedio, estado)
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