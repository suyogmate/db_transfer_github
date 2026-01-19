package db_transfer.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import db_transfer.repository.MigrationLogRepository;


@Controller
public class LogController {

    private final MigrationLogRepository logRepository;

    public LogController(MigrationLogRepository logRepository) {
        this.logRepository = logRepository;
    }

    @GetMapping("/logs")
    public String logsByStatus(
            @RequestParam(required = false) String status,
            Model model) {

        if (status != null && !status.isBlank()) {
            model.addAttribute(
                "logs",
                logRepository.findByStatus(status)   // returns LIST
            );
        } else {
            model.addAttribute(
                "logs",
                logRepository.findAll()
            );
        }

        model.addAttribute("status", status);
        return "logs";
    }

}