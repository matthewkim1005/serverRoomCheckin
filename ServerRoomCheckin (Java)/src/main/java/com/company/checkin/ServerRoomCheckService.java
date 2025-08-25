package com.company.checkin;

import java.sql.Timestamp;
import java.util.List;
import com.company.checkin.ServerRoomCheckDao.ServerRoomCheckRecord;

public class ServerRoomCheckService {
    private final ServerRoomCheckDao dao;

    public ServerRoomCheckService(ServerRoomCheckDao dao) {
        this.dao = dao;
    }

    public List<ServerRoomCheckRecord> listRecent(int limit) throws Exception {
        return dao.listRecent(limit);
    }

    public String handleCheck(String employeeName, java.time.LocalDateTime when,
            boolean serverOk, int airCondition, boolean approved) {
        if (employeeName == null || employeeName.isBlank()) {
            return "Please enter your name.";
        }
        if (airCondition < 0) {
            return "Air condition value must be >= 0.";
        }
        try {
            dao.insertCheck(employeeName.trim(), Timestamp.valueOf(when), serverOk, airCondition, approved);
            return "Server room check recorded.";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }
}
