package com.example.proyecto_tercer_semestre_backend.service

import com.example.proyecto_tercer_semestre_backend.model.Skills
import com.example.proyecto_tercer_semestre_backend.repository.ProjectRepository
import com.example.proyecto_tercer_semestre_backend.repository.SkillsRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException

@Service
class SkillsService {
    @Autowired
    lateinit var skillsRepository: SkillsRepository

    @Autowired
    lateinit var projectRepository: ProjectRepository

    fun list(): List<Skills> = skillsRepository.findAll()

    fun getById(id: Int): Skills = findSkill(id)

    fun save(skills: Skills): Skills {
        validate(skills)
        val newSkill = Skills().apply {
            idProject = skills.idProject
            description = skills.description
        }
        return saveSafely(newSkill)
    }

    fun update(id: Int, skills: Skills): Skills {
        val current = findSkill(id)
        validate(skills)
        current.idProject = skills.idProject
        current.description = skills.description
        return saveSafely(current)
    }

    fun patch(id: Int, changes: Map<String, Any?>): Skills {
        val current = findSkill(id)
        val allowed = setOf("idProject", "id_project", "description")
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
        if (changes.containsKey("description")) {
            current.description = changes["description"] as? String
                ?: badRequest("description debe ser texto y no puede ser null")
        }
        validate(current)
        return saveSafely(current)
    }

    fun delete(id: Int) {
        if (!skillsRepository.existsById(id)) notFound("No existe la habilidad $id")
        try {
            skillsRepository.deleteById(id)
            skillsRepository.flush()
        } catch (ex: DataIntegrityViolationException) {
            conflict("No se pudo eliminar la habilidad por una restricción de integridad")
        }
    }

    private fun findSkill(id: Int): Skills = skillsRepository.findById(id).orElse(null)
        ?: notFound("No existe la habilidad $id")

    private fun validate(skills: Skills) {
        val projectId = skills.idProject ?: badRequest("idProject es obligatorio")
        if (!projectRepository.existsById(projectId)) {
            badRequest("El proyecto $projectId no existe")
        }
        val description = skills.description
        if (description.isNullOrBlank()) badRequest("description es obligatorio")
        if (description.length > 50) badRequest("description no puede superar 50 caracteres")
    }

    private fun saveSafely(skills: Skills): Skills = try {
        skillsRepository.saveAndFlush(skills)
    } catch (ex: DataIntegrityViolationException) {
        conflict("No se pudo guardar la habilidad por una restricción de integridad")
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
