
package com.smartslot.service;

import com.smartslot.dto.BookingRequest;
import com.smartslot.dto.BookingResponse;
import com.smartslot.entity.Booking;
import com.smartslot.entity.BookingStatus;
import com.smartslot.entity.Resource;
import com.smartslot.entity.User;
import com.smartslot.exception.BookingNotFoundException;
import com.smartslot.exception.ResourceNotFoundException;
import com.smartslot.exception.UserNotFoundException;
import com.smartslot.repository.BookingRepository;
import com.smartslot.repository.ResourceRepository;
import com.smartslot.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;


@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final ResourceRepository resourceRepository;

    private static final Logger logger =
            LoggerFactory.getLogger(BookingService.class);

    public BookingService(
            BookingRepository bookingRepository,
            UserRepository userRepository,
            ResourceRepository resourceRepository) {

        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.resourceRepository = resourceRepository;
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

    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public BookingResponse getBookingById(Long bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new BookingNotFoundException(
                                "Booking not found with id: " + bookingId
                        ));

        return mapToResponse(booking);
    }

    public BookingResponse createBooking(BookingRequest request) {

        logger.info("Booking creation requested");
        LocalDateTime startTime = request.getStartTime();
        LocalDateTime endTime = request.getEndTime();

        if (startTime == null || endTime == null ||
                !startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("Invalid booking time");
        }

        User customer = userRepository.findById(request.getCustomerId())
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "Customer not found with id: " + request.getCustomerId()
                        ));

        Resource resource = resourceRepository.findById(request.getResourceId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Resource not found with id: " + request.getResourceId()
                        ));

        if (!resource.isActive()) {
            throw new IllegalStateException("Resource is not active");
        }

        boolean hasOverlap = bookingRepository
                .existsByResource_IdAndStatusInAndStartTimeBeforeAndEndTimeAfter(
                        resource.getId(),
                        List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED),
                        endTime,
                        startTime
                );

        if (hasOverlap) {
            logger.warn(
                    "Booking rejected: Resource ID {} already has a booking in the requested time slot",
                    request.getResourceId()
            );

            throw new IllegalStateException(
                    "Requested time slot is already booked"
            );
        }

        Booking booking = new Booking();

        booking.setCustomer(customer);
        booking.setResource(resource);
        booking.setStartTime(startTime);
        booking.setEndTime(endTime);

        // The server decides the initial booking status.
        booking.setStatus(BookingStatus.PENDING);

        Booking savedBooking = bookingRepository.save(booking);

        logger.info("Booking created successfully with ID: {}",
                savedBooking.getId());

        return mapToResponse(savedBooking);
    }

    public BookingResponse cancelBooking(Long bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new BookingNotFoundException(
                                "Booking not found with id: " + bookingId
                        ));

        if (booking.getStatus() == BookingStatus.CANCELLED ||
                booking.getStatus() == BookingStatus.COMPLETED) {
            throw new IllegalStateException(
                    "Booking cannot be cancelled in its current status"
            );
        }

        booking.setStatus(BookingStatus.CANCELLED);

        Booking savedBooking = bookingRepository.save(booking);

        logger.info("Booking cancelled successfully. Booking ID: {}",
                savedBooking.getId());

        return mapToResponse(savedBooking);
    }

    public BookingResponse updateBookingTimeSlot(
            Long bookingId,
            LocalDateTime newStartTime,
            LocalDateTime newEndTime) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new BookingNotFoundException(
                                "Booking not found with id: " + bookingId
                        ));

        if (booking.getStatus() != BookingStatus.PENDING &&
                booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalStateException(
                    "Booking time cannot be updated in its current status"
            );
        }

        if (newStartTime == null || newEndTime == null ||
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
            logger.warn(
                    "Booking time update rejected. Booking ID: {}",
                    bookingId
            );
            throw new IllegalStateException(
                    "Requested time slot is already booked"
            );
        }

        booking.setStartTime(newStartTime);
        booking.setEndTime(newEndTime);

        Booking savedBooking = bookingRepository.save(booking);

        logger.info("Booking time updated successfully. Booking ID: {}",
                savedBooking.getId());

        return mapToResponse(savedBooking);
    }
}