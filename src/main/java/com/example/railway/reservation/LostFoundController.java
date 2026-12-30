package com.example.railway.reservation;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
public class LostFoundController {

    @Autowired
    private LostFoundRepository lostFoundRepository;

    @GetMapping("/lost-found")
    public String showLostFound(Model model) {

        List<LostFound> reports = lostFoundRepository.findAll();

        model.addAttribute("reports", reports);
        model.addAttribute("newReport", new LostFound());

        return "lost-found";
    }

    @PostMapping("/lost-found/report")
    public String submitReport(
            @ModelAttribute("newReport") LostFound report) {

        report.setReportDate(LocalDate.now());
        report.setStatus("REPORTED");

        lostFoundRepository.save(report);

        return "redirect:/lost-found";
    }
}