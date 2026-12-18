package se.yrgo.theater.controllers

import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PostMapping
import se.yrgo.theater.data.SeatRepository
import se.yrgo.theater.domain.Seat
import se.yrgo.theater.services.BookingService
import se.yrgo.theater.utils.CheckAvailabilityBackingBean
import se.yrgo.theater.services.TheaterService

@Controller
class MainController(
    private val theaterService: TheaterService,
    private val bookingService: BookingService,
    private val seatRepository: SeatRepository
) {
    @GetMapping("/helloworld")
    fun helloWorld(model: Model): String {
        model.addAttribute("message", "Hello from Kotlin!")
        return ("helloworld")
    }

    @GetMapping
    fun homePage(model: Model): String {
        model.addAttribute(
            "bean",
            CheckAvailabilityBackingBean()
        )

        return "seatBooking"
    }

    @PostMapping("/checkAvailability")
    fun checkAvailability(@ModelAttribute("bean") bean: CheckAvailabilityBackingBean, model: Model): String {
        val seat = theaterService.find(bean.selectedSeatNum, bean.selectedSeatRow)

        bean.result = seat?.let {
            if (bookingService.isSeatFree(it)) "Available" else "Unavailable"
        } ?: "Invalid row or seat number."

        return "seatBooking"
    }

    @GetMapping("/bootstrap")
    fun createInitialData(model: Model): String {
        val allSeats = theaterService.seats
        seatRepository.saveAll(allSeats)

        return homePage(model)
    }

}