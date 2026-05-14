package com.example.demo.repository

import com.example.demo.model.Building
import org.springframework.data.jpa.repository.JpaRepository

interface BuildingRepository : JpaRepository<Building, Long>
