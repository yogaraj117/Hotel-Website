package com.grandstay;

import com.grandstay.dto.BookingRequest;
import com.grandstay.exception.BookingConflictException;
import com.grandstay.exception.InvalidBookingException;
import com.grandstay.model.Booking;
import com.grandstay.model.Room;
import com.grandstay.model.RoomType;
import com.grandstay.repository.BookingRepository;
import com.grandstay.repository.RoomRepository;
import com.grandstay.service.BookingService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    private static final Long ROOM_ID = 1L;

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private BookingRepository bookingRepository;

    @InjectMocks
    private BookingService bookingService;

    private final Room room = new Room("201", RoomType.DOUBLE, new BigDecimal("3000"), 2, "Test room");

    @Test
    void book_calculatesTotalForAllNights() {
        when(roomRepository.findById(ROOM_ID)).thenReturn(Optional.of(room));
        when(bookingRepository.existsOverlapping(any(), any(), any())).thenReturn(false);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        Booking booking = bookingService.book(ROOM_ID, request(1, 3));

        assertEquals(new BigDecimal("6000"), booking.getTotalPrice());
    }

    @Test
    void book_throwsConflict_whenDatesOverlap() {
        when(roomRepository.findById(ROOM_ID)).thenReturn(Optional.of(room));
        when(bookingRepository.existsOverlapping(any(), any(), any())).thenReturn(true);

        assertThrows(BookingConflictException.class, () -> bookingService.book(ROOM_ID, request(1, 3)));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void book_throwsInvalid_whenCheckOutNotAfterCheckIn() {
        assertThrows(InvalidBookingException.class, () -> bookingService.book(ROOM_ID, request(3, 3)));
    }

    private BookingRequest request(int checkInInDays, int checkOutInDays) {
        BookingRequest request = new BookingRequest();
        request.setGuestName("Test Guest");
        request.setGuestEmail("guest@example.com");
        request.setCheckIn(LocalDate.now().plusDays(checkInInDays));
        request.setCheckOut(LocalDate.now().plusDays(checkOutInDays));
        return request;
    }
}
