package com.company.checkin;

import javax.sql.DataSource;
import java.sql.*;
import java.util.List;
import java.util.ArrayList;

public class ServerRoomCheckDao {
    private final DataSource ds;

    public ServerRoomCheckDao(DataSource ds) {
        this.ds = ds;
    }

    public void insertCheck(String employeeName, java.sql.Timestamp checkTime,
            boolean serverOk, int airCondition, boolean approved) throws SQLException {
        try (Connection c = ds.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO server_room_checks (employee_name, check_time, server_ok, air_condition_value, approved) "
                                +
                                "VALUES (?, ?, ?, ?, ?)")) {
            ps.setString(1, employeeName);
            ps.setTimestamp(2, checkTime);
            ps.setBoolean(3, serverOk);
            ps.setInt(4, airCondition);
            ps.setBoolean(5, approved);
            ps.executeUpdate();
        }
    }

    public record ServerRoomCheckRecord(
            long id,
            String employeeName,
            java.util.Date checkTime,
            boolean serverOk,
            int airConditionValue,
            boolean approved) {
    }

    public List<ServerRoomCheckRecord> listRecent(int limit) throws SQLException {
        List<ServerRoomCheckRecord> records = new ArrayList<>();
        try (Connection c = ds.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "SELECT id, employee_name, check_time, server_ok, air_condition_value, approved " +
                                "FROM server_room_checks ORDER BY check_time DESC LIMIT ?")) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    records.add(new ServerRoomCheckRecord(
                            rs.getLong("id"),
                            rs.getString("employee_name"),
                            rs.getTimestamp("check_time"),
                            rs.getBoolean("server_ok"),
                            rs.getInt("air_condition_value"),
                            rs.getBoolean("approved")));
                }
            }
        }
        return records;
    }
}
