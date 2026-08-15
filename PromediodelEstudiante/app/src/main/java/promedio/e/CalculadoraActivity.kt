package promedio.e

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class CalculadoraActivity : AppCompatActivity() {

    private lateinit var etNumero1: TextInputEditText
    private lateinit var etNumero2: TextInputEditText
    private lateinit var spinnerOperacion: Spinner
    private lateinit var tvResultado: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calculadora)

        etNumero1 = findViewById(R.id.etNumero1)
        etNumero2 = findViewById(R.id.etNumero2)
        spinnerOperacion = findViewById(R.id.spinnerOperacion)
        tvResultado = findViewById(R.id.tvResultado)

        val operaciones = arrayOf("Seleccione una operación", "Suma", "Resta", "Multiplicación", "División", "Exponente", "Raíz Cuadrada")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, operaciones)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerOperacion.adapter = adapter

        findViewById<MaterialButton>(R.id.btnCalcular).setOnClickListener {
            calcular()
        }

        findViewById<MaterialButton>(R.id.btnVolverCalculadora).setOnClickListener {
            finish()
        }
    }

    private fun calcular() {
        val num1Str = etNumero1.text.toString().trim()
        val num2Str = etNumero2.text.toString().trim()

        if (num1Str.isEmpty()) {
            etNumero1.error = "Ingrese el primer número"
            return
        }

        val num1 = num1Str.toDoubleOrNull()
        if (num1 == null) {
            etNumero1.error = "Número inválido"
            return
        }

        val posicion = spinnerOperacion.selectedItemPosition
        if (posicion == 0) {
            Toast.makeText(this, "Seleccione una operación", Toast.LENGTH_SHORT).show()
            return
        }

        // Raíz cuadrada (posición 6) no necesita segundo número
        if (posicion != 6) {
            if (num2Str.isEmpty()) {
                etNumero2.error = "Ingrese el segundo número"
                return
            }
        }

        val num2 = if (num2Str.isNotEmpty()) num2Str.toDoubleOrNull() else null

        // Validar división entre cero
        if (posicion == 4 && num2 == 0.0) {
            Toast.makeText(this, "Error: División entre cero", Toast.LENGTH_LONG).show()
            return
        }

        val resultado = when (posicion) {
            1 -> sumar(num1, num2 ?: 0.0)
            2 -> restar(num1, num2 ?: 0.0)
            3 -> multiplicar(num1, num2 ?: 0.0)
            4 -> dividir(num1, num2 ?: 0.0)
            5 -> exponente(num1, num2 ?: 0.0)
            6 -> raizCuadrada(num1)
            else -> 0.0
        }

        val nombreOperacion = spinnerOperacion.selectedItem.toString()
        tvResultado.text = "Resultado: $nombreOperacion = ${"%.2f".format(resultado)}"
    }

    // Funciones separadas para cada operación
    private fun sumar(a: Double, b: Double): Double = a + b
    private fun restar(a: Double, b: Double): Double = a - b
    private fun multiplicar(a: Double, b: Double): Double = a * b
    private fun dividir(a: Double, b: Double): Double = a / b
    private fun exponente(a: Double, b: Double): Double = Math.pow(a, b)
    private fun raizCuadrada(a: Double): Double = Math.sqrt(a)
}