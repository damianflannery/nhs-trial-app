<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Registration complete – NHS Clinical Trial</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/nhsuk/nhsuk.min.css">
</head>
<body>
  <jsp:include page="/WEB-INF/templates/header.jsp"/>

  <div class="nhsuk-width-container">
    <main class="nhsuk-main-wrapper" id="main-content" role="main">
      <div class="nhsuk-grid-row">
        <div class="nhsuk-grid-column-two-thirds">

          <div class="nhsuk-panel nhsuk-panel--confirmation">
            <h1 class="nhsuk-panel__title">Registration complete</h1>
            <div class="nhsuk-panel__body">
              The participant has been successfully enrolled in the clinical trial.
            </div>
          </div>

          <h2 class="nhsuk-heading-m nhsuk-u-margin-top-6">What happens next</h2>
          <p class="nhsuk-body">
            The participant's details and clinical measurements have been saved to the trial database.
          </p>

          <ul class="nhsuk-list">
            <li>
              <a class="nhsuk-link" href="${pageContext.request.contextPath}/person"
                 data-testid="enrol-another">
                Enrol another participant
              </a>
            </li>
            <li>
              <a class="nhsuk-link" href="${pageContext.request.contextPath}/"
                 data-testid="go-to-dashboard">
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
