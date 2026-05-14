package com.example.demo.controller

import com.example.demo.dto.RoomCreateRequest
import com.example.demo.dto.RoomResponse
import com.example.demo.service.RoomService
import io.swagger.v3.oas.annotations.Operation
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/rooms")
class RoomController(
    private val roomService: RoomService
) {
    @Operation(summary = "Get rooms by floor")
    @GetMapping
    fun getRooms(@RequestParam floorId: Long): List<RoomResponse> {
        return roomService.getByFloorId(floorId)
    }

    @Operation(summary = "Get room by id")
    @GetMapping("/{id}")
    fun getRoom(@PathVariable id: Long): RoomResponse {
        return roomService.getById(id)
    }

    @Operation(summary = "Create a room")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createRoom(@Valid @RequestBody request: RoomCreateRequest): RoomResponse {
        return roomService.create(request)
    }
}
