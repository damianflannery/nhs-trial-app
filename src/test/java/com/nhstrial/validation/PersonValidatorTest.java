package com.nhstrial.validation;

import static org.assertj.core.api.Assertions.assertThat;

import com.nhstrial.model.Person;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class PersonValidatorTest {

  private PersonValidator validator;
  private Map<String, String> params;

  @BeforeEach
  void setUp() {
    validator = new PersonValidator();
    params = validParams();
  }

  @Test
  @DisplayName("valid params produce no errors and a populated Person")
  void validParams_noErrors() {
    Person person = new Person();
    ValidationResult result = validator.validate(params, person);

    assertThat(result.hasErrors()).isFalse();
    assertThat(person.getFirstName()).isEqualTo("Jane");
    assertThat(person.getLastName()).isEqualTo("Doe");
    assertThat(person.getEmail()).isEqualTo("jane.doe@example.com");
    assertThat(person.getGender()).isEqualTo("Female");
    assertThat(person.getDob()).isEqualTo(LocalDate.of(1985, 6, 15));
  }

  @Nested
  @DisplayName("NHS number")
  class NhsNumberTests {

    @Test
    void missing_nhsNumber_addsError() {
      params.put("nhsNumber", "");
      assertFieldError("nhsNumber");
    }

    @Test
    void lessThan10Digits_addsError() {
      params.put("nhsNumber", "123456789");
      assertFieldError("nhsNumber");
    }

    @Test
    void nonDigits_addsError() {
      params.put("nhsNumber", "abcdefghij");
      assertFieldError("nhsNumber");
    }

    @Test
    void tenDigits_noError() {
      params.put("nhsNumber", "1234567890");
      Person person = new Person();
      ValidationResult result = validator.validate(params, person);
      assertThat(result.getErrors()).doesNotContainKey("nhsNumber");
      assertThat(person.getNhsNumber()).isEqualTo("1234567890");
    }
  }

  @Nested
  @DisplayName("email")
  class EmailTests {

    @Test
    void missing_email_addsError() {
      params.put("email", "");
      assertFieldError("email");
    }

    @Test
    void noAtSign_addsError() {
      params.put("email", "notanemail");
      assertFieldError("email");
    }

    @Test
    void validEmail_noError() {
      params.put("email", "user@nhs.net");
      Person person = new Person();
      ValidationResult result = validator.validate(params, person);
      assertThat(result.getErrors()).doesNotContainKey("email");
    }
  }

  @Nested
  @DisplayName("date of birth")
  class DobTests {

    @Test
    void allFieldsMissing_addsError() {
      params.put("dobDay", "");
      params.put("dobMonth", "");
      params.put("dobYear", "");
      assertFieldError("dob");
    }

    @Test
    void invalidDate_addsError() {
      params.put("dobDay", "31");
      params.put("dobMonth", "2");
      params.put("dobYear", "1990");
      assertFieldError("dob");
    }

    @Test
    void under18_addsError() {
      LocalDate under18 = LocalDate.now().minusYears(17);
      params.put("dobDay", String.valueOf(under18.getDayOfMonth()));
      params.put("dobMonth", String.valueOf(under18.getMonthValue()));
      params.put("dobYear", String.valueOf(under18.getYear()));
      assertFieldError("dob");
    }

    @Test
    void futureDate_addsError() {
      params.put("dobDay", "1");
      params.put("dobMonth", "1");
      params.put("dobYear", String.valueOf(LocalDate.now().getYear() + 1));
      assertFieldError("dob");
    }
  }

  @Nested
  @DisplayName("gender")
  class GenderTests {

    @Test
    void missing_gender_addsError() {
      params.put("gender", "");
      assertFieldError("gender");
    }

    @Test
    void invalidValue_addsError() {
      params.put("gender", "Other");
      assertFieldError("gender");
    }

    @Test
    void male_isValid() {
      params.put("gender", "Male");
      Person person = new Person();
      assertThat(validator.validate(params, person).hasErrors()).isFalse();
    }
  }

  // -------------------------------------------------------------------------

  private void assertFieldError(String field) {
    Person person = new Person();
    ValidationResult result = validator.validate(params, person);
    assertThat(result.hasErrors()).isTrue();
    assertThat(result.getErrors()).containsKey(field);
  }

  private static Map<String, String> validParams() {
    Map<String, String> p = new HashMap<>();
    p.put("nhsNumber", "1234567890");
    p.put("firstName", "Jane");
    p.put("lastName", "Doe");
    p.put("email", "jane.doe@example.com");
    p.put("dobDay", "15");
    p.put("dobMonth", "6");
    p.put("dobYear", "1985");
    p.put("gender", "Female");
    return p;
  }
}
