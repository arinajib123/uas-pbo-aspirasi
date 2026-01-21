package com.example.aspirasikampus

object UserManager {
    private val users = mutableListOf<User>()
    var currentUser: User? = null

    fun register(user: User): Boolean {
        if (users.any { it.email == user.email }) return false
        users.add(user)
        return true
    }

    fun login(email: String, password: String): User? {
        val user = users.find { it.email == email && it.password == password }
        currentUser = user
        return user
    }
}