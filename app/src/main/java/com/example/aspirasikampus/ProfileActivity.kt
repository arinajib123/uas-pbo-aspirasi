package com.example.aspirasikampus

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton

class ProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val user = UserManager.currentUser
        if (user == null) {
            finish()
            return
        }

        val tvNama = findViewById<TextView>(R.id.tvProfileNama)
        val tvNim = findViewById<TextView>(R.id.tvProfileNim)
        val tvEmail = findViewById<TextView>(R.id.tvProfileEmail)
        val tvRole = findViewById<TextView>(R.id.tvProfileRole)
        val btnLogout = findViewById<MaterialButton>(R.id.btnLogout)
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarProfile)
        val rvHistory = findViewById<RecyclerView>(R.id.rvHistory)

        // Set Data Diri
        tvNama.text = user.nama
        tvNim.text = "NIM: ${user.nim}"
        tvEmail.text = user.email
        tvRole.text = user.role.uppercase()

        // Set Riwayat Aspirasi
        val historyList = AspirasiManager.getAspirasiByUser(user.email).toMutableList()
        val adapter = AspirasiAdapter(
            historyList,
            onItemClick = { aspirasi ->
                val intent = Intent(this, DetailActivity::class.java)
                intent.putExtra("EXTRA_ASPIRASI", aspirasi)
                startActivity(intent)
            },
            onEditClick = { /* Edit logic in Main or here */ },
            onDeleteClick = { aspirasi ->
                AspirasiManager.deleteAspirasi(aspirasi.id)
                historyList.remove(aspirasi)
                rvHistory.adapter?.notifyDataSetChanged()
            }
        )
        rvHistory.adapter = adapter

        toolbar.setNavigationOnClickListener { finish() }

        btnLogout.setOnClickListener {
            UserManager.currentUser = null
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}