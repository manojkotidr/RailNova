package com.example.railway.reservation;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AdminAuthController {

    @GetMapping("/admin-login")
    public String showLogin() {
        return "admin-login";
    }

    @PostMapping("/admin-login")
    public String login(
            @RequestParam String username,
            @RequestParam String password,
            HttpSession session,
            Model model) {

        if ("admin".equals(username)
                && "railnova123".equals(password)) {

            session.setAttribute("adminLoggedIn", true);
            return "redirect:/admin";
        }

        model.addAttribute("error", "Invalid username or password");
        return "admin-login";
    }

    @GetMapping("/admin-logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/admin-login";
    }
}