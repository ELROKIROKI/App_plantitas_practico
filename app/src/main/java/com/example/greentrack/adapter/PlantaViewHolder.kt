package com.example.greentrack.adapter

import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.example.greentrack.R
import com.example.greentrack.databinding.ItemPlantaBinding
import com.example.greentrack.model.EstadoSalud
import com.example.greentrack.model.ImagenesPlanta
import com.example.greentrack.model.Planta

class PlantaViewHolder(private val binding: ItemPlantaBinding) : ViewHolder(binding.root) {

    fun render(planta: Planta, onClickListener: (Planta) -> Unit) {
        val context = binding.root.context
        binding.ivPlanta.setImageResource(ImagenesPlanta.recurso(planta.imagen))
        binding.tvNombre.text = planta.nombre
        binding.tvUbicacion.text = planta.ubicacion
        binding.tvRiego.text = context.getString(R.string.ultimo_riego, planta.riegoFormateado())

        val sana = planta.estadoSalud == EstadoSalud.SALUDABLE
        binding.tvEstado.setText(if (sana) R.string.saludable else R.string.necesita_atencion)
        binding.tvEstado.setBackgroundResource(
            if (sana) R.drawable.bg_status_healthy else R.drawable.bg_status_warning
        )
        binding.tvEstado.setTextColor(
            context.getColor(if (sana) R.color.exito_texto else R.color.aviso_texto)
        )

        binding.root.setOnClickListener { onClickListener(planta) }
    }
}
