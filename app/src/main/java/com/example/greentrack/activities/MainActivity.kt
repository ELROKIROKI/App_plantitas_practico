package com.example.greentrack.activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.greentrack.adapter.PlantaAdapter
import com.example.greentrack.databinding.ActivityMainBinding
import com.example.greentrack.model.EstadoSalud
import com.example.greentrack.model.Planta
import com.example.greentrack.provider.PlantaProvider

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: PlantaAdapter
    private val listaPlantas: MutableList<Planta> = mutableListOf()

    private val nuevaLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val nueva = result.data?.getSerializableExtra("planta", Planta::class.java)
            if (nueva != null) {
                listaPlantas.add(nueva)
                actualizarLista()
            }
        }
    }

    private val detalleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val editada = result.data?.getSerializableExtra("planta", Planta::class.java)
            if (editada != null) {
                val posicion = listaPlantas.indexOfFirst { it.id == editada.id }
                if (posicion != -1) {
                    listaPlantas[posicion] = editada
                    actualizarLista()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        listaPlantas.addAll(PlantaProvider.cargarLista())
        initRecyclerView()
        setupSwipeRefresh()

        binding.btnAdd.setOnClickListener {
            nuevaLauncher.launch(Intent(this, NuevaPlantaActivity::class.java))
        }
    }

    private fun initRecyclerView() {
        adapter = PlantaAdapter { planta -> onItemSelected(planta) }
        binding.rvPlantas.layoutManager = LinearLayoutManager(this)
        binding.rvPlantas.adapter = adapter
        actualizarLista()
    }

    private fun actualizarLista() {
        adapter.submitList(listaPlantas.toList())
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            listaPlantas.sortWith(
                compareBy<Planta> { it.estadoSalud != EstadoSalud.NECESITA_ATENCION }
                    .thenBy { it.fechaUltimoRiego }
                    .thenBy { it.horaUltimoRiego }
            )
            adapter.submitList(listaPlantas.toList()) {
                binding.rvPlantas.scrollToPosition(0)
            }
            binding.swipeRefresh.isRefreshing = false
        }
    }

    private fun onItemSelected(planta: Planta) {
        val intent = Intent(this, PlantaDetalleActivity::class.java)
        intent.putExtra("planta", planta)
        detalleLauncher.launch(intent)
    }
}
