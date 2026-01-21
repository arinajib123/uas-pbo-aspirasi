package com.example.aspirasikampus

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton

class DashboardActivity : AppCompatActivity() {

    private lateinit var tvDiajukan: TextView
    private lateinit var tvDiproses: TextView
    private lateinit var tvSelesai: TextView
    private lateinit var rvDashboard: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_dashboard)

        // Penanganan agar tidak mentok bar notifikasi
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_dashboard)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvDiajukan = findViewById(R.id.tvCountDiajukan)
        tvDiproses = findViewById(R.id.tvCountDiproses)
        tvSelesai = findViewById(R.id.tvCountSelesai)
        rvDashboard = findViewById(R.id.rvDashboard)
        val btnCreate = findViewById<MaterialButton>(R.id.btnNavCreate)
        val fabProfile = findViewById<FloatingActionButton>(R.id.fabProfile)

        btnCreate.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }

        fabProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        setupRecyclerView()
        updateSummary()
    }

    override fun onResume() {
        super.onResume()
        updateSummary()
        setupRecyclerView() // Refresh list
    }

    private fun updateSummary() {
        tvDiajukan.text = AspirasiManager.getCountByStatus("Diajukan").toString()
        tvDiproses.text = AspirasiManager.getCountByStatus("Diproses").toString()
        tvSelesai.text = AspirasiManager.getCountByStatus("Selesai").toString()
    }

    private fun setupRecyclerView() {
        val listData = AspirasiManager.getAllAspirasi().toMutableList()
        val adapter = AspirasiAdapter(
            listData,
            onItemClick = { aspirasi ->
                val intent = Intent(this, DetailActivity::class.java)
                intent.putExtra("EXTRA_ASPIRASI", aspirasi)
                startActivity(intent)
            },
            onEditClick = { aspirasi ->
                val intent = Intent(this, MainActivity::class.java)
                intent.putExtra("EXTRA_EDIT_ASPIRASI", aspirasi)
                startActivity(intent)
            },
            onDeleteClick = { aspirasi ->
                AspirasiManager.deleteAspirasi(aspirasi.id)
                updateSummary()
                setupRecyclerView()
            }
        )
        rvDashboard.adapter = adapter
    }
}