package com.example.proyecto_tercer_semestre_backend.repository

import com.example.proyecto_tercer_semestre_backend.model.Users
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface UsersRepository:JpaRepository <Users, Int> {
    fun existsByEmail(email: String): Boolean
    fun existsByEmailAndIdNot(email: String, id: Int): Boolean
    fun findByIdProject(idProject: Int?): List<Users>
}
