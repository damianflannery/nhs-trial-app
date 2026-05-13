package com.nhstrial.dao;

import com.nhstrial.model.Medical;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.sql.DataSource;

/** JDBC DAO for the {@code medical} table. */
public class MedicalDao {

  private final DataSource dataSource;

  public MedicalDao(DataSource dataSource) {
    this.dataSource = dataSource;
  }

  /**
   * Inserts a new medical record linked to {@code personId} and returns the generated {@code id}.
   */
  public int insert(Connection connection, Medical medical, int personId) {
    String sql =
        "INSERT INTO medical (person_id, bp_systolic, bp_diastolic, treatment, side_effects) "
            + "VALUES (?, ?, ?, ?, ?) RETURNING id";

    try (PreparedStatement ps = connection.prepareStatement(sql)) {
      ps.setInt(1, personId);
      ps.setShort(2, (short) medical.getBpSystolic());
      ps.setShort(3, (short) medical.getBpDiastolic());
      ps.setString(4, medical.getTreatment());
      ps.setString(5, medical.getSideEffects());

      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return rs.getInt(1);
        }
        throw new DaoException("INSERT medical returned no generated key", null);
      }
    } catch (SQLException e) {
      throw new DaoException("Failed to insert medical record", e);
    }
  }
}
