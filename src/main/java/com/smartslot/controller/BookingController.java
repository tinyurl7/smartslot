
package com.smartslot.controller;

import com.smartslot.dto.BookingRequest;
import com.smartslot.dto.BookingResponse;
import com.smartslot.dto.BookingTimeUpdateRequest;
import com.smartslot.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    public List<BookingResponse> getAllBookings() {
        return bookingService.getAllBookings();
    }

    @GetMapping("/{id}")
    public BookingResponse getBookingById(@PathVariable Long id) {
        return bookingService.getBookingById(id);
    }

    @PostMapping
    public BookingResponse createBooking(
            @Valid @RequestBody BookingRequest request) {

        return bookingService.createBooking(request);
    }

    @PutMapping("/{id}/cancel")
    public BookingResponse cancelBooking(@PathVariable Long id) {
        return bookingService.cancelBooking(id);
    }

    @PatchMapping("/{id}/time")
    public BookingResponse updateBookingTimeSlot(
            @PathVariable Long id,
            @Valid @RequestBody BookingTimeUpdateRequest request) {

        return bookingService.updateBookingTimeSlot(
                id,
                request.getStartTime(),
                request.getEndTime()
        );
    }
}
