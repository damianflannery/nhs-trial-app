package com.nhstrial.servlet;

import com.nhstrial.config.DatabaseConfig;
import com.nhstrial.dao.DaoException;
import com.nhstrial.model.Medical;
import com.nhstrial.model.Person;
import com.nhstrial.service.TrialService;
import com.nhstrial.validation.MedicalValidator;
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
 * Handles the medical data form (step 2 of 2).
 *
 * <p>On valid POST this servlet retrieves the person stored in the session and persists both
 * records together via {@link TrialService}, then redirects to the thank-you page.
 */
@WebServlet("/medical")
public class MedicalServlet extends HttpServlet {

  private static final Logger log = LoggerFactory.getLogger(MedicalServlet.class);

  private final MedicalValidator validator = new MedicalValidator();
  private TrialService trialService;

  @Override
  public void init() {
    DataSource ds =
        (DataSource) getServletContext().getAttribute(DatabaseConfig.CTX_DATA_SOURCE);
    trialService = new TrialService(ds);
  }

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    if (getPendingPerson(request) == null) {
      response.sendRedirect(request.getContextPath() + "/person");
      return;
    }
    request.getRequestDispatcher("/WEB-INF/views/medical.jsp").forward(request, response);
  }

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {

    Person person = getPendingPerson(request);
    if (person == null) {
      response.sendRedirect(request.getContextPath() + "/person");
      return;
    }

    Map<String, String> params = extractParams(request);
    Medical medical = new Medical();
    ValidationResult result = validator.validate(params, medical);

    if (result.hasErrors()) {
      request.setAttribute("errors", result.getErrors());
      request.setAttribute("fields", params);
      request.getRequestDispatcher("/WEB-INF/views/medical.jsp").forward(request, response);
      return;
    }

    try {
      trialService.saveTrial(person, medical);
    } catch (DaoException e) {
      log.error("Database error saving trial enrolment", e); // person details not logged
      request.setAttribute("errorMessage", "A database error occurred. Please try again later.");
      request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
      return;
    }

    // Clear pending data from session
    HttpSession session = request.getSession(false);
    if (session != null) {
      session.removeAttribute(PersonServlet.SESSION_PERSON);
    }

    response.sendRedirect(request.getContextPath() + "/thankyou");
  }

  // -------------------------------------------------------------------------

  private Person getPendingPerson(HttpServletRequest request) {
    HttpSession session = request.getSession(false);
    if (session == null) return null;
    return (Person) session.getAttribute(PersonServlet.SESSION_PERSON);
  }

  private Map<String, String> extractParams(HttpServletRequest request) {
    Map<String, String> params = new HashMap<>();
    for (String key : new String[] {"bpSystolic", "bpDiastolic", "treatment", "sideEffects"}) {
      params.put(key, request.getParameter(key));
    }
    return params;
  }
}
