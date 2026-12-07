package com.example.proyecto_tercer_semestre_backend.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "users")
class Users {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(updatable = false)
    var id: Int?= null
    @Column(nullable = false, length = 100)
    var fullname:String?= null
    @Column(nullable = false, unique = true, length = 100)
    var email:String?= null
    @Column(length = 15)
    var contact: String?= null
    @Column(name = "status", length = 20)
    var status:String?= "ACTIVE"
    @Column(name = "id_project", nullable = false)
    var idProject:Int?= null
}
