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

        etNombre = findViewById(R.id.etNombre)
        etNota1 = findViewById(R.id.etNota1)

        findViewById<MaterialButton>(R.id.btnCalcular).setOnClickListener {
            calcularPromedio()
        }

        findViewById<MaterialButton>(R.id.btnVolver).setOnClickListener {
            finish()
        }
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

        Toast.makeText(this, getString(R.string.error_validacion_exitosa), Toast.LENGTH_SHORT).show()
    }
}