package com.example.aspirasikampus

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.appbar.MaterialToolbar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detail)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val aspirasi = intent.getSerializableExtra("EXTRA_ASPIRASI") as? Aspirasi

        val tvJudul = findViewById<TextView>(R.id.tvDetailJudul)
        val tvKategori = findViewById<TextView>(R.id.tvDetailKategori)
        val tvIsi = findViewById<TextView>(R.id.tvDetailIsi)
        val tvAnonim = findViewById<TextView>(R.id.tvDetailAnonim)
        val ivFoto = findViewById<ImageView>(R.id.ivDetailFoto)
        val tvTime = findViewById<TextView>(R.id.tvDetailTime)
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarDetail)

        aspirasi?.let {
            tvJudul.text = it.judul
            tvKategori.text = it.kategori.uppercase()
            tvIsi.text = it.isi
            tvAnonim.visibility = if (it.isAnonim) View.VISIBLE else View.GONE
            
            // Perbaikan Logika Gambar: Pastikan URI valid
            if (!it.fotoUri.isNullOrEmpty()) {
                try {
                    val uri = Uri.parse(it.fotoUri)
                    ivFoto.setImageURI(uri)
                    ivFoto.visibility = View.VISIBLE
                    
                    // Jika gambar tetap tidak muncul, bisa jadi karena permission gallery.
                    // Untuk testing, pastikan memilih gambar yang baru saja diambil.
                } catch (e: Exception) {
                    ivFoto.visibility = View.GONE
                }
            } else {
                ivFoto.visibility = View.GONE
            }

            val sdf = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale.getDefault())
            tvTime.text = "Dikirim pada: ${sdf.format(Date(it.timestamp))}"
        }

        toolbar.setNavigationOnClickListener {
            finish()
        }
    }
}