package com.smartslot.repository;

import com.smartslot.entity.Booking;
import com.smartslot.entity.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.Collection;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    boolean existsByResource_IdAndStatusInAndStartTimeBeforeAndEndTimeAfter(
            Long resourceId,
            Collection<BookingStatus> statuses,
            LocalDateTime newEndTime,
            LocalDateTime newStartTime
    );
    boolean existsByResource_IdAndStatusInAndStartTimeBeforeAndEndTimeAfterAndIdNot(
            Long resourceId,
            Collection<BookingStatus> statuses,
            LocalDateTime newEndTime,
            LocalDateTime newStartTime,
            Long bookingId
    );

}