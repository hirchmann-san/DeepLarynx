package com.example.demo.model

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(name = "reservations")
class Reservation(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @ManyToOne
    @JoinColumn(name = "room_id")
    var room: Room = Room(),

    var userName: String = "",

    var startTime: LocalDateTime = LocalDateTime.now(),

    var endTime: LocalDateTime = LocalDateTime.now(),

    var status: String = "ACTIVE"
)
