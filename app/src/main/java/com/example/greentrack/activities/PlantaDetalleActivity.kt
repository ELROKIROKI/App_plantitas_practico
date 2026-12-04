package com.example.greentrack.activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.greentrack.R
import com.example.greentrack.databinding.ActivityPlantaDetalleBinding
import com.example.greentrack.model.EstadoSalud
import com.example.greentrack.model.ImagenesPlanta
import com.example.greentrack.model.Planta

class PlantaDetalleActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPlantaDetalleBinding
    private lateinit var estado: EstadoSalud

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityPlantaDetalleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val planta = intent.getSerializableExtra("planta", Planta::class.java)
        if (planta == null) {
            finish()
            return
        }
        estado = planta.estadoSalud

        binding.ivPlanta.setImageResource(ImagenesPlanta.recurso(planta.imagen))
        binding.tvNombre.text = planta.nombre
        binding.tvUbicacion.text = planta.ubicacion
        binding.tvRiego.text = getString(R.string.ultimo_riego, planta.riegoFormateado())
        binding.tvNotas.text = planta.notas.ifEmpty { getString(R.string.sin_notas) }
        pintarEstado()

        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.btnCambiarEstado.setOnClickListener {
            estado = if (estado == EstadoSalud.SALUDABLE) {
                EstadoSalud.NECESITA_ATENCION
            } else {
                EstadoSalud.SALUDABLE
            }
            pintarEstado()
        }

        binding.btnGuardar.setOnClickListener {
            val actualizada = planta.copy(estadoSalud = estado)
            setResult(RESULT_OK, Intent().putExtra("planta", actualizada))
            finish()
        }
    }

    private fun pintarEstado() {
        val sana = estado == EstadoSalud.SALUDABLE
        binding.tvEstado.setText(if (sana) R.string.saludable else R.string.necesita_atencion)
        binding.tvEstado.setBackgroundResource(
            if (sana) R.drawable.bg_status_healthy else R.drawable.bg_status_warning
        )
        binding.tvEstado.setTextColor(
            getColor(if (sana) R.color.exito_texto else R.color.aviso_texto)
        )
        binding.btnCambiarEstado.setText(
            if (sana) R.string.marcar_atencion else R.string.marcar_saludable
        )
    }
}
