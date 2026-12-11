package com.grandstay.repository;

import com.grandstay.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Long> {

    /** Rooms with no confirmed booking that overlaps the requested stay. */
    @Query("""
            select r from Room r
            where r.id not in (
                select b.room.id from Booking b
                where b.status = com.grandstay.model.BookingStatus.CONFIRMED
                  and b.checkIn < :checkOut
                  and b.checkOut > :checkIn)
            order by r.pricePerNight
            """)
    List<Room> findAvailable(@Param("checkIn") LocalDate checkIn,
                             @Param("checkOut") LocalDate checkOut);
}
