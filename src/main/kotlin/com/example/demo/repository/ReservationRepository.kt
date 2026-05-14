package com.example.demo.repository

import com.example.demo.model.Reservation
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDateTime

interface ReservationRepository : JpaRepository<Reservation, Long> {
    fun findByRoomId(roomId: Long): List<Reservation>

    fun findByRoomFloorBuildingId(buildingId: Long): List<Reservation>

    @Query(
        """
        SELECT CASE WHEN COUNT(reservation) > 0 THEN true ELSE false END
        FROM Reservation reservation
        WHERE reservation.room.id = :roomId
            AND reservation.status = 'ACTIVE'
            AND :startTime < reservation.endTime
            AND :endTime > reservation.startTime
        """
    )
    fun existsActiveReservationOverlap(
        @Param("roomId") roomId: Long,
        @Param("startTime") startTime: LocalDateTime,
        @Param("endTime") endTime: LocalDateTime
    ): Boolean
}
