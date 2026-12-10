package com.mtg.commander.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class DatabaseTableInfoService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * Get detailed information about all tables in the database
     * @return List of table information including name, size in MB, and row count
     */
    public List<TableInfo> getTableInfo() {
        // First get all table names and sizes
        String tableListSql = """
            SELECT 
                t.tablename as table_name,
                pg_size_pretty(pg_total_relation_size(t.schemaname || '.' || t.tablename)) as size_pretty,
                pg_total_relation_size(t.schemaname || '.' || t.tablename) as size_bytes
            FROM 
                pg_tables t
            WHERE 
                t.schemaname = 'public'
            ORDER BY 
                pg_total_relation_size(t.schemaname || '.' || t.tablename) DESC
            """;

        List<TableInfo> tableInfos = jdbcTemplate.query(tableListSql, (rs, rowNum) -> {
            TableInfo info = new TableInfo();
            info.setTableName(rs.getString("table_name"));
            info.setSizePretty(rs.getString("size_pretty"));
            info.setSizeBytes(rs.getLong("size_bytes"));
            
            // Calculate size in MB for display
            double sizeInMB = (double) rs.getLong("size_bytes") / (1024 * 1024);
            info.setSizeMb(Math.round(sizeInMB * 100.0) / 100.0); // Round to 2 decimal places
            
            return info;
        });

        // Now get actual row counts for each table
        for (TableInfo info : tableInfos) {
            String countSql = "SELECT COUNT(*) FROM " + info.getTableName();
            try {
                Long rowCount = jdbcTemplate.queryForObject(countSql, Long.class);
                info.setRowCount(rowCount != null ? rowCount : 0L);
            } catch (Exception e) {
                // If table doesn't exist or can't be counted, set to 0
                info.setRowCount(0L);
            }
        }

        return tableInfos;
    }

    /**
     * Data transfer object for table information
     */
    public static class TableInfo {
        private String tableName;
        private String sizePretty;
        private long sizeBytes;
        private double sizeMb;
        private long rowCount;

        // Getters and setters
        public String getTableName() {
            return tableName;
        }

        public void setTableName(String tableName) {
            this.tableName = tableName;
        }

        public String getSizePretty() {
            return sizePretty;
        }

        public void setSizePretty(String sizePretty) {
            this.sizePretty = sizePretty;
        }

        public long getSizeBytes() {
            return sizeBytes;
        }

        public void setSizeBytes(long sizeBytes) {
            this.sizeBytes = sizeBytes;
        }

        public double getSizeMb() {
            return sizeMb;
        }

        public void setSizeMb(double sizeMb) {
            this.sizeMb = sizeMb;
        }

        public long getRowCount() {
            return rowCount;
        }

        public void setRowCount(long rowCount) {
            this.rowCount = rowCount;
        }
    }
}