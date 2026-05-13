package com.nhstrial.servlet;

import com.google.gson.Gson;
import com.nhstrial.config.DatabaseConfig;
import com.nhstrial.dao.DashboardDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import javax.sql.DataSource;

/** Serves the dashboard view with submission counts and blood pressure chart data. */
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

  private DashboardDao dashboardDao;

  @Override
  public void init() {
    DataSource ds = (DataSource) getServletContext().getAttribute(DatabaseConfig.CTX_DATA_SOURCE);
    dashboardDao = new DashboardDao(ds);
  }

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    request.setAttribute("totalSubmissions", dashboardDao.getTotalSubmissions());
    request.setAttribute("bpChartData", new Gson().toJson(dashboardDao.getBloodPressureData()));
    request.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(request, response);
  }
}
