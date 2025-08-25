package com.company.checkin;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.IOException;
import java.util.Properties;
import javax.sql.DataSource;

public final class Db {
  private static HikariDataSource ds;

  public static DataSource get() {
    if (ds == null) {
      try {
        Properties p = new Properties();
        p.load(Db.class.getResourceAsStream("/application.properties"));

        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(getEnvOrDefault("DB_URL", p.getProperty("db.url")));
        cfg.setUsername(getEnvOrDefault("DB_USER", p.getProperty("db.user")));
        cfg.setPassword(getEnvOrDefault("DB_PASSWORD", p.getProperty("db.password")));
        cfg.setMaximumPoolSize(Integer.parseInt(p.getProperty("db.pool.max", "5")));
        cfg.setAutoCommit(true);
        ds = new HikariDataSource(cfg);
      } catch (IOException e) {
        throw new RuntimeException("Failed to load DB config", e);
      }
    }
    return ds;
  }

  private static String getEnvOrDefault(String key, String def) {
    String v = System.getenv(key);
    return (v == null || v.isBlank()) ? def : v;
  }
}
