package db_transfer.util;


import com.zaxxer.hikari.HikariDataSource;

import db_transfer.model.DbConnection;

import javax.sql.DataSource;

public class DataSourceFactory {

    public static DataSource create(DbConnection c) {
        HikariDataSource ds = new HikariDataSource();
        ds.setUsername(c.getUsername());
        ds.setPassword(c.getPassword());

        if ("POSTGRES".equalsIgnoreCase(c.getDbType())) {
            ds.setJdbcUrl("jdbc:postgresql://" + c.getHost() + ":" + c.getPort() + "/" + c.getDatabaseName());
            ds.setDriverClassName("org.postgresql.Driver");
        } else {
            ds.setJdbcUrl("jdbc:oracle:thin:@" + c.getHost() + ":" + c.getPort() + "/" + c.getDatabaseName());
            ds.setDriverClassName("oracle.jdbc.OracleDriver");
        }
        return ds;
    }
}