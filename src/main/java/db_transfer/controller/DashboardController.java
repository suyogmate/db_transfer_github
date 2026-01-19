package db_transfer.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import db_transfer.dto.DashboardUpdate;
import db_transfer.model.TableStats;
import db_transfer.repository.MigrationLogRepository;
import db_transfer.service.ChartService;
import db_transfer.service.MigrationService;


@Controller
public class DashboardController {
	
	@Autowired
    private SimpMessagingTemplate messagingTemplate;

    private final MigrationService migrationService;
    private final ChartService chartService;
    private final MigrationLogRepository repo;

    public DashboardController(MigrationService migrationService, ChartService chartService, MigrationLogRepository repo) {
        this.migrationService = migrationService;
        this.chartService = chartService;
		this.repo = repo;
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
    
    @GetMapping("/summary")
    @ResponseBody
    public Map<String, Object> summary() {
        Map<String, Object> map = new HashMap<>();
        map.put("totalRows", repo.sumRows());
        map.put("successCount", repo.countByStatus("SUCCESS"));
        map.put("failedCount", repo.countByStatus("FAILED"));
        return map;
    }
    
    @GetMapping("/tables")
    @ResponseBody
    public List<TableStats> tableStats() {
        return repo.sumRowsByTable()
                   .stream()
                   .map(r -> new TableStats((String) r[0], (Long) r[1]))
                   .toList();
    }
    
    

    
    public void pushDashboardUpdate() {

        DashboardUpdate update = new DashboardUpdate(
            repo.countByStatus("SUCCESS"),
            repo.countByStatus("FAILED")
        );

        messagingTemplate.convertAndSend("/topic/dashboard", update);
    }


}