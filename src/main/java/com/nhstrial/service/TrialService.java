package com.nhstrial.service;

import com.nhstrial.dao.DaoException;
import com.nhstrial.dao.MedicalDao;
import com.nhstrial.dao.PersonDao;
import com.nhstrial.model.Medical;
import com.nhstrial.model.Person;
import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Orchestrates persisting a complete trial enrolment (person + medical) within a single database
 * transaction. Either both records are saved or neither is.
 */
public class TrialService {

  private static final Logger log = LoggerFactory.getLogger(TrialService.class);

  private final DataSource dataSource;
  private final PersonDao personDao;
  private final MedicalDao medicalDao;

  public TrialService(DataSource dataSource) {
    this.dataSource = dataSource;
    this.personDao = new PersonDao(dataSource);
    this.medicalDao = new MedicalDao(dataSource);
  }

  /** Visible for testing – allows injecting mock DAOs. */
  TrialService(DataSource dataSource, PersonDao personDao, MedicalDao medicalDao) {
    this.dataSource = dataSource;
    this.personDao = personDao;
    this.medicalDao = medicalDao;
  }

  /**
   * Saves a person and their medical data in a single transaction.
   *
   * @throws DaoException on any database failure (transaction is rolled back automatically)
   */
  public void saveTrial(Person person, Medical medical) {
    try (Connection connection = dataSource.getConnection()) {
      connection.setAutoCommit(false);
      try {
        int personId = personDao.insert(connection, person);
        log.info("Inserted person record id={}", personId);

        medicalDao.insert(connection, medical, personId);
        log.info("Inserted medical record for personId={}", personId);

        connection.commit();
      } catch (DaoException e) {
        connection.rollback();
        throw e;
      }
    } catch (SQLException e) {
      throw new DaoException("Transaction failed when saving trial enrolment", e);
    }
  }
}
