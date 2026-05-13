package com.nhstrial.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;

/** JDBC DAO for dashboard summary queries. */
public class DashboardDao {

  private final DataSource dataSource;

  public DashboardDao(DataSource dataSource) {
    this.dataSource = dataSource;
  }

  public int getTotalSubmissions() {
    try (Connection conn = dataSource.getConnection();
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM medical")) {
      if (rs.next()) return rs.getInt(1);
      return 0;
    } catch (SQLException e) {
      throw new DaoException("Failed to count submissions", e);
    }
  }

  public List<Map<String, Object>> getBloodPressureData() {
    String sql =
        "SELECT m.bp_systolic, m.bp_diastolic, p.gender, m.treatment, m.side_effects,"
            + " EXTRACT(YEAR FROM AGE(p.dob)) AS age_in_years"
            + " FROM medical m JOIN person p ON m.person_id = p.id";

    List<Map<String, Object>> bpData = new ArrayList<>();
    try (Connection conn = dataSource.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        Map<String, Object> point = new HashMap<>();
        point.put("x", rs.getInt("bp_systolic"));
        point.put("y", rs.getInt("bp_diastolic"));
        point.put("gender", rs.getString("gender"));
        point.put("treatment", rs.getString("treatment"));
        point.put("sideEffects", rs.getString("side_effects"));
        point.put("age", rs.getInt("age_in_years"));
        bpData.add(point);
      }
    } catch (SQLException e) {
      throw new DaoException("Failed to load blood pressure data", e);
    }
    return bpData;
  }
}
