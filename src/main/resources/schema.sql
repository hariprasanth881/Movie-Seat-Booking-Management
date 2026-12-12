CREATE TABLE IF NOT EXISTS shows (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    movie_title VARCHAR(120)  NOT NULL,
    show_time   DATETIME      NOT NULL,
    price       DECIMAL(8, 2) NOT NULL
);

CREATE TABLE IF NOT EXISTS bookings (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    show_id        BIGINT         NOT NULL,
    customer_name  VARCHAR(80)    NOT NULL,
    customer_email VARCHAR(120)   NOT NULL,
    total_amount   DECIMAL(10, 2) NOT NULL,
    booked_at      DATETIME       NOT NULL,
    CONSTRAINT fk_booking_show FOREIGN KEY (show_id) REFERENCES shows (id)
);

-- One row per physical seat of a show. booking_id stays NULL until the seat is sold.
CREATE TABLE IF NOT EXISTS seats (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    show_id     BIGINT  NOT NULL,
    row_label   CHAR(1) NOT NULL,
    seat_number INT     NOT NULL,
    booking_id  BIGINT  NULL,
    UNIQUE KEY uq_seat (show_id, row_label, seat_number),
    CONSTRAINT fk_seat_show    FOREIGN KEY (show_id)    REFERENCES shows (id),
    CONSTRAINT fk_seat_booking FOREIGN KEY (booking_id) REFERENCES bookings (id)
);
