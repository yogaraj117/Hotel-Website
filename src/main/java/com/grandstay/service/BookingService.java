package com.grandstay.service;

import com.grandstay.dto.BookingRequest;
import com.grandstay.exception.BookingConflictException;
import com.grandstay.exception.InvalidBookingException;
import com.grandstay.exception.ResourceNotFoundException;
import com.grandstay.model.Booking;
import com.grandstay.model.Room;
import com.grandstay.repository.BookingRepository;
import com.grandstay.repository.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;

@Service
public class BookingService {

    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;

    public BookingService(RoomRepository roomRepository, BookingRepository bookingRepository) {
        this.roomRepository = roomRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional
    public Booking book(Long roomId, BookingRequest request) {
        if (!request.getCheckOut().isAfter(request.getCheckIn())) {
            throw new InvalidBookingException("Check-out must be after check-in");
        }

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room", roomId));

        if (bookingRepository.existsOverlapping(roomId, request.getCheckIn(), request.getCheckOut())) {
            throw new BookingConflictException("Room " + room.getRoomNumber() + " is not available for the selected dates");
        }

        long nights = ChronoUnit.DAYS.between(request.getCheckIn(), request.getCheckOut());
        BigDecimal total = room.getPricePerNight().multiply(BigDecimal.valueOf(nights));

        Booking booking = new Booking(room, request.getGuestName(), request.getGuestEmail(),
                request.getCheckIn(), request.getCheckOut(), total);
        return bookingRepository.save(booking);
    }

    @Transactional(readOnly = true)
    public Booking getById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", id));
    }

    @Transactional
    public void cancel(Long id) {
        getById(id).cancel();
    }
}
