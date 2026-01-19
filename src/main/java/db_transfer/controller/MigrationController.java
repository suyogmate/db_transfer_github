package db_transfer.controller;

import java.io.PrintWriter;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import db_transfer.model.MigrationLog;
import db_transfer.model.MigrationRequest;
import db_transfer.repository.DbConnectionRepository;
import db_transfer.repository.MigrationLogRepository;
import db_transfer.service.MigrationService;
import jakarta.servlet.http.HttpServletResponse;


@Controller
@RequestMapping("/migration")
public class MigrationController {
   
	
    private final MigrationService migrationService;
    private final DbConnectionRepository connectionRepository;
   private MigrationLogRepository logRepository;
    
    public MigrationController(MigrationService migrationService,
                               DbConnectionRepository connectionRepository) {
        this.migrationService = migrationService;
        this.connectionRepository = connectionRepository;
    }

    @GetMapping
    public String page(Model model) {
        model.addAttribute("connections", connectionRepository.findAll());
        return "migration";
    }
    
    @GetMapping("/tables/{sourceId}")
    @ResponseBody
    public List<String> getTables(@PathVariable Long sourceId,
                                  @RequestParam(required = false) String schema) {
        return migrationService.getSourceTables(sourceId, schema);
    }




    @PostMapping("/start")
    @ResponseBody
    public String start(@RequestBody MigrationRequest request) {
        migrationService.startMigration(request);
        return "STARTED";
    }

    
    @GetMapping("/logs/export/csv")
    public void exportCsv(HttpServletResponse response) throws Exception {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=logs.csv");

        PrintWriter writer = response.getWriter();
        writer.println("Table,Rows,Status,Time");

        for (MigrationLog log : logRepository.findAll()) {
            writer.println(
                log.getTableName() + "," +
                log.getRowsMigrated() + "," +
                log.getStatus() + "," +
                log.getLogTime()
            );
        }
    }
    
    @GetMapping("/resume/{jobId}")
    public String resume(@PathVariable String jobId) {
        migrationService.resumeJob(jobId);
        return "redirect:/logs";
    }

    @GetMapping("/logs/{jobId}")
    public List<MigrationLog> logs(@PathVariable String jobId) {
        return migrationService.getLogsByJob(jobId);
    }
    
    @PostMapping("/jobs/{id}/cancel")
    public ResponseEntity<Void> cancel(@PathVariable Long id) {
        migrationService.cancelMigration(id);
        return ResponseEntity.ok().build();
    }

}