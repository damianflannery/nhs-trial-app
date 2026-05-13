<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Sorry, there is a problem – NHS Clinical Trial</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/nhsuk/nhsuk.min.css">
</head>
<body>
  <jsp:include page="/WEB-INF/templates/header.jsp"/>

  <div class="nhsuk-width-container">
    <main class="nhsuk-main-wrapper" id="main-content" role="main">
      <div class="nhsuk-grid-row">
        <div class="nhsuk-grid-column-two-thirds">

          <h1 class="nhsuk-heading-xl">Sorry, there is a problem with this service</h1>

          <p class="nhsuk-body">
            <c:choose>
              <c:when test="${not empty errorMessage}">
                <c:out value="${errorMessage}"/>
              </c:when>
              <c:otherwise>
                An unexpected error occurred. Please try again later or contact the system administrator.
              </c:otherwise>
            </c:choose>
          </p>

          <ul class="nhsuk-list">
            <li>
              <a class="nhsuk-link" href="${pageContext.request.contextPath}/person">
                Try again
              </a>
            </li>
            <li>
              <a class="nhsuk-link" href="${pageContext.request.contextPath}/">
                Go to dashboard
              </a>
            </li>
          </ul>

        </div>
      </div>
    </main>
  </div>

  <jsp:include page="/WEB-INF/templates/footer.jsp"/>
  <script src="${pageContext.request.contextPath}/nhsuk/nhsuk.min.js" defer></script>
</body>
</html>
