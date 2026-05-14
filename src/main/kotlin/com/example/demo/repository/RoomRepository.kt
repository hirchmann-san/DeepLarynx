package com.example.demo.repository

import com.example.demo.model.Room
import org.springframework.data.jpa.repository.JpaRepository

interface RoomRepository : JpaRepository<Room, Long> {
    fun findByFloorId(floorId: Long): List<Room>
}
