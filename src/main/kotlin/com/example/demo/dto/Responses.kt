package com.example.demo.dto

import io.swagger.v3.oas.annotations.media.Schema
import java.time.LocalDateTime

data class BuildingResponse(
    @Schema(example = "1")
    val id: Long?,

    @Schema(example = "Building A")
    val name: String,

    @Schema(example = "Kilinskiego 98")
    val address: String?,

    @Schema(example = "Main university building")
    val description: String?
)

data class FloorResponse(
    @Schema(example = "1")
    val id: Long?,

    @Schema(example = "1")
    val number: Int,

    @Schema(example = "1")
    val buildingId: Long?,

    @Schema(example = "Building A")
    val buildingName: String
)

data class RoomResponse(
    @Schema(example = "1")
    val id: Long?,

    @Schema(example = "A101")
    val name: String,

    @Schema(example = "30")
    val capacity: Int,

    @Schema(example = "Projector, whiteboard")
    val equipment: String?,

    @Schema(example = "AVAILABLE")
    val status: String,

    @Schema(example = "2")
    val floorId: Long?,

    @Schema(example = "1")
    val floorNumber: Int,

    @Schema(example = "1")
    val buildingId: Long?,

    @Schema(example = "Building A")
    val buildingName: String
)

data class ReservationResponse(
    @Schema(example = "1")
    val id: Long?,

    @Schema(example = "1")
    val roomId: Long?,

    @Schema(example = "A101")
    val roomName: String,

    @Schema(example = "Building A")
    val buildingName: String,

    @Schema(example = "1")
    val floorNumber: Int,

    @Schema(example = "Anna Kowalska")
    val userName: String,

    @Schema(example = "2026-05-13T12:00:00")
    val startTime: LocalDateTime,

    @Schema(example = "2026-05-13T14:00:00")
    val endTime: LocalDateTime,

    @Schema(example = "ACTIVE")
    val status: String
)

data class ErrorResponse(
    @Schema(example = "Room already reserved in this time range")
    val message: String,

    @Schema(example = "2026-05-13T12:00:00")
    val timestamp: LocalDateTime,

    @Schema(example = "409")
    val status: Int
)
