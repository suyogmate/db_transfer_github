package db_transfer.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import db_transfer.model.DbConnection;


public interface DbConnectionRepository extends JpaRepository<DbConnection, Long> {
}