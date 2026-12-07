package com.example.proyecto_tercer_semestre_backend.controller

import com.example.proyecto_tercer_semestre_backend.model.Users
import com.example.proyecto_tercer_semestre_backend.service.UsersService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/users")
@CrossOrigin(methods = [RequestMethod.GET, RequestMethod.POST, RequestMethod.PATCH, RequestMethod.PUT, RequestMethod.DELETE])
class UsersController {
    @Autowired
    lateinit var usersService: UsersService

    @GetMapping
    fun list(): ResponseEntity<List<Users>> = ResponseEntity.ok(usersService.list())

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Int): ResponseEntity<Users> =
        ResponseEntity.ok(usersService.getById(id))

    @PostMapping
    fun save(@RequestBody users: Users): ResponseEntity<Users> =
        ResponseEntity.status(HttpStatus.CREATED).body(usersService.save(users))

    @PutMapping("/{id}")
    fun update(@PathVariable id: Int, @RequestBody users: Users): ResponseEntity<Users> =
        ResponseEntity.ok(usersService.update(id, users))

    @PatchMapping("/{id}")
    fun patch(@PathVariable id: Int, @RequestBody changes: Map<String, Any?>): ResponseEntity<Users> =
        ResponseEntity.ok(usersService.patch(id, changes))

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Int): ResponseEntity<Void> {
        usersService.delete(id)
        return ResponseEntity.noContent().build()
    }
}
