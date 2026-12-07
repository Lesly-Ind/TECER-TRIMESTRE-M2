package com.example.proyecto_tercer_semestre_backend.controller

import com.example.proyecto_tercer_semestre_backend.model.Skills
import com.example.proyecto_tercer_semestre_backend.service.SkillsService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/skills")
@CrossOrigin(methods = [RequestMethod.GET, RequestMethod.POST, RequestMethod.PATCH, RequestMethod.PUT, RequestMethod.DELETE])
class SkillsController {
    @Autowired
    lateinit var skillsService: SkillsService

    @GetMapping
    fun list(): ResponseEntity<List<Skills>> = ResponseEntity.ok(skillsService.list())

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Int): ResponseEntity<Skills> =
        ResponseEntity.ok(skillsService.getById(id))

    @PostMapping
    fun save(@RequestBody skills: Skills): ResponseEntity<Skills> =
        ResponseEntity.status(HttpStatus.CREATED).body(skillsService.save(skills))

    @PutMapping("/{id}")
    fun update(@PathVariable id: Int, @RequestBody skills: Skills): ResponseEntity<Skills> =
        ResponseEntity.ok(skillsService.update(id, skills))

    @PatchMapping("/{id}")
    fun patch(@PathVariable id: Int, @RequestBody changes: Map<String, Any?>): ResponseEntity<Skills> =
        ResponseEntity.ok(skillsService.patch(id, changes))

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Int): ResponseEntity<Void> {
        skillsService.delete(id)
        return ResponseEntity.noContent().build()
    }
}
