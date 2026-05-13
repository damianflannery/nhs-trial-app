package com.nhstrial.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.nhstrial.dao.DaoException;
import com.nhstrial.dao.MedicalDao;
import com.nhstrial.dao.PersonDao;
import com.nhstrial.model.Medical;
import com.nhstrial.model.Person;
import java.sql.Connection;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
class MedicalDaoIT {

  @Container
  static PostgreSQLContainer<?> postgres =
      new PostgreSQLContainer<>("postgres:16-alpine")
          .withDatabaseName("nhstrial_test")
          .withUsername("test")
          .withPassword("test");

  private TestDatabaseHelper dbHelper;
  private PersonDao personDao;
  private MedicalDao medicalDao;
  private int personId;

  @BeforeEach
  void setUp() throws Exception {
    dbHelper = new TestDatabaseHelper(postgres);
    dbHelper.migrateAndReset();
    personDao = new PersonDao(dbHelper.getDataSource());
    medicalDao = new MedicalDao(dbHelper.getDataSource());

    // Every test needs a pre-existing person
    try (Connection conn = dbHelper.getDataSource().getConnection()) {
      conn.setAutoCommit(false);
      personId = personDao.insert(conn, samplePerson());
      conn.commit();
    }
  }

  @Test
  @DisplayName("insert returns a positive generated id")
  void insert_returnsPositiveId() throws Exception {
    try (Connection conn = dbHelper.getDataSource().getConnection()) {
      conn.setAutoCommit(false);
      int id = medicalDao.insert(conn, sampleMedical(120, 80), personId);
      conn.commit();
      assertThat(id).isPositive();
    }
  }

  @Test
  @DisplayName("null side_effects is accepted")
  void insert_nullSideEffects_noError() throws Exception {
    Medical m = sampleMedical(120, 80);
    m.setSideEffects(null);
    try (Connection conn = dbHelper.getDataSource().getConnection()) {
      conn.setAutoCommit(false);
      int id = medicalDao.insert(conn, m, personId);
      conn.commit();
      assertThat(id).isPositive();
    }
  }

  @ParameterizedTest
  @CsvSource({"49, 80", "301, 80", "120, 49", "120, 301"})
  @DisplayName("BP values outside DB CHECK constraints cause DaoException")
  void insert_bpOutOfRange_throwsDaoException(int systolic, int diastolic) {
    assertThatThrownBy(
            () -> {
              try (Connection conn = dbHelper.getDataSource().getConnection()) {
                conn.setAutoCommit(false);
                medicalDao.insert(conn, sampleMedical(systolic, diastolic), personId);
                conn.commit();
              }
            })
        .isInstanceOf(DaoException.class);
  }

  @Test
  @DisplayName("non-existent person_id causes DaoException (FK violation)")
  void insert_unknownPersonId_throwsDaoException() {
    assertThatThrownBy(
            () -> {
              try (Connection conn = dbHelper.getDataSource().getConnection()) {
                conn.setAutoCommit(false);
                medicalDao.insert(conn, sampleMedical(120, 80), 999_999);
                conn.commit();
              }
            })
        .isInstanceOf(DaoException.class);
  }

  // -------------------------------------------------------------------------

  private static Person samplePerson() {
    Person p = new Person();
    p.setNhsNumber("9434765919");
    p.setFirstName("Integration");
    p.setLastName("Test");
    p.setEmail("it@example.com");
    p.setDob(LocalDate.of(1980, 1, 1));
    p.setGender("Male");
    return p;
  }

  private static Medical sampleMedical(int systolic, int diastolic) {
    Medical m = new Medical();
    m.setBpSystolic(systolic);
    m.setBpDiastolic(diastolic);
    m.setTreatment("Drug");
    m.setSideEffects("None");
    return m;
  }
}
