package com.example.demo.repository

import com.example.demo.model.Floor
import org.springframework.data.jpa.repository.JpaRepository

interface FloorRepository : JpaRepository<Floor, Long> {
    fun findByBuildingId(buildingId: Long): List<Floor>
}
