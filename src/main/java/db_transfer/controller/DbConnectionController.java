package db_transfer.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import db_transfer.model.DbConnection;
import db_transfer.repository.DbConnectionRepository;


@Controller
@RequestMapping("/connections")
public class DbConnectionController {

    private final DbConnectionRepository repository;

    public DbConnectionController(DbConnectionRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("connections", repository.findAll());
        model.addAttribute("connection", new DbConnection());
        return "connections";
    }

    // SAVE or UPDATE
    @PostMapping("/save")
    public String save(@ModelAttribute DbConnection connection) {
        repository.save(connection); // save() handles both insert & update
        return "redirect:/connections";
    }

    // EDIT (load existing record)
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        DbConnection connection = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Connection not found"));

        model.addAttribute("connection", connection);
        model.addAttribute("connections", repository.findAll());
        return "connections";
    }

    // DELETE
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        repository.deleteById(id);
        return "redirect:/connections";
    }
}