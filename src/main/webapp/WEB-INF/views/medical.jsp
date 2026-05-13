<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Clinical measurements – NHS Clinical Trial</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/nhsuk/nhsuk.min.css">
</head>
<body>
  <jsp:include page="/WEB-INF/templates/header.jsp"/>

  <div class="nhsuk-width-container">
    <main class="nhsuk-main-wrapper" id="main-content" role="main">
      <div class="nhsuk-grid-row">
        <div class="nhsuk-grid-column-two-thirds">

          <%-- Error summary --%>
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

          <h1 class="nhsuk-heading-xl">Clinical measurements</h1>
          <p class="nhsuk-hint">Step 2 of 2</p>

          <form method="post" action="${pageContext.request.contextPath}/medical" novalidate
                id="medical-form">

            <%-- Systolic BP --%>
            <div class="nhsuk-form-group <c:if test='${not empty errors["bpSystolic"]}'>nhsuk-form-group--error</c:if>">
              <label class="nhsuk-label nhsuk-label--m" for="bpSystolic">
                Systolic blood pressure (mmHg)
              </label>
              <div class="nhsuk-hint" id="bpSystolic-hint">he higher number on your monitor, representing the pressure when your heart beats</div>
              <c:if test="${not empty errors['bpSystolic']}">
                <span class="nhsuk-error-message" id="bpSystolic-error">
                  <span class="nhsuk-u-visually-hidden">Error: </span>
                  <c:out value="${errors['bpSystolic']}"/>
                </span>
              </c:if>
              <input class="nhsuk-input nhsuk-input--width-5 <c:if test='${not empty errors[\"bpSystolic\"]}'>nhsuk-input--error</c:if>"
                     id="bpSystolic" name="bpSystolic" type="text" inputmode="numeric"
                     aria-describedby="bpSystolic-hint <c:if test='${not empty errors[\"bpSystolic\"]}'>bpSystolic-error</c:if>"
                     value="<c:out value='${fields["bpSystolic"]}'/>">
            </div>

            <%-- Diastolic BP --%>
            <div class="nhsuk-form-group <c:if test='${not empty errors["bpDiastolic"]}'>nhsuk-form-group--error</c:if>">
              <label class="nhsuk-label nhsuk-label--m" for="bpDiastolic">
                Diastolic blood pressure (mmHg)
              </label>
              <div class="nhsuk-hint" id="bpDiastolic-hint">The lower number on your monitor, representing the pressure when your heart rests between beats</div>
              <c:if test="${not empty errors['bpDiastolic']}">
                <span class="nhsuk-error-message" id="bpDiastolic-error">
                  <span class="nhsuk-u-visually-hidden">Error: </span>
                  <c:out value="${errors['bpDiastolic']}"/>
                </span>
              </c:if>
              <input class="nhsuk-input nhsuk-input--width-5 <c:if test='${not empty errors[\"bpDiastolic\"]}'>nhsuk-input--error</c:if>"
                     id="bpDiastolic" name="bpDiastolic" type="text" inputmode="numeric"
                     aria-describedby="bpDiastolic-hint <c:if test='${not empty errors[\"bpDiastolic\"]}'>bpDiastolic-error</c:if>"
                     value="<c:out value='${fields["bpDiastolic"]}'/>">
            </div>

            <%-- Treatment – NHS radios --%>
            <div class="nhsuk-form-group <c:if test='${not empty errors["treatment"]}'>nhsuk-form-group--error</c:if>">
              <fieldset class="nhsuk-fieldset"
                        aria-describedby="<c:if test='${not empty errors[\"treatment\"]}'>treatment-error</c:if>">
                <legend class="nhsuk-fieldset__legend nhsuk-fieldset__legend--m">
                  <h2 class="nhsuk-fieldset__heading">Treatment</h2>
                </legend>
                <div class="nhsuk-hint" id="treatment-hint">Whether you are taking the drug or are on placebo (obviously this is handled behind the scenes irl)</div>
                <c:if test="${not empty errors['treatment']}">
                  <span class="nhsuk-error-message" id="treatment-error">
                    <span class="nhsuk-u-visually-hidden">Error: </span>
                    <c:out value="${errors['treatment']}"/>
                  </span>
                </c:if>
                <div class="nhsuk-radios" id="treatment">
                  <div class="nhsuk-radios__item">
                    <input class="nhsuk-radios__input" id="treatment-1" name="treatment"
                           type="radio" value="Drug"
                           <c:if test='${fields["treatment"] == "Drug"}'>checked</c:if>>
                    <label class="nhsuk-label nhsuk-radios__label" for="treatment-1">Drug</label>
                  </div>
                  <div class="nhsuk-radios__item">
                    <input class="nhsuk-radios__input" id="treatment-2" name="treatment"
                           type="radio" value="Placebo"
                           <c:if test='${fields["treatment"] == "Placebo"}'>checked</c:if>>
                    <label class="nhsuk-label nhsuk-radios__label" for="treatment-2">Placebo</label>
                  </div>
                </div>
              </fieldset>
            </div>

            <%-- Side effects – optional --%>
            <div class="nhsuk-form-group">
              <label class="nhsuk-label nhsuk-label--m" for="sideEffects">
                Side effects
                <span class="nhsuk-hint">Optional – describe any observed side effects</span>
              </label>
              <textarea class="nhsuk-textarea" id="sideEffects" name="sideEffects"
                        rows="5"><c:out value="${fields['sideEffects']}"/></textarea>
            </div>

            <button class="nhsuk-button" type="submit" data-testid="finish-btn">Finish</button>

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
      NhsValidation.attachMedicalForm(document.getElementById('medical-form'));
    });
  </script>
</body>
</html>
