package db_transfer.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import db_transfer.service.ChartService;
import db_transfer.service.MigrationService;


@Controller
public class DashboardController {

    private final MigrationService migrationService;
    private final ChartService chartService;

    public DashboardController(MigrationService migrationService, ChartService chartService) {
        this.migrationService = migrationService;
        this.chartService = chartService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("totalJobs", migrationService.countJobs());
        model.addAttribute("runningJobs", migrationService.countRunningJobs());
        model.addAttribute("failedJobs", migrationService.countFailedJobs());
        model.addAttribute("totalRows", migrationService.totalRowsMigrated());
        model.addAttribute("chartData", chartService.getMigrationStats());
        return "dashboard";
    }
}