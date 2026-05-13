/**
 * Client-side validation for the NHS trial registration forms.
 *
 * Exported as a UMD module so it can be loaded both in the browser (window.NhsValidation)
 * and in the Karma test runner (CommonJS require).
 *
 * NOTE: NHS numbers are PII. Functions that receive them must not log them.
 */
(function (root, factory) {
  if (typeof module !== "undefined" && module.exports) {
    module.exports = factory();
  } else {
    root.NhsValidation = factory();
  }
})(typeof globalThis !== "undefined" ? globalThis : this, function () {
  "use strict";

  var BP_MIN = 50;
  var BP_MAX = 300;

  // ---------------------------------------------------------------------------
  // Pure validation functions (exported for unit testing)
  // ---------------------------------------------------------------------------

  /** Returns true when {@code value} is a 10-digit string. Spaces are stripped before checking. */
  function validateNhsNumber(value) {
    if (!value) return false;
    var digits = value.replace(/\s/g, "");
    return /^\d{10}$/.test(digits);
  }

  /** Returns true when {@code value} looks like a valid email address. */
  function validateEmail(value) {
    if (!value) return false;
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value.trim());
  }

  /**
   * Returns true when the provided day/month/year represent a date that:
   *  - is a real calendar date,
   *  - is in the past, and
   *  - is at least 18 years ago.
   */
  function validateDob(day, month, year) {
    if (!day || !month || !year) return false;
    var d = parseInt(day, 10);
    var m = parseInt(month, 10);
    var y = parseInt(year, 10);
    if (isNaN(d) || isNaN(m) || isNaN(y)) return false;

    var dob = new Date(y, m - 1, d);
    if (
      dob.getFullYear() !== y ||
      dob.getMonth() !== m - 1 ||
      dob.getDate() !== d
    ) {
      return false; // invalid calendar date
    }

    var now = new Date();
    if (dob >= now) return false; // must be in the past

    var minAge = new Date(now.getFullYear() - 18, now.getMonth(), now.getDate());
    return dob <= minAge;
  }

  /**
   * Returns true when {@code value} is an integer within the allowed BP range.
   */
  function validateBpValue(value) {
    if (value === "" || value === null || value === undefined) return false;
    var n = Number(value);
    return Number.isInteger(n) && n >= BP_MIN && n <= BP_MAX;
  }

  // ---------------------------------------------------------------------------
  // Form attachment helpers
  // ---------------------------------------------------------------------------

  function attachPersonForm(form) {
    if (!form) return;
    form.addEventListener("submit", function (event) {
      var errors = collectPersonErrors(form);
      if (errors.length > 0) {
        event.preventDefault();
        renderErrors(form, errors);
        scrollToErrors();
      }
    });
  }

  function attachMedicalForm(form) {
    if (!form) return;
    form.addEventListener("submit", function (event) {
      var errors = collectMedicalErrors(form);
      if (errors.length > 0) {
        event.preventDefault();
        renderErrors(form, errors);
        scrollToErrors();
      }
    });
  }

  // ---------------------------------------------------------------------------
  // Error collection
  // ---------------------------------------------------------------------------

  function collectPersonErrors(form) {
    var errors = [];

    var nhsNumber = fieldValue(form, "nhsNumber");
    if (!nhsNumber) {
      errors.push({ field: "nhsNumber", message: "Enter an NHS number" });
    } else if (!validateNhsNumber(nhsNumber)) {
      errors.push({ field: "nhsNumber", message: "NHS number must be 10 digits" });
    }

    if (!fieldValue(form, "firstName")) {
      errors.push({ field: "firstName", message: "Enter a first name" });
    }

    if (!fieldValue(form, "lastName")) {
      errors.push({ field: "lastName", message: "Enter a last name" });
    }

    var email = fieldValue(form, "email");
    if (!email) {
      errors.push({ field: "email", message: "Enter an email address" });
    } else if (!validateEmail(email)) {
      errors.push({
        field: "email",
        message:
          "Enter an email address in the correct format, like name@example.com",
      });
    }

    var day = fieldValue(form, "dobDay");
    var month = fieldValue(form, "dobMonth");
    var year = fieldValue(form, "dobYear");
    if (!day && !month && !year) {
      errors.push({ field: "dobDay", message: "Enter a date of birth" });
    } else if (!validateDob(day, month, year)) {
      errors.push({
        field: "dobDay",
        message:
          "Enter a valid date of birth. Participant must be at least 18 years old.",
      });
    }

    var gender = radioValue(form, "gender");
    if (!gender) {
      errors.push({ field: "gender-1", message: "Select a gender" });
    }

    return errors;
  }

  function collectMedicalErrors(form) {
    var errors = [];

    var systolic = fieldValue(form, "bpSystolic");
    if (!systolic) {
      errors.push({ field: "bpSystolic", message: "Enter a systolic blood pressure" });
    } else if (!validateBpValue(systolic)) {
      errors.push({
        field: "bpSystolic",
        message: "Systolic blood pressure must be between " + BP_MIN + " and " + BP_MAX,
      });
    }

    var diastolic = fieldValue(form, "bpDiastolic");
    if (!diastolic) {
      errors.push({ field: "bpDiastolic", message: "Enter a diastolic blood pressure" });
    } else if (!validateBpValue(diastolic)) {
      errors.push({
        field: "bpDiastolic",
        message: "Diastolic blood pressure must be between " + BP_MIN + " and " + BP_MAX,
      });
    }

    var treatment = radioValue(form, "treatment");
    if (!treatment) {
      errors.push({ field: "treatment-1", message: "Select a treatment" });
    }

    return errors;
  }

  // ---------------------------------------------------------------------------
  // DOM helpers
  // ---------------------------------------------------------------------------

  function renderErrors(form, errors) {
    // Remove any existing inline errors added by this function
    form.querySelectorAll(".js-error-message").forEach(function (el) {
      el.remove();
    });
    form
      .querySelectorAll(".nhsuk-form-group--error")
      .forEach(function (el) {
        el.classList.remove("nhsuk-form-group--error");
      });
    form.querySelectorAll(".nhsuk-input--error").forEach(function (el) {
      el.classList.remove("nhsuk-input--error");
    });

    // Remove old summary
    var existing = form.previousElementSibling;
    if (existing && existing.classList.contains("nhsuk-error-summary")) {
      existing.remove();
    }

    // Build summary
    var summary = document.createElement("div");
    summary.className = "nhsuk-error-summary js-error-summary";
    summary.setAttribute("aria-labelledby", "error-summary-title");
    summary.setAttribute("role", "alert");
    summary.setAttribute("tabindex", "-1");
    summary.innerHTML =
      '<h2 class="nhsuk-error-summary__title" id="error-summary-title">There is a problem</h2>' +
      '<div class="nhsuk-error-summary__body"><ul class="nhsuk-list nhsuk-error-summary__list">' +
      errors
        .map(function (e) {
          return (
            '<li><a href="#' + e.field + '">' + escapeHtml(e.message) + "</a></li>"
          );
        })
        .join("") +
      "</ul></div>";
    form.parentNode.insertBefore(summary, form);

    // Mark individual fields
    errors.forEach(function (e) {
      var input = form.querySelector("#" + e.field);
      if (!input) return;
      var group = input.closest(".nhsuk-form-group");
      if (group) group.classList.add("nhsuk-form-group--error");
      if (input.tagName === "INPUT") input.classList.add("nhsuk-input--error");
    });
  }

  function scrollToErrors() {
    var summary = document.querySelector(".js-error-summary");
    if (summary) {
      summary.focus();
      summary.scrollIntoView({ behavior: "smooth", block: "start" });
    }
  }

  function fieldValue(form, name) {
    var el = form.querySelector("[name=" + name + "]");
    return el ? el.value.trim() : "";
  }

  function radioValue(form, name) {
    var checked = form.querySelector("[name=" + name + "]:checked");
    return checked ? checked.value : "";
  }

  function escapeHtml(text) {
    return text
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;");
  }

  // ---------------------------------------------------------------------------

  return {
    validateNhsNumber: validateNhsNumber,
    validateEmail: validateEmail,
    validateDob: validateDob,
    validateBpValue: validateBpValue,
    attachPersonForm: attachPersonForm,
    attachMedicalForm: attachMedicalForm,
  };
});
