package com.example.demo.service

import com.example.demo.dto.BuildingCreateRequest
import com.example.demo.dto.BuildingResponse
import com.example.demo.mapper.toResponse
import com.example.demo.model.Building
import com.example.demo.repository.BuildingRepository
import org.springframework.stereotype.Service

@Service
class BuildingService(
    private val buildingRepository: BuildingRepository
) {
    fun getAll(): List<BuildingResponse> {
        return buildingRepository.findAll().map { it.toResponse() }
    }

    fun create(request: BuildingCreateRequest): BuildingResponse {
        val building = Building(
            name = request.name,
            address = request.address,
            description = request.description
        )

        return buildingRepository.save(building).toResponse()
    }
}
