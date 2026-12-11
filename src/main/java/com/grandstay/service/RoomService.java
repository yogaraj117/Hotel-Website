package com.grandstay.service;

import com.grandstay.exception.ResourceNotFoundException;
import com.grandstay.model.Room;
import com.grandstay.repository.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class RoomService {

    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    /** Returns available rooms for the dates, or all rooms when no valid range is given. */
    public List<Room> search(LocalDate checkIn, LocalDate checkOut) {
        boolean validRange = checkIn != null && checkOut != null && checkOut.isAfter(checkIn);
        return validRange ? roomRepository.findAvailable(checkIn, checkOut) : roomRepository.findAll();
    }

    public Room getById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", id));
    }
}
