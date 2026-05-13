<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Participant details – NHS Clinical Trial</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/nhsuk/nhsuk.min.css">
</head>
<body>
  <jsp:include page="/WEB-INF/templates/header.jsp"/>

  <div class="nhsuk-width-container">
    <main class="nhsuk-main-wrapper" id="main-content" role="main">
      <div class="nhsuk-grid-row">
        <div class="nhsuk-grid-column-two-thirds">

          <%-- NHS error summary – displayed at top when validation fails --%>
          <c:if test="${not empty errors}">
            <div class="nhsuk-error-summary"
                 aria-labelledby="error-summary-title"
                 role="alert"
                 tabindex="-1"
                 data-module="nhsuk-error-summary">
              <h2 class="nhsuk-error-summary__title" id="error-summary-title">
                There is a problem
              </h2>
              <div class="nhsuk-error-summary__body">
                <ul class="nhsuk-list nhsuk-error-summary__list">
                  <c:forEach var="entry" items="${errors}">
                    <li><a href="#${entry.key}"><c:out value="${entry.value}"/></a></li>
                  </c:forEach>
                </ul>
              </div>
            </div>
          </c:if>

          <h1 class="nhsuk-heading-xl">Participant details</h1>
          <p class="nhsuk-hint">Step 1 of 2</p>

          <form method="post" action="${pageContext.request.contextPath}/person" novalidate
                id="person-form">

            <%-- NHS Number --%>
            <div class="nhsuk-form-group <c:if test='${not empty errors["nhsNumber"]}'>nhsuk-form-group--error</c:if>">
              <label class="nhsuk-label nhsuk-label--m" for="nhsNumber">NHS number</label>
              <div class="nhsuk-hint" id="nhsNumber-hint">
                This is a 10 digit number (like 999 123 4567) that you can find on an NHS letter, prescription or in the NHS App
              </div>
              <c:if test="${not empty errors['nhsNumber']}">
                <span class="nhsuk-error-message" id="nhsNumber-error">
                  <span class="nhsuk-u-visually-hidden">Error: </span>
                  <c:out value="${errors['nhsNumber']}"/>
                </span>
              </c:if>
              <input class="nhsuk-input nhsuk-input--width-10 <c:if test='${not empty errors[\"nhsNumber\"]}'> nhsuk-input--error</c:if>"
                     id="nhsNumber" name="nhsNumber" type="text"
                     inputmode="numeric" autocomplete="off"
                     aria-describedby="nhsNumber-hint <c:if test='${not empty errors[\"nhsNumber\"]}'>nhsNumber-error</c:if>"
                     value="<c:out value='${fields["nhsNumber"]}'/>">
            </div>

            <%-- First name --%>
            <div class="nhsuk-form-group <c:if test='${not empty errors["firstName"]}'>nhsuk-form-group--error</c:if>">
              <label class="nhsuk-label nhsuk-label--m" for="firstName">First name</label>
              <c:if test="${not empty errors['firstName']}">
                <span class="nhsuk-error-message" id="firstName-error">
                  <span class="nhsuk-u-visually-hidden">Error: </span>
                  <c:out value="${errors['firstName']}"/>
                </span>
              </c:if>
              <input class="nhsuk-input nhsuk-input--width-20 <c:if test='${not empty errors[\"firstName\"]}'>nhsuk-input--error</c:if>"
                     id="firstName" name="firstName" type="text" autocomplete="given-name"
                     aria-describedby="<c:if test='${not empty errors[\"firstName\"]}'>firstName-error</c:if>"
                     value="<c:out value='${fields["firstName"]}'/>">
            </div>

            <%-- Last name --%>
            <div class="nhsuk-form-group <c:if test='${not empty errors["lastName"]}'>nhsuk-form-group--error</c:if>">
              <label class="nhsuk-label nhsuk-label--m" for="lastName">Last name</label>
              <c:if test="${not empty errors['lastName']}">
                <span class="nhsuk-error-message" id="lastName-error">
                  <span class="nhsuk-u-visually-hidden">Error: </span>
                  <c:out value="${errors['lastName']}"/>
                </span>
              </c:if>
              <input class="nhsuk-input nhsuk-input--width-20 <c:if test='${not empty errors[\"lastName\"]}'>nhsuk-input--error</c:if>"
                     id="lastName" name="lastName" type="text" autocomplete="family-name"
                     aria-describedby="<c:if test='${not empty errors[\"lastName\"]}'>lastName-error</c:if>"
                     value="<c:out value='${fields["lastName"]}'/>">
            </div>

            <%-- Email --%>
            <div class="nhsuk-form-group <c:if test='${not empty errors["email"]}'>nhsuk-form-group--error</c:if>">
              <label class="nhsuk-label nhsuk-label--m" for="email">Email address</label>
              <c:if test="${not empty errors['email']}">
                <span class="nhsuk-error-message" id="email-error">
                  <span class="nhsuk-u-visually-hidden">Error: </span>
                  <c:out value="${errors['email']}"/>
                </span>
              </c:if>
              <input class="nhsuk-input nhsuk-input--width-20 <c:if test='${not empty errors[\"email\"]}'>nhsuk-input--error</c:if>"
                     id="email" name="email" type="email" autocomplete="email"
                     aria-describedby="<c:if test='${not empty errors[\"email\"]}'>email-error</c:if>"
                     value="<c:out value='${fields["email"]}'/>">
            </div>

            <%-- Date of birth – NHS date input component (separate day/month/year fields) --%>
            <div class="nhsuk-form-group <c:if test='${not empty errors["dob"]}'>nhsuk-form-group--error</c:if>">
              <fieldset class="nhsuk-fieldset" role="group"
                        aria-describedby="dob-hint <c:if test='${not empty errors[\"dob\"]}'>dob-error</c:if>">
                <legend class="nhsuk-fieldset__legend nhsuk-fieldset__legend--m">
                  <h2 class="nhsuk-fieldset__heading">Date of birth</h2>
                </legend>
                <div class="nhsuk-hint" id="dob-hint">For example, 15 3 1984</div>
                <c:if test="${not empty errors['dob']}">
                  <span class="nhsuk-error-message" id="dob-error">
                    <span class="nhsuk-u-visually-hidden">Error: </span>
                    <c:out value="${errors['dob']}"/>
                  </span>
                </c:if>
                <div class="nhsuk-date-input" id="dob">
                  <div class="nhsuk-date-input__item">
                    <div class="nhsuk-form-group">
                      <label class="nhsuk-label nhsuk-date-input__label" for="dobDay">Day</label>
                      <input class="nhsuk-input nhsuk-date-input__input nhsuk-input--width-2 <c:if test='${not empty errors[\"dob\"]}'>nhsuk-input--error</c:if>"
                             id="dobDay" name="dobDay" type="text" inputmode="numeric"
                             value="<c:out value='${fields["dobDay"]}'/>">
                    </div>
                  </div>
                  <div class="nhsuk-date-input__item">
                    <div class="nhsuk-form-group">
                      <label class="nhsuk-label nhsuk-date-input__label" for="dobMonth">Month</label>
                      <input class="nhsuk-input nhsuk-date-input__input nhsuk-input--width-2 <c:if test='${not empty errors[\"dob\"]}'>nhsuk-input--error</c:if>"
                             id="dobMonth" name="dobMonth" type="text" inputmode="numeric"
                             value="<c:out value='${fields["dobMonth"]}'/>">
                    </div>
                  </div>
                  <div class="nhsuk-date-input__item">
                    <div class="nhsuk-form-group">
                      <label class="nhsuk-label nhsuk-date-input__label" for="dobYear">Year</label>
                      <input class="nhsuk-input nhsuk-date-input__input nhsuk-input--width-4 <c:if test='${not empty errors[\"dob\"]}'>nhsuk-input--error</c:if>"
                             id="dobYear" name="dobYear" type="text" inputmode="numeric"
                             value="<c:out value='${fields["dobYear"]}'/>">
                    </div>
                  </div>
                </div>
              </fieldset>
            </div>

            <%-- Gender – NHS radios --%>
            <div class="nhsuk-form-group <c:if test='${not empty errors["gender"]}'>nhsuk-form-group--error</c:if>">
              <fieldset class="nhsuk-fieldset"
                        aria-describedby="<c:if test='${not empty errors[\"gender\"]}'>gender-error</c:if>">
                <legend class="nhsuk-fieldset__legend nhsuk-fieldset__legend--m">
                  <h2 class="nhsuk-fieldset__heading">Gender</h2>
                </legend>
                <c:if test="${not empty errors['gender']}">
                  <span class="nhsuk-error-message" id="gender-error">
                    <span class="nhsuk-u-visually-hidden">Error: </span>
                    <c:out value="${errors['gender']}"/>
                  </span>
                </c:if>
                <div class="nhsuk-radios" id="gender">
                  <div class="nhsuk-radios__item">
                    <input class="nhsuk-radios__input" id="gender-1" name="gender"
                           type="radio" value="Male"
                           <c:if test='${fields["gender"] == "Male"}'>checked</c:if>>
                    <label class="nhsuk-label nhsuk-radios__label" for="gender-1">Male</label>
                  </div>
                  <div class="nhsuk-radios__item">
                    <input class="nhsuk-radios__input" id="gender-2" name="gender"
                           type="radio" value="Female"
                           <c:if test='${fields["gender"] == "Female"}'>checked</c:if>>
                    <label class="nhsuk-label nhsuk-radios__label" for="gender-2">Female</label>
                  </div>
                </div>
              </fieldset>
            </div>

            <button class="nhsuk-button" type="submit" data-testid="next-btn">Next</button>

          </form>

        </div>
      </div>
    </main>
  </div>

  <jsp:include page="/WEB-INF/templates/footer.jsp"/>
  <script src="${pageContext.request.contextPath}/nhsuk/nhsuk.min.js" defer></script>
  <script src="${pageContext.request.contextPath}/js/validation.js" defer></script>
  <script defer>
    document.addEventListener('DOMContentLoaded', function () {
      NhsValidation.attachPersonForm(document.getElementById('person-form'));
    });
  </script>
</body>
</html>
