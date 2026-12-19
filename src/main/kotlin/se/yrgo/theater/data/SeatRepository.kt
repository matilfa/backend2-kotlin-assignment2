package se.yrgo.theater.data

import org.springframework.data.jpa.repository.JpaRepository
import se.yrgo.theater.domain.Seat

interface SeatRepository: JpaRepository<Seat, Long> {
    /**
     * For question 4 of `answers.md`
     */
    fun findAllBySeatRow(seatRow: Char): MutableList<Seat>
}