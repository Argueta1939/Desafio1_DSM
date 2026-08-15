package promedio.e

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class PromedioActivity : AppCompatActivity() {

    private lateinit var etNombre: TextInputEditText
    private lateinit var etNota1: TextInputEditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_promedio)

        // Inicializar vistas
        etNombre = findViewById(R.id.etNombre)
        etNota1 = findViewById(R.id.etNota1)

        // Configurar botones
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
            etNombre.error = "Ingrese el nombre del estudiante"
            return
        }

        // Validar nota 1
        val nota1Str = etNota1.text.toString().trim()
        if (nota1Str.isEmpty()) {
            etNota1.error = "Ingrese la nota"
            return
        }

        val nota1 = nota1Str.toDoubleOrNull()
        if (nota1 == null || nota1 < 0.0 || nota1 > 10.0) {
            etNota1.error = "La nota debe estar entre 0 y 10"
            return
        }

        // Mostrar mensaje temporal
        Toast.makeText(this, "Validación exitosa", Toast.LENGTH_SHORT).show()
    }
}