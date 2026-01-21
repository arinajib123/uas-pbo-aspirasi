package com.example.aspirasikampus

import java.io.Serializable

data class User(
    val nama: String,
    val nim: String,
    val email: String,
    val password: String,
    val role: String // "Mahasiswa" or "Admin"
) : Serializable