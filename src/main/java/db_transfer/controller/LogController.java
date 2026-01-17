package db_transfer.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import db_transfer.repository.MigrationLogRepository;


@Controller
public class LogController {

    private final MigrationLogRepository repository;

    public LogController(MigrationLogRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/logs")
    public String logs(Model model) {
        model.addAttribute("logs", repository.findAllByOrderByLogTimeDesc());
        return "logs";
    }
}