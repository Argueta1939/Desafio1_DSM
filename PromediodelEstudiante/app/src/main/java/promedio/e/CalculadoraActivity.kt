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

        // Usar string-array desde arrays.xml
        val operaciones = resources.getStringArray(R.array.operaciones)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, operaciones)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerOperacion.adapter = adapter

        findViewById<MaterialButton>(R.id.btnCalcular).setOnClickListener {
            realizarCalculo()
        }

        findViewById<MaterialButton>(R.id.btnVolverCalculadora).setOnClickListener {
            finish()
        }
    }

    private fun realizarCalculo() {
        val num1Str = etNumero1.text.toString().trim()
        val num2Str = etNumero2.text.toString().trim()

        if (num1Str.isEmpty()) {
            etNumero1.error = getString(R.string.error_numero1_vacio)
            return
        }

        val num1 = num1Str.toDoubleOrNull()
        if (num1 == null) {
            etNumero1.error = getString(R.string.error_numero1_invalido)
            return
        }

        val posicion = spinnerOperacion.selectedItemPosition
        if (posicion == 0) {
            Toast.makeText(this, getString(R.string.error_seleccion_operacion), Toast.LENGTH_SHORT).show()
            return
        }

        // Raíz cuadrada (posición 6) no necesita segundo número
        if (posicion != 6) {
            if (num2Str.isEmpty()) {
                etNumero2.error = getString(R.string.error_numero2_vacio)
                return
            }
        }

        val num2 = if (num2Str.isNotEmpty()) num2Str.toDoubleOrNull() else null

        // Validar división entre cero
        if (posicion == 4 && num2 == 0.0) {
            Toast.makeText(this, getString(R.string.error_division_cero), Toast.LENGTH_LONG).show()
            return
        }

        val nombreOperacion = spinnerOperacion.selectedItem.toString()
        var resultado = 0.0

        when (posicion) {
            1 -> resultado = sumar(num1, num2 ?: 0.0)
            2 -> resultado = restar(num1, num2 ?: 0.0)
            3 -> resultado = multiplicar(num1, num2 ?: 0.0)
            4 -> resultado = dividir(num1, num2 ?: 0.0)
            5 -> resultado = exponente(num1, num2 ?: 0.0)
            6 -> resultado = raizCuadrada(num1)
        }

        tvResultado.text = getString(R.string.resultado_calculadora, nombreOperacion, resultado)
    }

    // Funciones separadas para cada operación
    private fun sumar(a: Double, b: Double): Double = a + b
    private fun restar(a: Double, b: Double): Double = a - b
    private fun multiplicar(a: Double, b: Double): Double = a * b
    private fun dividir(a: Double, b: Double): Double = a / b
    private fun exponente(a: Double, b: Double): Double = Math.pow(a, b)
    private fun raizCuadrada(a: Double): Double = Math.sqrt(a)
}