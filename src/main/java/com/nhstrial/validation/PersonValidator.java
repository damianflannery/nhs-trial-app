package com.nhstrial.validation;

import com.nhstrial.model.Person;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Server-side validation for the person registration form. Each validate* method adds errors to the
 * supplied ValidationResult rather than throwing, so all field errors are collected in a single
 * pass.
 */
public class PersonValidator {

  private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

  private static final Pattern NHS_DIGITS = Pattern.compile("^\\d{10}$");

  /**
   * Validates raw form parameters and, on success, populates {@code person} with the parsed values.
   *
   * @param params raw HTTP request parameters (null values treated as empty string)
   * @param person output object that is populated when validation passes
   * @return result containing any field errors; check {@link ValidationResult#hasErrors()} before
   *     using {@code person}
   */
  public ValidationResult validate(Map<String, String> params, Person person) {
    ValidationResult result = new ValidationResult();

    validateNhsNumber(trim(params.get("nhsNumber")), result, person);
    validateFirstName(trim(params.get("firstName")), result, person);
    validateLastName(trim(params.get("lastName")), result, person);
    validateEmail(trim(params.get("email")), result, person);
    validateDob(
        trim(params.get("dobDay")),
        trim(params.get("dobMonth")),
        trim(params.get("dobYear")),
        result,
        person);
    validateGender(trim(params.get("gender")), result, person);

    return result;
  }

  // -------------------------------------------------------------------------

  private void validateNhsNumber(String value, ValidationResult result, Person person) {
    if (value.isEmpty()) {
      result.addError("nhsNumber", "Enter an NHS number");
      return;
    }
    String digits = value.replace(" ", "");
    if (!NHS_DIGITS.matcher(digits).matches()) {
      result.addError("nhsNumber", "NHS number must be 10 digits");
      return;
    }
    person.setNhsNumber(digits);
  }

  private void validateFirstName(String value, ValidationResult result, Person person) {
    if (value.isEmpty()) {
      result.addError("firstName", "Enter a first name");
      return;
    }
    person.setFirstName(value);
  }

  private void validateLastName(String value, ValidationResult result, Person person) {
    if (value.isEmpty()) {
      result.addError("lastName", "Enter a last name");
      return;
    }
    person.setLastName(value);
  }

  private void validateEmail(String value, ValidationResult result, Person person) {
    if (value.isEmpty()) {
      result.addError("email", "Enter an email address");
      return;
    }
    if (!EMAIL_PATTERN.matcher(value).matches()) {
      result.addError(
          "email", "Enter an email address in the correct format, like name@example.com");
      return;
    }
    person.setEmail(value);
  }

  private void validateDob(
      String day, String month, String year, ValidationResult result, Person person) {
    boolean dayMissing = day.isEmpty();
    boolean monthMissing = month.isEmpty();
    boolean yearMissing = year.isEmpty();

    if (dayMissing && monthMissing && yearMissing) {
      result.addError("dob", "Enter a date of birth");
      return;
    }
    if (dayMissing) {
      result.addError("dob", "Date of birth must include a day");
      return;
    }
    if (monthMissing) {
      result.addError("dob", "Date of birth must include a month");
      return;
    }
    if (yearMissing) {
      result.addError("dob", "Date of birth must include a year");
      return;
    }

    LocalDate dob;
    try {
      int d = Integer.parseInt(day);
      int m = Integer.parseInt(month);
      int y = Integer.parseInt(year);
      dob = LocalDate.of(y, m, d);
    } catch (NumberFormatException | DateTimeException e) {
      result.addError("dob", "Enter a real date of birth");
      return;
    }

    LocalDate today = LocalDate.now();
    if (!dob.isBefore(today)) {
      result.addError("dob", "Date of birth must be in the past");
      return;
    }
    if (!dob.isBefore(today.minusYears(18))) {
      result.addError("dob", "Participant must be at least 18 years old");
      return;
    }

    person.setDob(dob);
  }

  private void validateGender(String value, ValidationResult result, Person person) {
    if (value.isEmpty()) {
      result.addError("gender", "Select a gender");
      return;
    }
    if (!value.equals("Male") && !value.equals("Female")) {
      result.addError("gender", "Select Male or Female");
      return;
    }
    person.setGender(value);
  }

  // -------------------------------------------------------------------------

  private static String trim(String value) {
    return value == null ? "" : value.strip();
  }
}
