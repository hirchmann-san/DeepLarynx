package com.example.demo.controller

import com.example.demo.dto.FloorCreateRequest
import com.example.demo.dto.FloorResponse
import com.example.demo.service.FloorService
import io.swagger.v3.oas.annotations.Operation
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/floors")
class FloorController(
    private val floorService: FloorService
) {
    @Operation(summary = "Get floors by building")
    @GetMapping
    fun getFloors(@RequestParam buildingId: Long): List<FloorResponse> {
        return floorService.getByBuildingId(buildingId)
    }

    @Operation(summary = "Create a floor")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createFloor(@Valid @RequestBody request: FloorCreateRequest): FloorResponse {
        return floorService.create(request)
    }
}
