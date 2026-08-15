package promedio.e

import android.os.Bundle
import android.os.Vibrator
import android.os.VibratorManager
import android.os.Build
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
            etNombreEmpleado.error = getString(R.string.error_nombre_empleado_vacio)
            return
        }

        val salarioStr = etSalarioBase.text.toString().trim()
        if (salarioStr.isEmpty()) {
            etSalarioBase.error = getString(R.string.error_salario_vacio)
            vibrar()
            return
        }

        val salarioBase = salarioStr.toDoubleOrNull()
        if (salarioBase == null || salarioBase <= 0) {
            etSalarioBase.error = getString(R.string.error_salario_invalido)
            vibrar()
            return
        }

        val afp = salarioBase * 0.0725
        val isss = salarioBase * 0.03
        val renta = calcularRenta(salarioBase)

        val totalDescuentos = afp + isss + renta
        val salarioNeto = salarioBase - totalDescuentos

        val mensaje = """
            ${getString(R.string.resultado_nombre, nombre)}
            ${getString(R.string.resultado_salario_base, salarioBase)}
            
            DESCUENTOS:
            ${getString(R.string.resultado_afp, afp)}
            ${getString(R.string.resultado_isss, isss)}
            ${getString(R.string.resultado_renta, renta)}
            
            ${getString(R.string.resultado_total_descuentos, totalDescuentos)}
            ${getString(R.string.resultado_salario_neto, salarioNeto)}
        """.trimIndent()

        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

    private fun calcularRenta(salario: Double): Double {
        return when {
            salario <= 472.00 -> 0.0
            salario <= 895.24 -> (salario - 472.00) * 0.10 + 17.67
            salario <= 2038.10 -> (salario - 895.24) * 0.20 + 60.00
            else -> (salario - 2038.10) * 0.30 + 288.57
        }
    }

    private fun vibrar() {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = getSystemService(VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(VIBRATOR_SERVICE) as Vibrator
        }
        vibrator.vibrate(500)
    }
}