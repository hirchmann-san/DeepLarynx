package com.example.demo.service

import com.example.demo.dto.FloorCreateRequest
import com.example.demo.dto.FloorResponse
import com.example.demo.exception.NotFoundException
import com.example.demo.mapper.toResponse
import com.example.demo.model.Floor
import com.example.demo.repository.BuildingRepository
import com.example.demo.repository.FloorRepository
import org.springframework.stereotype.Service

@Service
class FloorService(
    private val floorRepository: FloorRepository,
    private val buildingRepository: BuildingRepository
) {
    fun getByBuildingId(buildingId: Long): List<FloorResponse> {
        return floorRepository.findByBuildingId(buildingId).map { it.toResponse() }
    }

    fun create(request: FloorCreateRequest): FloorResponse {
        val building = buildingRepository.findById(request.buildingId)
            .orElseThrow { NotFoundException("Building does not exist") }

        val floor = Floor(
            number = request.number,
            building = building
        )

        return floorRepository.save(floor).toResponse()
    }
}
