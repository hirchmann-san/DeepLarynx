package com.example.demo.service

import com.example.demo.dto.RoomResponse
import com.example.demo.dto.RoomCreateRequest
import com.example.demo.exception.NotFoundException
import com.example.demo.mapper.toResponse
import com.example.demo.model.Room
import com.example.demo.repository.FloorRepository
import com.example.demo.repository.RoomRepository
import org.springframework.stereotype.Service

@Service
class RoomService(
    private val roomRepository: RoomRepository,
    private val floorRepository: FloorRepository
) {
    fun getByFloorId(floorId: Long): List<RoomResponse> {
        return roomRepository.findByFloorId(floorId).map { it.toResponse() }
    }

    fun getById(id: Long): RoomResponse {
        return roomRepository.findById(id)
            .orElseThrow { NotFoundException("Room does not exist") }
            .toResponse()
    }

    fun create(request: RoomCreateRequest): RoomResponse {
        val floor = floorRepository.findById(request.floorId)
            .orElseThrow { NotFoundException("Floor does not exist") }

        val room = Room(
            name = request.name,
            capacity = request.capacity,
            equipment = request.equipment,
            status = request.status ?: "AVAILABLE",
            floor = floor
        )

        return roomRepository.save(room).toResponse()
    }
}
