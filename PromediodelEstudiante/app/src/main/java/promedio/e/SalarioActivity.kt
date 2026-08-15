package promedio.e

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class SalarioActivity : AppCompatActivity() {

    private lateinit var etNombreEmpleado: TextInputEditText
    private lateinit var etSalarioBase: TextInputEditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_salario)

        etNombreEmpleado = findViewById(R.id.etNombreEmpleado)
        etSalarioBase = findViewById(R.id.etSalarioBase)

        findViewById<MaterialButton>(R.id.btnCalcularSalario).setOnClickListener {
            calcularSalario()
        }

        findViewById<MaterialButton>(R.id.btnVolverSalario).setOnClickListener {
            finish()
        }
    }

    private fun calcularSalario() {
        val nombre = etNombreEmpleado.text.toString().trim()
        if (nombre.isEmpty()) {
            etNombreEmpleado.error = "Ingrese el nombre del empleado"
            return
        }

        val salarioStr = etSalarioBase.text.toString().trim()
        if (salarioStr.isEmpty()) {
            etSalarioBase.error = "Ingrese el salario base"
            return
        }

        val salarioBase = salarioStr.toDoubleOrNull()
        if (salarioBase == null || salarioBase <= 0) {
            etSalarioBase.error = "El salario debe ser positivo"
            return
        }

        Toast.makeText(this, "Validación exitosa", Toast.LENGTH_SHORT).show()
    }
}