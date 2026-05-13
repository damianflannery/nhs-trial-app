package com.nhstrial.dao;

import com.nhstrial.model.Person;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.sql.DataSource;

/** JDBC DAO for the {@code person} table. */
public class PersonDao {

  private final DataSource dataSource;

  public PersonDao(DataSource dataSource) {
    this.dataSource = dataSource;
  }

  public boolean existsByNhsNumber(String nhsNumber) {
    return existsBy("SELECT 1 FROM person WHERE nhs_number = ? LIMIT 1", nhsNumber);
  }

  public boolean existsByEmail(String email) {
    return existsBy("SELECT 1 FROM person WHERE email = ? LIMIT 1", email);
  }

  private boolean existsBy(String sql, String value) {
    try (Connection conn = dataSource.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setString(1, value);
      try (ResultSet rs = ps.executeQuery()) {
        return rs.next();
      }
    } catch (SQLException e) {
      throw new DaoException("Uniqueness check failed", e);
    }
  }

  /**
   * Inserts a new person record and returns the generated {@code id}.
   *
   * <p>NHS number is not logged anywhere in this method.
   */
  public int insert(Connection connection, Person person) {
    String sql =
        "INSERT INTO person (nhs_number, first_name, last_name, email, dob, gender) "
            + "VALUES (?, ?, ?, ?, ?, ?) RETURNING id";

    try (PreparedStatement ps = connection.prepareStatement(sql)) {
      ps.setString(1, person.getNhsNumber()); // PII — not logged
      ps.setString(2, person.getFirstName());
      ps.setString(3, person.getLastName());
      ps.setString(4, person.getEmail());
      ps.setObject(5, person.getDob());
      ps.setString(6, person.getGender());

      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return rs.getInt(1);
        }
        throw new DaoException("INSERT person returned no generated key", null);
      }
    } catch (SQLException e) {
      throw new DaoException("Failed to insert person record", e);
    }
  }
}
