package com.company.checkin;

import java.util.List;
import com.company.checkin.CheckInDao.CheckInRecord;

public class CheckInService {
  private final CheckInDao dao;

  public CheckInService(CheckInDao dao) {
    this.dao = dao;
  }

  public String handleCheckIn(String name, String purpose) throws Exception {
    if (name == null || name.isBlank())
      return "Please enter your name.";
    if (purpose == null || purpose.isBlank())
      return "Please describe what you're doing.";
    if (dao.hasOpenCheckIn(name))
      return "You already have an open check-in. Please check out first.";
    dao.checkIn(name, purpose);
    return "Checked in.";
  }

  public String handleCheckOut(String name) throws Exception {
    if (name == null || name.isBlank())
      return "Please enter your name.";
    if (dao.checkOut(name))
      return "Checked out.";
    return "No open check-in found for that name.";
  }

  public List<CheckInRecord> listRecent(int limit) throws Exception {
    return dao.listRecent(limit);
  }
}
