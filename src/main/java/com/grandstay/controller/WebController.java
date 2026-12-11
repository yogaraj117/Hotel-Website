package com.grandstay.controller;

import com.grandstay.dto.BookingRequest;
import com.grandstay.exception.BookingConflictException;
import com.grandstay.exception.InvalidBookingException;
import com.grandstay.model.Booking;
import com.grandstay.service.BookingService;
import com.grandstay.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

/** Server-rendered pages (Thymeleaf). */
@Controller
public class WebController {

    private final RoomService roomService;
    private final BookingService bookingService;

    public WebController(RoomService roomService, BookingService bookingService) {
        this.roomService = roomService;
        this.bookingService = bookingService;
    }

    @GetMapping("/")
    public String home(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
                       Model model) {
        model.addAttribute("rooms", roomService.search(checkIn, checkOut));
        model.addAttribute("checkIn", checkIn);
        model.addAttribute("checkOut", checkOut);
        return "index";
    }

    @GetMapping("/rooms/{id}")
    public String roomDetails(@PathVariable Long id,
                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
                              Model model) {
        BookingRequest form = new BookingRequest();
        form.setCheckIn(checkIn);
        form.setCheckOut(checkOut);

        model.addAttribute("room", roomService.getById(id));
        model.addAttribute("booking", form);
        return "room";
    }

    @PostMapping("/rooms/{id}/book")
    public String book(@PathVariable Long id,
                       @Valid @ModelAttribute("booking") BookingRequest request,
                       BindingResult result,
                       Model model) {
        if (!result.hasErrors()) {
            try {
                Booking booking = bookingService.book(id, request);
                return "redirect:/bookings/" + booking.getId();
            } catch (BookingConflictException | InvalidBookingException ex) {
                result.reject("booking.failed", ex.getMessage());
            }
        }
        model.addAttribute("room", roomService.getById(id));
        return "room";
    }

    @GetMapping("/bookings/{id}")
    public String confirmation(@PathVariable Long id, Model model) {
        model.addAttribute("booking", bookingService.getById(id));
        return "confirmation";
    }
}
