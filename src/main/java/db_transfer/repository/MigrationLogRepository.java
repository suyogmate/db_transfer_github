package db_transfer.repository;

import org.jspecify.annotations.Nullable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import db_transfer.model.MigrationLog;

import java.util.List;

@Repository
public interface MigrationLogRepository extends JpaRepository<MigrationLog, Long> {

    List<MigrationLog> findAllByOrderByLogTimeDesc();

    long countByStatus(String status);

    @Query("select coalesce(sum(m.rowsMigrated), 0) from MigrationLog m")
    long sumRows();

    @Query("select m.tableName, sum(m.rowsMigrated) from MigrationLog m group by m.tableName")
    List<Object[]> sumRowsByTable();

	List<MigrationLog> findByJobIdAndStatus(String jobId, String string);

	List<MigrationLog> findByJobIdOrderByLogTimeDesc(String jobId);


	List<MigrationLog> findByStatus(String status);

}