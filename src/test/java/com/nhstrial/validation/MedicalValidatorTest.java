package com.nhstrial.validation;

import static org.assertj.core.api.Assertions.assertThat;

import com.nhstrial.model.Medical;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class MedicalValidatorTest {

  private MedicalValidator validator;
  private Map<String, String> params;

  @BeforeEach
  void setUp() {
    validator = new MedicalValidator();
    params = validParams();
  }

  @Test
  @DisplayName("valid params produce no errors and a populated Medical")
  void validParams_noErrors() {
    Medical medical = new Medical();
    ValidationResult result = validator.validate(params, medical);

    assertThat(result.hasErrors()).isFalse();
    assertThat(medical.getBpSystolic()).isEqualTo(120);
    assertThat(medical.getBpDiastolic()).isEqualTo(80);
    assertThat(medical.getTreatment()).isEqualTo("Drug");
    assertThat(medical.getSideEffects()).isEqualTo("Mild nausea");
  }

  @Test
  @DisplayName("side effects are optional – empty value is accepted")
  void emptySideEffects_noError() {
    params.put("sideEffects", "");
    Medical medical = new Medical();
    assertThat(validator.validate(params, medical).hasErrors()).isFalse();
    assertThat(medical.getSideEffects()).isEqualTo("");
  }

  @Nested
  @DisplayName("systolic BP")
  class SystolicTests {

    @Test
    void missing_addsError() {
      params.put("bpSystolic", "");
      assertFieldError("bpSystolic");
    }

    @ParameterizedTest
    @ValueSource(strings = {"49", "301", "-1", "abc"})
    void outOfRangeOrNonNumeric_addsError(String value) {
      params.put("bpSystolic", value);
      assertFieldError("bpSystolic");
    }

    @ParameterizedTest
    @ValueSource(strings = {"50", "120", "300"})
    void boundaryValues_noError(String value) {
      params.put("bpSystolic", value);
      assertThat(validator.validate(params, new Medical()).hasErrors()).isFalse();
    }
  }

  @Nested
  @DisplayName("diastolic BP")
  class DiastolicTests {

    @Test
    void missing_addsError() {
      params.put("bpDiastolic", "");
      assertFieldError("bpDiastolic");
    }

    @ParameterizedTest
    @ValueSource(strings = {"49", "301"})
    void outOfRange_addsError(String value) {
      params.put("bpDiastolic", value);
      assertFieldError("bpDiastolic");
    }
  }

  @Nested
  @DisplayName("treatment")
  class TreatmentTests {

    @Test
    void missing_addsError() {
      params.put("treatment", "");
      assertFieldError("treatment");
    }

    @Test
    void invalidValue_addsError() {
      params.put("treatment", "Unknown");
      assertFieldError("treatment");
    }

    @Test
    void placebo_isValid() {
      params.put("treatment", "Placebo");
      assertThat(validator.validate(params, new Medical()).hasErrors()).isFalse();
    }
  }

  // -------------------------------------------------------------------------

  private void assertFieldError(String field) {
    Medical medical = new Medical();
    ValidationResult result = validator.validate(params, medical);
    assertThat(result.hasErrors()).isTrue();
    assertThat(result.getErrors()).containsKey(field);
  }

  private static Map<String, String> validParams() {
    Map<String, String> p = new HashMap<>();
    p.put("bpSystolic", "120");
    p.put("bpDiastolic", "80");
    p.put("treatment", "Drug");
    p.put("sideEffects", "Mild nausea");
    return p;
  }
}
