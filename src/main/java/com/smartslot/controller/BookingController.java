package com.smartslot.controller;

import com.smartslot.dto.BookingRequest;
import com.smartslot.dto.BookingResponse;
import com.smartslot.dto.BookingTimeUpdateRequest;
import com.smartslot.service.BookingService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // Create a new booking
    @PostMapping
    public BookingResponse createBooking(@RequestBody BookingRequest request) {
        return bookingService.createBooking(request);
    }

    // Get all bookings
    @GetMapping
    public List<BookingResponse> getAllBookings() {
        return bookingService.getAllBookings();
    }

    // Get booking by ID
    @GetMapping("/{id}")
    public BookingResponse getBookingById(@PathVariable Long id) {
        return bookingService.getBookingById(id)
                .orElseThrow();
    }

    // Cancel a booking
    @PutMapping("/{id}/cancel")
    public BookingResponse cancelBooking(@PathVariable Long id) {
        return bookingService.cancelBooking(id);
    }

    @PatchMapping("/{id}/time")
    public BookingResponse updateBookingTimeSlot(
            @PathVariable Long id,
            @RequestBody BookingTimeUpdateRequest request) {

        return bookingService.updateBookingTimeSlot(
                id,
                request.getStartTime(),
                request.getEndTime()
        );
    }
}