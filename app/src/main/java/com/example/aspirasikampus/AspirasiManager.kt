package com.example.aspirasikampus

object AspirasiManager {
    private val allAspirasi = mutableListOf<Aspirasi>()

    fun addAspirasi(aspirasi: Aspirasi) {
        allAspirasi.add(0, aspirasi)
    }

    fun getAllAspirasi(): List<Aspirasi> = allAspirasi

    fun getAspirasiByUser(email: String): List<Aspirasi> {
        return allAspirasi.filter { it.userEmail == email }
    }

    fun updateAspirasi(updated: Aspirasi) {
        val index = allAspirasi.indexOfFirst { it.id == updated.id }
        if (index != -1) {
            allAspirasi[index] = updated
        }
    }

    fun deleteAspirasi(id: String) {
        allAspirasi.removeAll { it.id == id }
    }

    fun getCountByStatus(status: String): Int {
        return allAspirasi.count { it.status == status }
    }
}