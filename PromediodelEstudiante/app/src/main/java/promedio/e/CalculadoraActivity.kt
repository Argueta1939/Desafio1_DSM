package promedio.e

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CalculadoraActivity : AppCompatActivity() {

    private lateinit var etNumero1: TextInputEditText
    private lateinit var etNumero2: TextInputEditText
    private lateinit var spinnerOperacion: Spinner
    private lateinit var tvResultado: TextView

    companion object {
        private const val PERMISSION_REQUEST_CODE = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calculadora)

        etNumero1 = findViewById(R.id.etNumero1)
        etNumero2 = findViewById(R.id.etNumero2)
        spinnerOperacion = findViewById(R.id.spinnerOperacion)
        tvResultado = findViewById(R.id.tvResultado)

        val operaciones = resources.getStringArray(R.array.operaciones)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, operaciones)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerOperacion.adapter = adapter

        findViewById<MaterialButton>(R.id.btnCalcularCalculadora).setOnClickListener {
            realizarCalculo()
        }

        findViewById<MaterialButton>(R.id.btnVerHistorial).setOnClickListener {
            verHistorial()
        }

        findViewById<MaterialButton>(R.id.btnExportarHistorial).setOnClickListener {
            exportarHistorial()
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

        if (posicion != 6) {
            if (num2Str.isEmpty()) {
                etNumero2.error = getString(R.string.error_numero2_vacio)
                return
            }
        }

        val num2 = if (num2Str.isNotEmpty()) num2Str.toDoubleOrNull() else null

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

        val resultadoStr = "%.2f".format(resultado)
        tvResultado.text = getString(R.string.resultado_calculadora, nombreOperacion, resultado)

        val operacionTexto = if (posicion != 6) {
            "$nombreOperacion: $num1Str y $num2Str = $resultadoStr"
        } else {
            "$nombreOperacion: $num1Str = $resultadoStr"
        }

        guardarHistorial(operacionTexto)
    }

    private fun guardarHistorial(operacion: String) {
        try {
            val fecha = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
            val linea = "$fecha - $operacion\n"

            val file = File(filesDir, "historial_calculadora.txt")
            val fos = FileOutputStream(file, true)
            fos.write(linea.toByteArray())
            fos.close()

            Toast.makeText(this, "Operación guardada en historial", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Error al guardar historial: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun verHistorial() {
        try {
            val file = File(filesDir, "historial_calculadora.txt")
            if (!file.exists()) {
                Toast.makeText(this, "No hay historial disponible", Toast.LENGTH_SHORT).show()
                return
            }

            val contenido = file.readText()
            if (contenido.isEmpty()) {
                Toast.makeText(this, "No hay operaciones registradas", Toast.LENGTH_SHORT).show()
                return
            }

            AlertDialog.Builder(this)
                .setTitle("Historial de Operaciones")
                .setMessage(contenido)
                .setPositiveButton("Cerrar", null)
                .show()
        } catch (e: Exception) {
            Toast.makeText(this, "Error al leer historial: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun exportarHistorial() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            exportarHistorialModerno()
        } else {
            exportarHistorialLegacy()
        }
    }

    private fun exportarHistorialModerno() {
        try {
            val file = File(filesDir, "historial_calculadora.txt")
            if (!file.exists()) {
                Toast.makeText(this, "No hay historial para exportar", Toast.LENGTH_SHORT).show()
                return
            }

            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val destFile = File(downloadsDir, "historial_calculadora.txt")

            file.copyTo(destFile, overwrite = true)
            Toast.makeText(this, "Historial exportado a Descargas", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Error al exportar: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun exportarHistorialLegacy() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
                PERMISSION_REQUEST_CODE
            )
            return
        }

        try {
            val file = File(filesDir, "historial_calculadora.txt")
            if (!file.exists()) {
                Toast.makeText(this, "No hay historial para exportar", Toast.LENGTH_SHORT).show()
                return
            }

            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val destFile = File(downloadsDir, "historial_calculadora.txt")

            file.copyTo(destFile, overwrite = true)
            Toast.makeText(this, "Historial exportado a Descargas", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Error al exportar: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                exportarHistorialLegacy()
            } else {
                Toast.makeText(this, "Permiso denegado para exportar", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun sumar(a: Double, b: Double): Double = a + b
    private fun restar(a: Double, b: Double): Double = a - b
    private fun multiplicar(a: Double, b: Double): Double = a * b
    private fun dividir(a: Double, b: Double): Double = a / b
    private fun exponente(a: Double, b: Double): Double = Math.pow(a, b)
    private fun raizCuadrada(a: Double): Double = Math.sqrt(a)
}