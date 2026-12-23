package com.smartslot.service;

import com.smartslot.dto.BookingRequest;
import com.smartslot.dto.BookingResponse;
import com.smartslot.entity.Booking;
import com.smartslot.entity.BookingStatus;
import com.smartslot.entity.Resource;
import com.smartslot.entity.User;
import com.smartslot.repository.BookingRepository;
import com.smartslot.repository.ResourceRepository;
import com.smartslot.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final ResourceRepository resourceRepository;

    public BookingService(
            BookingRepository bookingRepository,
            UserRepository userRepository,
            ResourceRepository resourceRepository) {

        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.resourceRepository = resourceRepository;
    }

    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public Optional<BookingResponse> getBookingById(Long id) {
        return bookingRepository.findById(id)
                .map(this::mapToResponse);
    }

    public BookingResponse createBooking(BookingRequest request) {

        Long customerId = request.getCustomerId();
        Long resourceId = request.getResourceId();

        Booking booking = new Booking(
                request.getStartTime(),
                request.getEndTime()
        );

        if (booking.getStartTime() == null ||
                booking.getEndTime() == null ||
                !booking.getStartTime().isBefore(booking.getEndTime())) {

            throw new IllegalArgumentException("Invalid booking time");
        }

        User customer = userRepository.findById(customerId)
                .orElseThrow();

        Resource resource = resourceRepository.findById(resourceId)
                .orElseThrow();

        if (!resource.isActive()) {
            throw new IllegalStateException("Resource is not active");
        }

        boolean hasOverlap = bookingRepository
                .existsByResource_IdAndStatusInAndStartTimeBeforeAndEndTimeAfter(
                        resourceId,
                        List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED),
                        booking.getEndTime(),
                        booking.getStartTime()
                );

        if (hasOverlap) {
            throw new IllegalStateException(
                    "Resource is already booked for this time slot"
            );
        }

        booking.setCustomer(customer);
        booking.setResource(resource);
        booking.setStatus(BookingStatus.PENDING);

        Booking savedBooking = bookingRepository.save(booking);

        return mapToResponse(savedBooking);
    }
    public BookingResponse cancelBooking(Long id) {

        Booking booking = bookingRepository.findById(id)
                .orElseThrow();

        if (booking.getStatus() == BookingStatus.CANCELLED ||
                booking.getStatus() == BookingStatus.COMPLETED) {

            throw new IllegalStateException(
                    "Booking cannot be cancelled"
            );
        }

        booking.setStatus(BookingStatus.CANCELLED);

        Booking savedBooking = bookingRepository.save(booking);

        return mapToResponse(savedBooking);
    }

    public BookingResponse updateBookingTimeSlot(
            Long bookingId,
            LocalDateTime newStartTime,
            LocalDateTime newEndTime) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow();

        if (booking.getStatus() != BookingStatus.PENDING &&
                booking.getStatus() != BookingStatus.CONFIRMED) {

            throw new IllegalStateException(
                    "Booking time cannot be updated"
            );
        }

        if (newStartTime == null ||
                newEndTime == null ||
                !newStartTime.isBefore(newEndTime)) {

            throw new IllegalArgumentException("Invalid booking time");
        }

        if (!booking.getResource().isActive()) {
            throw new IllegalStateException("Resource is not active");
        }

        boolean hasOverlap = bookingRepository
                .existsByResource_IdAndStatusInAndStartTimeBeforeAndEndTimeAfterAndIdNot(
                        booking.getResource().getId(),
                        List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED),
                        newEndTime,
                        newStartTime,
                        bookingId
                );

        if (hasOverlap) {
            throw new IllegalStateException(
                    "Requested time slot is already booked"
            );
        }

        booking.setStartTime(newStartTime);
        booking.setEndTime(newEndTime);

        Booking savedBooking = bookingRepository.save(booking);

        return mapToResponse(savedBooking);
    }

    private BookingResponse mapToResponse(Booking booking) {

        BookingResponse response = new BookingResponse();

        response.setId(booking.getId());
        response.setCustomerId(booking.getCustomer().getId());
        response.setResourceId(booking.getResource().getId());
        response.setStartTime(booking.getStartTime());
        response.setEndTime(booking.getEndTime());
        response.setStatus(booking.getStatus());

        return response;
    }

}