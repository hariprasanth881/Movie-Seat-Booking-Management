package com.demo.theatre.service;

import com.demo.theatre.exception.NotFoundException;
import com.demo.theatre.exception.SeatUnavailableException;
import com.demo.theatre.model.BookingRequest;
import com.demo.theatre.model.BookingResponse;
import com.demo.theatre.model.Seat;
import com.demo.theatre.model.Show;
import com.demo.theatre.repository.BookingRepository;
import com.demo.theatre.repository.SeatRepository;
import com.demo.theatre.repository.ShowRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TheatreService {

    static final int MAX_SEATS_PER_BOOKING = 6;

    private final ShowRepository shows;
    private final SeatRepository seats;
    private final BookingRepository bookings;

    public TheatreService(ShowRepository shows, SeatRepository seats, BookingRepository bookings) {
        this.shows = shows;
        this.seats = seats;
        this.bookings = bookings;
    }

    public List<Show> listShows() {
        return shows.findAll();
    }

    public List<Seat> listSeats(long showId) {
        requireShow(showId);
        return seats.findByShow(showId);
    }

    /**
     * Runs in ONE database transaction: if any seat was taken by somebody else in the meantime,
     * the exception below rolls back the booking row as well, so nothing is half-saved.
     */
    @Transactional
    public BookingResponse book(BookingRequest request) {
        Show show = requireShow(request.showId());

        List<Long> seatIds = request.seatIds().stream().distinct().toList();
        if (seatIds.size() > MAX_SEATS_PER_BOOKING) {
            throw new IllegalArgumentException("You can book at most " + MAX_SEATS_PER_BOOKING + " seats at a time");
        }

        BigDecimal total = show.price().multiply(BigDecimal.valueOf(seatIds.size()));
        LocalDateTime now = LocalDateTime.now();
        String name = request.customerName().trim();

        long bookingId = bookings.insert(show.id(), name, request.customerEmail().trim(), total, now);

        if (seats.reserve(show.id(), bookingId, seatIds) != seatIds.size()) {
            throw new SeatUnavailableException("Sorry, one of the seats you picked was just taken. Please choose again.");
        }

        return new BookingResponse(bookingId, show.movieTitle(), show.showTime(), name,
                seats.findLabelsByBooking(bookingId), total, now);
    }

    private Show requireShow(long id) {
        return shows.findById(id).orElseThrow(() -> new NotFoundException("Show " + id + " not found"));
    }
}
