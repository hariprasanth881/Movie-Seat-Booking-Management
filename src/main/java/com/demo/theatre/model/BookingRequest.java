package com.demo.theatre.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record BookingRequest(
        @NotNull Long showId,
        @NotBlank @Size(max = 80) String customerName,
        @NotBlank @Email String customerEmail,
        @NotEmpty List<Long> seatIds) {
}
