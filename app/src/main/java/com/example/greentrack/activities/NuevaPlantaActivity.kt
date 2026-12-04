package com.example.greentrack.activities

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import com.example.greentrack.R
import com.example.greentrack.databinding.ActivityNuevaPlantaBinding
import com.example.greentrack.model.EstadoSalud
import com.example.greentrack.model.ImagenesPlanta
import com.example.greentrack.model.Planta
import com.google.android.material.snackbar.Snackbar
import java.util.Calendar
import java.util.Locale
import java.util.UUID

class NuevaPlantaActivity : AppCompatActivity() {
    private lateinit var binding: ActivityNuevaPlantaBinding
    private var fecha = ""
    private var hora = ""
    private var imagen = ImagenesPlanta.GENERICA

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityNuevaPlantaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        binding.toolbar.setNavigationOnClickListener { finish() }
        setupSelectorImagen()
        binding.btnFecha.setOnClickListener { elegirFecha() }
        binding.btnHora.setOnClickListener { elegirHora() }
        binding.btnGuardar.setOnClickListener { guardar() }

        binding.etNombre.doAfterTextChanged { binding.tilNombre.error = null }
        binding.etUbicacion.doAfterTextChanged { binding.tilUbicacion.error = null }
    }

    private fun setupSelectorImagen() {
        binding.actvImagen.setSimpleItems(R.array.imagenes_planta)
        binding.actvImagen.setOnItemClickListener { _, _, position, _ ->
            imagen = ImagenesPlanta.imagenDrawable(ImagenesPlanta.referencias[position])
            binding.ivPreview.setImageResource(ImagenesPlanta.recurso(imagen))
        }
    }

    private fun elegirFecha() {
        val c = Calendar.getInstance()
        val dialog = DatePickerDialog(
            this,
            { _, year, month, day ->
                fecha = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)
                val visible = String.format(Locale.US, "%02d/%02d/%04d", day, month + 1, year)
                binding.btnFecha.text = getString(R.string.fecha_elegida, visible)
            },
            c.get(Calendar.YEAR),
            c.get(Calendar.MONTH),
            c.get(Calendar.DAY_OF_MONTH)
        )
        dialog.datePicker.maxDate = System.currentTimeMillis()
        dialog.show()
    }

    private fun elegirHora() {
        val c = Calendar.getInstance()
        TimePickerDialog(
            this,
            { _, hourOfDay, minute ->
                hora = String.format(Locale.US, "%02d:%02d", hourOfDay, minute)
                binding.btnHora.text = getString(R.string.hora_elegida, hora)
            },
            c.get(Calendar.HOUR_OF_DAY),
            c.get(Calendar.MINUTE),
            true
        ).show()
    }

    private fun guardar() {
        val nombre = binding.etNombre.text.toString().trim()
        val ubicacion = binding.etUbicacion.text.toString().trim()
        val notas = binding.etNotas.text.toString().trim()

        binding.tilNombre.error =
            if (nombre.isEmpty()) getString(R.string.campo_obligatorio) else null
        binding.tilUbicacion.error =
            if (ubicacion.isEmpty()) getString(R.string.campo_obligatorio) else null
        if (nombre.isEmpty() || ubicacion.isEmpty()) return

        if (fecha.isEmpty() || hora.isEmpty()) {
            Snackbar.make(binding.root, R.string.falta_fecha_hora, Snackbar.LENGTH_SHORT).show()
            return
        }

        val planta = Planta(
            id = UUID.randomUUID().toString(),
            nombre = nombre,
            ubicacion = ubicacion,
            notas = notas,
            fechaUltimoRiego = fecha,
            horaUltimoRiego = hora,
            estadoSalud = EstadoSalud.SALUDABLE,
            imagen = imagen
        )
        setResult(RESULT_OK, Intent().putExtra("planta", planta))
        finish()
    }
}
