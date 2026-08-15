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

        // Calcular descuentos
        val afp = salarioBase * 0.0725  // 7.25%
        val isss = salarioBase * 0.03   // 3%
        val renta = calcularRenta(salarioBase)

        val totalDescuentos = afp + isss + renta
        val salarioNeto = salarioBase - totalDescuentos

        // Mostrar resultados
        val mensaje = """
            Nombre: $nombre
            Salario Base: $${"%.2f".format(salarioBase)}
            
            DESCUENTOS:
            AFP (7.25%): $${"%.2f".format(afp)}
            ISSS (3%): $${"%.2f".format(isss)}
            Renta: $${"%.2f".format(renta)}
            
            Total Descuentos: $${"%.2f".format(totalDescuentos)}
            Salario Neto: $${"%.2f".format(salarioNeto)}
        """.trimIndent()

        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

    private fun calcularRenta(salario: Double): Double {
        // Función temporal - se mejorará en el Commit 3
        return when {
            salario <= 472.00 -> 0.0
            salario <= 895.24 -> (salario - 472.00) * 0.10 + 17.67
            salario <= 2038.10 -> (salario - 895.24) * 0.20 + 60.00
            else -> (salario - 2038.10) * 0.30 + 288.57
        }
    }
}