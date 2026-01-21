package com.example.aspirasikampus

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputEditText
import java.io.File
import java.io.FileOutputStream

class MainActivity : AppCompatActivity() {

    private var aspirasiSedangDiedit: Aspirasi? = null
    private var selectedFotoUri: Uri? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            // Simpan gambar secara lokal agar permanen
            val localUri = saveImageToInternalStorage(it)
            if (localUri != null) {
                selectedFotoUri = localUri
                val ivPreview = findViewById<ImageView>(R.id.ivPreviewFoto)
                val btnClear = findViewById<ImageButton>(R.id.btnClearFoto)
                ivPreview.setImageURI(localUri)
                ivPreview.visibility = View.VISIBLE
                btnClear.visibility = View.VISIBLE
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val currentUser = UserManager.currentUser
        if (currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        val actvKategori = findViewById<AutoCompleteTextView>(R.id.actvKategori)
        val categories = arrayOf("Akademik", "Fasilitas", "Keuangan", "Kemahasiswaan", "Lainnya")
        actvKategori.setAdapter(ArrayAdapter(this, android.R.layout.simple_list_item_1, categories))

        val etJudul = findViewById<TextInputEditText>(R.id.etJudul)
        val etIsi = findViewById<TextInputEditText>(R.id.etIsi)
        val switchAnonim = findViewById<SwitchMaterial>(R.id.switchAnonim)
        val btnPilihFoto = findViewById<Button>(R.id.btnPilihFoto)
        val ivPreview = findViewById<ImageView>(R.id.ivPreviewFoto)
        val btnClearFoto = findViewById<ImageButton>(R.id.btnClearFoto)
        val btnKirim = findViewById<Button>(R.id.btnKirim)

        switchAnonim.setOnCheckedChangeListener { _, isChecked ->
            switchAnonim.text = if (isChecked) "Kirim sebagai Anonim (Identitas Tersembunyi)" else "Kirim secara Publik (Nama akan Terlihat)"
        }

        btnPilihFoto.setOnClickListener { pickImageLauncher.launch("image/*") }
        btnClearFoto.setOnClickListener {
            selectedFotoUri = null
            ivPreview.visibility = View.GONE
            btnClearFoto.visibility = View.GONE
        }

        // Mode Edit: Ambil data lama
        intent.getSerializableExtra("EXTRA_EDIT_ASPIRASI")?.let { 
            val aspirasi = it as Aspirasi
            aspirasiSedangDiedit = aspirasi
            etJudul.setText(aspirasi.judul)
            actvKategori.setText(aspirasi.kategori, false)
            etIsi.setText(aspirasi.isi)
            switchAnonim.isChecked = aspirasi.isAnonim
            
            if (aspirasi.fotoUri != null) {
                selectedFotoUri = Uri.parse(aspirasi.fotoUri)
                ivPreview.setImageURI(selectedFotoUri)
                ivPreview.visibility = View.VISIBLE
                btnClearFoto.visibility = View.VISIBLE
            }
            btnKirim.text = "Update Aspirasi"
        }

        btnKirim.setOnClickListener {
            val judul = etJudul.text.toString().trim()
            val kat = actvKategori.text.toString()
            val isi = etIsi.text.toString().trim()
            val isAnonim = switchAnonim.isChecked

            if (judul.isNotEmpty() && kat.isNotEmpty() && isi.isNotEmpty()) {
                val finalFotoUri = selectedFotoUri?.toString()
                
                if (aspirasiSedangDiedit != null) {
                    val updated = aspirasiSedangDiedit!!.copy(
                        judul = judul, kategori = kat, isi = isi, 
                        isAnonim = isAnonim, fotoUri = finalFotoUri
                    )
                    AspirasiManager.updateAspirasi(updated)
                } else {
                    val newAspirasi = Aspirasi(
                        userEmail = currentUser.email, judul = judul, kategori = kat, 
                        isi = isi, isAnonim = isAnonim, fotoUri = finalFotoUri
                    )
                    AspirasiManager.addAspirasi(newAspirasi)
                }
                finish()
            } else {
                Toast.makeText(this, "Harap isi semua kolom", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Fungsi untuk menyalin gambar ke internal storage agar permanen
    private fun saveImageToInternalStorage(uri: Uri): Uri? {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val file = File(filesDir, "aspirasi_${System.currentTimeMillis()}.jpg")
            val outputStream = FileOutputStream(file)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()
            Uri.fromFile(file)
        } catch (e: Exception) {
            null
        }
    }
}