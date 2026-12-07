package com.example.proyecto_tercer_semestre_backend.service

import com.example.proyecto_tercer_semestre_backend.model.Users
import com.example.proyecto_tercer_semestre_backend.repository.ProjectRepository
import com.example.proyecto_tercer_semestre_backend.repository.UsersRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException

@Service
class UsersService {
    @Autowired
    lateinit var usersRepository: UsersRepository

    @Autowired
    lateinit var projectRepository: ProjectRepository

    fun list(): List<Users> = usersRepository.findAll()

    fun getById(id: Int): Users = findUser(id)

    fun save(users: Users): Users {
        validate(users)
        val email = users.email!!
        if (usersRepository.existsByEmail(email)) conflict("Ya existe un usuario con ese correo")
        val newUser = Users().apply {
            idProject = users.idProject
            fullname = users.fullname
            this.email = email
            contact = users.contact
            status = users.status
        }
        return saveSafely(newUser)
    }

    fun update(id: Int, users: Users): Users {
        val current = findUser(id)
        validate(users)
        val email = users.email!!
        if (usersRepository.existsByEmailAndIdNot(email, id)) {
            conflict("Ya existe otro usuario con ese correo")
        }
        current.idProject = users.idProject
        current.fullname = users.fullname
        current.email = email
        current.contact = users.contact
        current.status = users.status
        return saveSafely(current)
    }

    fun patch(id: Int, changes: Map<String, Any?>): Users {
        val current = findUser(id)
        val allowed = setOf("idProject", "id_project", "fullname", "email", "contact", "status")
        val unknown = changes.keys - allowed
        if (unknown.isNotEmpty()) badRequest("Campos no permitidos: ${unknown.joinToString()}")
        if (changes.containsKey("idProject") && changes.containsKey("id_project")) {
            badRequest("Envía idProject o id_project, no ambos")
        }

        val projectKey = if (changes.containsKey("idProject")) "idProject" else "id_project"
        if (changes.containsKey(projectKey)) {
            current.idProject = changes[projectKey]?.toIntOrBadRequest(projectKey)
                ?: badRequest("$projectKey no puede ser null")
        }
        if (changes.containsKey("fullname")) {
            current.fullname = changes["fullname"] as? String
                ?: badRequest("fullname debe ser texto y no puede ser null")
        }
        if (changes.containsKey("email")) {
            current.email = changes["email"] as? String
                ?: badRequest("email debe ser texto y no puede ser null")
        }
        if (changes.containsKey("contact")) {
            current.contact = changes["contact"] as? String
        }
        if (changes.containsKey("status")) {
            current.status = changes["status"] as? String
        }

        validate(current)
        val email = current.email!!
        if (usersRepository.existsByEmailAndIdNot(email, id)) {
            conflict("Ya existe otro usuario con ese correo")
        }
        return saveSafely(current)
    }

    fun delete(id: Int) {
        if (!usersRepository.existsById(id)) notFound("No existe el usuario $id")
        try {
            usersRepository.deleteById(id)
            usersRepository.flush()
        } catch (ex: DataIntegrityViolationException) {
            conflict("No se pudo eliminar el usuario por una restricción de integridad")
        }
    }

    private fun findUser(id: Int): Users = usersRepository.findById(id).orElse(null)
        ?: notFound("No existe el usuario $id")

    private fun validate(users: Users) {
        val projectId = users.idProject ?: badRequest("idProject es obligatorio")
        if (!projectRepository.existsById(projectId)) {
            badRequest("El proyecto $projectId no existe")
        }
        val fullname = users.fullname
        if (fullname.isNullOrBlank()) badRequest("fullname es obligatorio")
        if (fullname.length > 100) badRequest("fullname no puede superar 100 caracteres")
        val email = users.email
        if (email.isNullOrBlank()) badRequest("email es obligatorio")
        if (email.length > 100) badRequest("email no puede superar 100 caracteres")
        if ((users.contact?.length ?: 0) > 15) badRequest("contact no puede superar 15 caracteres")
        if ((users.status?.length ?: 0) > 20) badRequest("status no puede superar 20 caracteres")
    }

    private fun saveSafely(users: Users): Users = try {
        usersRepository.saveAndFlush(users)
    } catch (ex: DataIntegrityViolationException) {
        conflict("No se pudo guardar el usuario por una restricción de integridad")
    }

    private fun Any.toIntOrBadRequest(field: String): Int {
        val number = this as? Number ?: badRequest("$field debe ser un número entero")
        val value = number.toLong()
        if (value !in Int.MIN_VALUE.toLong()..Int.MAX_VALUE.toLong()) {
            badRequest("$field está fuera del rango permitido para Int")
        }
        return value.toInt()
    }

    private fun badRequest(message: String): Nothing =
        throw ResponseStatusException(HttpStatus.BAD_REQUEST, message)

    private fun notFound(message: String): Nothing =
        throw ResponseStatusException(HttpStatus.NOT_FOUND, message)

    private fun conflict(message: String): Nothing =
        throw ResponseStatusException(HttpStatus.CONFLICT, message)
}
