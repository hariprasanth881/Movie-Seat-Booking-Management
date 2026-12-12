package com.demo.theatre.model;

public record Seat(long id, String rowLabel, int seatNumber, boolean booked) {
}
