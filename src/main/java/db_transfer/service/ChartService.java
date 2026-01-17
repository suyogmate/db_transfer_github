package db_transfer.service;


import org.springframework.stereotype.Service;

import db_transfer.repository.MigrationLogRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ChartService {

    private final MigrationLogRepository repository;

    public ChartService(MigrationLogRepository repository) {
        this.repository = repository;
    }

    /**
     * Returns aggregated data for dashboard charts
     * Example:
     * {
     *   labels: ["EMP", "DEPT"],
     *   values: [1200, 40]
     * }
     */
    public Map<String, Object> getMigrationStats() {
        List<Object[]> data = repository.sumRowsByTable();

        Map<String, Object> result = new HashMap<>();
        result.put("labels", data.stream().map(o -> o[0]).toArray());
        result.put("values", data.stream().map(o -> o[1]).toArray());

        return result;
    }
}