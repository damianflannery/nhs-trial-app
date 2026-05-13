package com.nhstrial.validation;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Accumulates field-level validation errors. Insertion order is preserved so that an error summary
 * lists errors in the same order as they appear on the form.
 */
public class ValidationResult {

  private final Map<String, String> errors = new LinkedHashMap<>();

  public void addError(String field, String message) {
    errors.putIfAbsent(field, message);
  }

  public boolean hasErrors() {
    return !errors.isEmpty();
  }

  /** Returns an unmodifiable view of the error map (field → message). */
  public Map<String, String> getErrors() {
    return Collections.unmodifiableMap(errors);
  }

  public String getError(String field) {
    return errors.get(field);
  }
}
