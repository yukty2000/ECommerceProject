package com.interviewprep.ecom_project_be.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

@Component
@Slf4j
public class H2FulltextInitializer implements ApplicationRunner {
    
    private final DataSource dataSource;
    
    public H2FulltextInitializer(DataSource dataSource) {
        this.dataSource = dataSource;
    }
    
    @Override
    public void run(ApplicationArguments args) throws Exception {
        initializeFulltext();
    }
    
    private void initializeFulltext() {
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            
            try {
                // First, try to initialize using Java reflection
                Class<?> fullTextClass = Class.forName("org.h2.fulltext.FullText");
                java.lang.reflect.Method initMethod = fullTextClass.getMethod("init", Connection.class);
                Object result = initMethod.invoke(null, conn);
                log.info("✓ FullText.init() returned: {}", result);
                
                // Create the index with explicit specification
                stmt.execute("CREATE FULLTEXT INDEX IDX_PRODUCT_FT ON public.product(id, name, description, brand, category)");
                log.info("✓ FULLTEXT index created successfully");
                
            } catch (ClassNotFoundException | NoSuchMethodException e) {
                log.warn("Java API not available, trying SQL-based initialization...");
                try {
                    stmt.execute("CALL \"org.h2.fulltext.FullText\".INIT()");
                    log.info("✓ SQL INIT() executed");
                    stmt.execute("CREATE FULLTEXT INDEX IF NOT EXISTS IDX_PRODUCT_FT ON product(name, description, brand, category)");
                    log.info("✓ FULLTEXT index created via SQL");
                } catch (SQLException sqle) {
                    log.error("SQL initialization also failed: {}", sqle.getMessage());
                }
            } catch (Exception e) {
                log.error("Unexpected error during FULLTEXT initialization", e);
            }
            
        } catch (Exception e) {
            log.error("⚠ Connection error during FULLTEXT initialization: {}", e.getMessage());
        }
    }
}
