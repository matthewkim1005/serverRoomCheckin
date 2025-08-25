package com.company.checkin;

import javax.sql.DataSource;
import java.sql.*;
import java.util.List;
import java.util.ArrayList;

public class CheckInDao {
  private final DataSource ds;

  public CheckInDao(DataSource ds) {
    this.ds = ds;
  }

  public record CheckInRecord(
      long id,
      String employeeName,
      String purpose,
      java.util.Date enteredAt,
      java.util.Date exitedAt) {
  }

  // Start a check-in using server time
  public long checkIn(String employeeName, String purpose) throws SQLException {
    try (Connection c = ds.getConnection();
        PreparedStatement ps = c.prepareStatement(
            "INSERT INTO checkins (employee_name, purpose, entered_at) VALUES (?, ?, NOW(3))",
            Statement.RETURN_GENERATED_KEYS)) {
      ps.setString(1, employeeName.trim());
      ps.setString(2, purpose.trim());
      ps.executeUpdate();
      try (ResultSet rs = ps.getGeneratedKeys()) {
        if (rs.next())
          return rs.getLong(1);
      }
    }
    throw new SQLException("No key generated");
  }

  // Complete the most recent open check-in for a person
  public boolean checkOut(String employeeName) throws SQLException {
    try (Connection c = ds.getConnection();
        PreparedStatement ps = c.prepareStatement(
            "UPDATE checkins SET exited_at = NOW(3) " +
                "WHERE employee_name = ? AND exited_at IS NULL " +
                "ORDER BY entered_at DESC LIMIT 1")) {
      ps.setString(1, employeeName.trim());
      return ps.executeUpdate() == 1;
    }
  }

  // Is there an open check-in?
  public boolean hasOpenCheckIn(String employeeName) throws SQLException {
    try (Connection c = ds.getConnection();
        PreparedStatement ps = c.prepareStatement(
            "SELECT 1 FROM checkins WHERE employee_name=? AND exited_at IS NULL LIMIT 1")) {
      ps.setString(1, employeeName.trim());
      try (ResultSet rs = ps.executeQuery()) {
        return rs.next();
      }
    }
  }

  public List<CheckInRecord> listRecent(int limit) throws SQLException {
    List<CheckInRecord> records = new ArrayList<>();
    try (Connection c = ds.getConnection();
        PreparedStatement ps = c.prepareStatement(
            "SELECT id, employee_name, purpose, entered_at, exited_at " +
                "FROM checkins ORDER BY entered_at DESC LIMIT ?")) {
      ps.setInt(1, limit);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          records.add(new CheckInRecord(
              rs.getLong("id"),
              rs.getString("employee_name"),
              rs.getString("purpose"),
              rs.getTimestamp("entered_at"),
              rs.getTimestamp("exited_at")));
        }
      }
    }
    return records;
  }

}
