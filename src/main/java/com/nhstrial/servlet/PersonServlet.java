package com.nhstrial.servlet;

import com.nhstrial.config.DatabaseConfig;
import com.nhstrial.dao.PersonDao;
import com.nhstrial.model.Person;
import com.nhstrial.validation.PersonValidator;
import com.nhstrial.validation.ValidationResult;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.sql.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Handles the person details form (step 1 of 2).
 *
 * <p>On valid POST the person object is stored in the session so the medical step (step 2) can
 * save both records together in a single transaction when the user clicks Finish.
 */
@WebServlet("/person")
public class PersonServlet extends HttpServlet {

  private static final Logger log = LoggerFactory.getLogger(PersonServlet.class);
  static final String SESSION_PERSON = "pendingPerson";

  private final PersonValidator validator = new PersonValidator();
  private PersonDao personDao;

  @Override
  public void init() {
    DataSource ds =
        (DataSource) getServletContext().getAttribute(DatabaseConfig.CTX_DATA_SOURCE);
    personDao = new PersonDao(ds);
  }

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    request.getRequestDispatcher("/WEB-INF/views/person.jsp").forward(request, response);
  }

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {

    Map<String, String> params = extractParams(request);
    Person person = new Person();
    ValidationResult result = validator.validate(params, person);

    if (!result.hasErrors()) {
      if (personDao.existsByNhsNumber(person.getNhsNumber())) {
        result.addError("nhsNumber", "A participant with this NHS number is already registered");
      }
      if (personDao.existsByEmail(person.getEmail())) {
        result.addError("email", "A participant with this email address is already registered");
      }
    }

    if (result.hasErrors()) {
      request.setAttribute("errors", result.getErrors());
      request.setAttribute("fields", params);
      request.getRequestDispatcher("/WEB-INF/views/person.jsp").forward(request, response);
      return;
    }

    HttpSession session = request.getSession();
    session.setAttribute(SESSION_PERSON, person);

    response.sendRedirect(request.getContextPath() + "/medical");
  }

  // -------------------------------------------------------------------------

  private Map<String, String> extractParams(HttpServletRequest request) {
    Map<String, String> params = new HashMap<>();
    for (String key :
        new String[] {
          "nhsNumber", "firstName", "lastName", "email",
          "dobDay", "dobMonth", "dobYear", "gender"
        }) {
      params.put(key, request.getParameter(key));
    }
    return params;
  }
}
