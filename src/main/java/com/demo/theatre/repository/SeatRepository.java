package com.demo.theatre.repository;

import com.demo.theatre.model.Seat;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Repository
public class SeatRepository {

    private static final RowMapper<Seat> MAPPER = (rs, rowNum) -> new Seat(
            rs.getLong("id"),
            rs.getString("row_label"),
            rs.getInt("seat_number"),
            rs.getBoolean("booked"));

    private final JdbcTemplate jdbc;

    public SeatRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Seat> findByShow(long showId) {
        return jdbc.query("""
                SELECT id, row_label, seat_number, (booking_id IS NOT NULL) AS booked
                FROM seats WHERE show_id = ? ORDER BY row_label, seat_number
                """, MAPPER, showId);
    }

    /** Creates rows A, B, C... each with seatsPerRow seats, using one JDBC batch. */
    public void createLayout(long showId, int rows, int seatsPerRow) {
        List<Object[]> batch = new ArrayList<>();
        for (int r = 0; r < rows; r++) {
            String rowLabel = String.valueOf((char) ('A' + r));
            for (int number = 1; number <= seatsPerRow; number++) {
                batch.add(new Object[]{showId, rowLabel, number});
            }
        }
        jdbc.batchUpdate("INSERT INTO seats (show_id, row_label, seat_number) VALUES (?, ?, ?)", batch);
    }

    /**
     * Atomically claims the seats: only rows that are still free (booking_id IS NULL) are updated.
     * The returned count tells the caller whether every requested seat was really obtained.
     */
    public int reserve(long showId, long bookingId, List<Long> seatIds) {
        String placeholders = String.join(",", Collections.nCopies(seatIds.size(), "?"));
        List<Object> args = new ArrayList<>();
        args.add(bookingId);
        args.add(showId);
        args.addAll(seatIds);
        return jdbc.update(
                "UPDATE seats SET booking_id = ? WHERE show_id = ? AND booking_id IS NULL AND id IN (" + placeholders + ")",
                args.toArray());
    }

    public List<String> findLabelsByBooking(long bookingId) {
        return jdbc.queryForList(
                "SELECT CONCAT(row_label, seat_number) FROM seats WHERE booking_id = ? ORDER BY row_label, seat_number",
                String.class, bookingId);
    }
}
