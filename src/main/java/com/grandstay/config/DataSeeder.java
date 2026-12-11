package com.grandstay.config;

import com.grandstay.model.Room;
import com.grandstay.model.RoomType;
import com.grandstay.repository.RoomRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;

/** Loads demo rooms into the in-memory database on startup. */
@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedRooms(RoomRepository rooms) {
        return args -> {
            if (rooms.count() > 0) {
                return;
            }
            rooms.saveAll(List.of(
                    new Room("101", RoomType.SINGLE, new BigDecimal("2200"), 1, "Cosy single room with a work desk and city view."),
                    new Room("102", RoomType.SINGLE, new BigDecimal("2400"), 1, "Quiet single room with a garden-facing window."),
                    new Room("201", RoomType.DOUBLE, new BigDecimal("3500"), 2, "Queen bed, rain shower and complimentary breakfast."),
                    new Room("202", RoomType.DOUBLE, new BigDecimal("3800"), 2, "Spacious double room with a private balcony."),
                    new Room("301", RoomType.DELUXE, new BigDecimal("5200"), 3, "Deluxe room with a king bed, lounge corner and minibar."),
                    new Room("302", RoomType.DELUXE, new BigDecimal("5600"), 3, "Corner deluxe room with floor-to-ceiling windows."),
                    new Room("401", RoomType.SUITE, new BigDecimal("8500"), 4, "Two-room suite with a living area and bath tub."),
                    new Room("402", RoomType.SUITE, new BigDecimal("11000"), 5, "Top-floor presidential suite with panoramic views.")
            ));
        };
    }
}
