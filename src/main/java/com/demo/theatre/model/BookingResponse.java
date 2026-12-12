package com.demo.theatre.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record BookingResponse(long bookingId, String movieTitle, LocalDateTime showTime, String customerName,
                              List<String> seats, BigDecimal totalAmount, LocalDateTime bookedAt) {
}
