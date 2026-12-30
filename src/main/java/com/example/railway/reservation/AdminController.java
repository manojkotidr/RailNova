package com.example.railway.reservation;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    private final BookingRepository bookingRepository;
    private final TrainRepository trainRepository;
    private final LostFoundRepository lostFoundRepository;

    public AdminController(
            BookingRepository bookingRepository,
            TrainRepository trainRepository,
            LostFoundRepository lostFoundRepository) {

        this.bookingRepository = bookingRepository;
        this.trainRepository = trainRepository;
        this.lostFoundRepository = lostFoundRepository;
    }

    @GetMapping("/admin")
    public String showAdminDashboard(
            Model model, HttpSession session) {

        if (!Boolean.TRUE.equals(
                session.getAttribute("adminLoggedIn"))) {
            return "redirect:/admin-login";
        }

        model.addAttribute("totalBookings",
                bookingRepository.count());

        model.addAttribute("totalTrains",
                trainRepository.count());

        model.addAttribute("totalReports",
                lostFoundRepository.count());

        return "admin-dashboard";
    }
}