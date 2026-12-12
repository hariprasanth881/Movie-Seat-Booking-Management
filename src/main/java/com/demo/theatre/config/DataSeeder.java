package com.demo.theatre.config;

import com.demo.theatre.model.Seat;
import com.demo.theatre.repository.BookingRepository;
import com.demo.theatre.repository.SeatRepository;
import com.demo.theatre.repository.ShowRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/** Inserts a few demo shows (with some seats already sold) the first time the app starts. */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final ShowRepository shows;
    private final SeatRepository seats;
    private final BookingRepository bookings;

    public DataSeeder(ShowRepository shows, SeatRepository seats, BookingRepository bookings) {
        this.shows = shows;
        this.seats = seats;
        this.bookings = bookings;
    }

    @Override
    public void run(String... args) {
        if (shows.count() > 0) {
            return;
        }

        record Seed(String title, LocalDateTime time, String price) {
        }

        LocalDate tomorrow = LocalDate.now().plusDays(1);
        List<Seed> demoShows = List.of(
                new Seed("Midnight Express", tomorrow.atTime(18, 30), "250"),
                new Seed("The Last Orchestra", tomorrow.atTime(21, 0), "300"),
                new Seed("Laugh Out Loud - Comedy Night", tomorrow.plusDays(1).atTime(19, 0), "200"),
                new Seed("Stars Over Chennai", tomorrow.plusDays(2).atTime(18, 0), "350"));

        for (Seed seed : demoShows) {
            BigDecimal price = new BigDecimal(seed.price());
            long showId = shows.insert(seed.title(), seed.time(), price);
            seats.createLayout(showId, 6, 10);   // rows A-F, 10 seats each

            // Pretend some seats were already sold so the seat map looks realistic.
            List<Long> ids = seats.findByShow(showId).stream()
                    .map(Seat::id)
                    .collect(Collectors.toCollection(ArrayList::new));
            Collections.shuffle(ids, new Random(showId));
            List<Long> sold = ids.subList(0, 14);
            long bookingId = bookings.insert(showId, "Demo Guest", "demo@example.com",
                    price.multiply(BigDecimal.valueOf(sold.size())), LocalDateTime.now());
            seats.reserve(showId, bookingId, sold);
        }
        log.info("Seeded {} demo shows", demoShows.size());
    }
}
