package com.hospital.ehrbase.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

/**
 * Configuration for EHRBase PostgreSQL DataSource
 * This provides direct access to EHRBase database for queries
 * 
 * @author Ulises BGZ
 */
@Configuration
public class EhrbaseDatabaseConfig {

    /**
     * DataSource for EHRBase PostgreSQL
     * Configured to connect to EHRBase database on port 5434
     */
    @Bean(name = "ehrbaseDataSource")
    public DataSource ehrbaseDataSource() {
        return DataSourceBuilder.create()
                .driverClassName("org.postgresql.Driver")
                .url("jdbc:postgresql://localhost:5434/ehrbase")
                .username("ehrbase")
                .password("ehrbase")
                .build();
    }

    /**
     * JdbcTemplate for EHRBase database queries
     * Injected into EhrService for direct database access
     */
    @Bean(name = "ehrbaseJdbcTemplate")
    public JdbcTemplate ehrbaseJdbcTemplate(@Qualifier("ehrbaseDataSource") DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }
}
