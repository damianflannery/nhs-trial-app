package com.nhstrial.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.nhstrial.dao.DaoException;
import com.nhstrial.dao.PersonDao;
import com.nhstrial.model.Person;
import java.sql.Connection;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Integration test for PersonDao using a real PostgreSQL instance via TestContainers. Flyway
 * migrations are applied before each test to ensure a clean schema.
 */
@Testcontainers
class PersonDaoIT {

  @Container
  static PostgreSQLContainer<?> postgres =
      new PostgreSQLContainer<>("postgres:16-alpine")
          .withDatabaseName("nhstrial_test")
          .withUsername("test")
          .withPassword("test");

  private TestDatabaseHelper dbHelper;
  private PersonDao personDao;

  @BeforeEach
  void setUp() {
    dbHelper = new TestDatabaseHelper(postgres);
    dbHelper.migrateAndReset();
    personDao = new PersonDao(dbHelper.getDataSource());
  }

  @Test
  @DisplayName("insert returns a positive generated id")
  void insert_returnsPositiveId() throws Exception {
    try (Connection conn = dbHelper.getDataSource().getConnection()) {
      conn.setAutoCommit(false);
      int id = personDao.insert(conn, samplePerson("9434765919"));
      conn.commit();
      assertThat(id).isPositive();
    }
  }

  @Test
  @DisplayName("duplicate NHS number causes DaoException")
  void insert_duplicateNhsNumber_throwsDaoException() throws Exception {
    try (Connection conn = dbHelper.getDataSource().getConnection()) {
      conn.setAutoCommit(false);
      personDao.insert(conn, samplePerson("9434765919"));
      conn.commit();
    }

    assertThatThrownBy(
            () -> {
              try (Connection conn = dbHelper.getDataSource().getConnection()) {
                conn.setAutoCommit(false);
                personDao.insert(conn, samplePerson("9434765919"));
                conn.commit();
              }
            })
        .isInstanceOf(DaoException.class);
  }

  @Test
  @DisplayName("two different NHS numbers result in different ids")
  void insert_twoPersons_distinctIds() throws Exception {
    int id1, id2;
    try (Connection conn = dbHelper.getDataSource().getConnection()) {
      conn.setAutoCommit(false);
      id1 = personDao.insert(conn, samplePerson("9434765919"));
      conn.commit();
    }
    try (Connection conn = dbHelper.getDataSource().getConnection()) {
      conn.setAutoCommit(false);
      id2 = personDao.insert(conn, samplePerson("1112223339"));
      conn.commit();
    }
    assertThat(id1).isNotEqualTo(id2);
  }

  // -------------------------------------------------------------------------

  private static Person samplePerson(String nhsNumber) {
    Person p = new Person();
    p.setNhsNumber(nhsNumber);
    p.setFirstName("Test");
    p.setLastName("Person");
    p.setEmail("test+" + nhsNumber + "@example.com");
    p.setDob(LocalDate.of(1980, 1, 1));
    p.setGender("Male");
    return p;
  }
}
