package com.example.demo.controller

import com.example.demo.dto.BuildingCreateRequest
import com.example.demo.dto.BuildingResponse
import com.example.demo.service.BuildingService
import io.swagger.v3.oas.annotations.Operation
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/buildings")
class BuildingController(
    private val buildingService: BuildingService
) {
    @Operation(summary = "Get all buildings")
    @GetMapping
    fun getBuildings(): List<BuildingResponse> {
        return buildingService.getAll()
    }

    @Operation(summary = "Create a building")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createBuilding(@Valid @RequestBody request: BuildingCreateRequest): BuildingResponse {
        return buildingService.create(request)
    }
}
