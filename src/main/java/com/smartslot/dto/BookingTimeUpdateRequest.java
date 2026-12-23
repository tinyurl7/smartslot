package com.smartslot.dto;

import java.time.LocalDateTime;

public class BookingTimeUpdateRequest {

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    public BookingTimeUpdateRequest() {
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
}