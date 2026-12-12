package com.demo.theatre.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Show(long id, String movieTitle, LocalDateTime showTime, BigDecimal price, int availableSeats) {
}
