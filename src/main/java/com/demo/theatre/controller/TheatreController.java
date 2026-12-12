package com.demo.theatre.controller;

import com.demo.theatre.model.BookingRequest;
import com.demo.theatre.model.BookingResponse;
import com.demo.theatre.model.Seat;
import com.demo.theatre.model.Show;
import com.demo.theatre.service.TheatreService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TheatreController {

    private final TheatreService service;

    public TheatreController(TheatreService service) {
        this.service = service;
    }

    @GetMapping("/shows")
    public List<Show> shows() {
        return service.listShows();
    }

    @GetMapping("/shows/{showId}/seats")
    public List<Seat> seats(@PathVariable long showId) {
        return service.listSeats(showId);
    }

    @PostMapping("/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse book(@Valid @RequestBody BookingRequest request) {
        return service.book(request);
    }
}
