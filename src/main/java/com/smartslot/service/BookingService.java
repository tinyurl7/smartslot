package com.smartslot.service;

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

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public Optional<Booking> getBookingById(Long bookingId) {
        return bookingRepository.findById(bookingId);
    }

    public Booking createBooking(Booking booking, Long customerId, Long resourceId) {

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

        return bookingRepository.save(booking);
    }

    public Booking cancelBooking(Long bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow();

        if (booking.getStatus() != BookingStatus.PENDING &&
                booking.getStatus() != BookingStatus.CONFIRMED) {

            throw new IllegalStateException(
                    "Booking cannot be cancelled"
            );
        }

        booking.setStatus(BookingStatus.CANCELLED);

        return bookingRepository.save(booking);
    }

    public Booking updateBookingTimeSlot(Long bookingId, LocalDateTime newStartTime, LocalDateTime newEndTime) {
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

        return bookingRepository.save(booking);
    }

}