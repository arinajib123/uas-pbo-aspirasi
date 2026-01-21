package com.example.aspirasikampus

import java.io.Serializable
import java.util.UUID

data class Aspirasi(
    val id: String = UUID.randomUUID().toString(),
    val userEmail: String,
    var judul: String,
    var kategori: String,
    var isi: String,
    var status: String = "Diajukan", // "Diajukan", "Diproses", "Selesai"
    var isAnonim: Boolean = false,
    var fotoUri: String? = null,
    val timestamp: Long = System.currentTimeMillis()
) : Serializable