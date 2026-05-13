package com.nhstrial.validation;

import com.nhstrial.model.Medical;
import java.util.Map;

/** Server-side validation for the medical data entry form. */
public class MedicalValidator {

  private static final int BP_MIN = 50;
  private static final int BP_MAX = 300;

  /**
   * Validates raw form parameters and, on success, populates {@code medical} with parsed values.
   *
   * @param params raw HTTP request parameters
   * @param medical output object populated when validation passes
   * @return result containing any field errors
   */
  public ValidationResult validate(Map<String, String> params, Medical medical) {
    ValidationResult result = new ValidationResult();

    validateBpSystolic(trim(params.get("bpSystolic")), result, medical);
    validateBpDiastolic(trim(params.get("bpDiastolic")), result, medical);
    validateTreatment(trim(params.get("treatment")), result, medical);
    // sideEffects is optional
    medical.setSideEffects(trim(params.get("sideEffects")));

    return result;
  }

  // -------------------------------------------------------------------------

  private void validateBpSystolic(String value, ValidationResult result, Medical medical) {
    if (value.isEmpty()) {
      result.addError("bpSystolic", "Enter a systolic blood pressure");
      return;
    }
    Integer bp = parseInteger(value);
    if (bp == null) {
      result.addError("bpSystolic", "Systolic blood pressure must be a number");
      return;
    }
    if (bp < BP_MIN || bp > BP_MAX) {
      result.addError(
          "bpSystolic",
          "Systolic blood pressure must be between " + BP_MIN + " and " + BP_MAX);
      return;
    }
    medical.setBpSystolic(bp);
  }

  private void validateBpDiastolic(String value, ValidationResult result, Medical medical) {
    if (value.isEmpty()) {
      result.addError("bpDiastolic", "Enter a diastolic blood pressure");
      return;
    }
    Integer bp = parseInteger(value);
    if (bp == null) {
      result.addError("bpDiastolic", "Diastolic blood pressure must be a number");
      return;
    }
    if (bp < BP_MIN || bp > BP_MAX) {
      result.addError(
          "bpDiastolic",
          "Diastolic blood pressure must be between " + BP_MIN + " and " + BP_MAX);
      return;
    }
    medical.setBpDiastolic(bp);
  }

  private void validateTreatment(String value, ValidationResult result, Medical medical) {
    if (value.isEmpty()) {
      result.addError("treatment", "Select a treatment");
      return;
    }
    if (!value.equals("Drug") && !value.equals("Placebo")) {
      result.addError("treatment", "Select Drug or Placebo");
      return;
    }
    medical.setTreatment(value);
  }

  // -------------------------------------------------------------------------

  private static Integer parseInteger(String value) {
    try {
      return Integer.parseInt(value);
    } catch (NumberFormatException e) {
      return null;
    }
  }

  private static String trim(String value) {
    return value == null ? "" : value.strip();
  }
}
