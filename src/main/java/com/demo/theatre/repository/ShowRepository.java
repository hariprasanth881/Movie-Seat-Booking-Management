package com.demo.theatre.repository;

import com.demo.theatre.model.Show;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class ShowRepository {

    private static final String SELECT = """
            SELECT s.id, s.movie_title, s.show_time, s.price,
                   (SELECT COUNT(*) FROM seats st WHERE st.show_id = s.id AND st.booking_id IS NULL) AS available_seats
            FROM shows s
            """;

    private static final RowMapper<Show> MAPPER = (rs, rowNum) -> new Show(
            rs.getLong("id"),
            rs.getString("movie_title"),
            rs.getObject("show_time", LocalDateTime.class),
            rs.getBigDecimal("price"),
            rs.getInt("available_seats"));

    private final JdbcTemplate jdbc;

    public ShowRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Show> findAll() {
        return jdbc.query(SELECT + " ORDER BY s.show_time", MAPPER);
    }

    public Optional<Show> findById(long id) {
        return jdbc.query(SELECT + " WHERE s.id = ?", MAPPER, id).stream().findFirst();
    }

    public long count() {
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM shows", Long.class);
        return count == null ? 0 : count;
    }

    public long insert(String movieTitle, LocalDateTime showTime, BigDecimal price) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO shows (movie_title, show_time, price) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, movieTitle);
            ps.setObject(2, showTime);
            ps.setBigDecimal(3, price);
            return ps;
        }, keys);
        return Objects.requireNonNull(keys.getKey()).longValue();
    }
}
