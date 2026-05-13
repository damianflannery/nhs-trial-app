/* global NhsValidation, require */
var v =
  typeof NhsValidation !== "undefined"
    ? NhsValidation
    : require("../../main/webapp/js/validation.js");

describe("NhsValidation", function () {
  // -------------------------------------------------------------------------
  describe("validateNhsNumber", function () {
    it("accepts a known-valid NHS number", function () {
      expect(v.validateNhsNumber("9434765919")).toBe(true);
    });

    it("accepts NHS number with spaces (stripped before check)", function () {
      expect(v.validateNhsNumber("943 476 5919")).toBe(true);
    });

    it("rejects null", function () {
      expect(v.validateNhsNumber(null)).toBe(false);
    });

    it("rejects empty string", function () {
      expect(v.validateNhsNumber("")).toBe(false);
    });

    it("rejects fewer than 10 digits", function () {
      expect(v.validateNhsNumber("123456789")).toBe(false);
    });

    it("rejects non-digit characters", function () {
      expect(v.validateNhsNumber("abcdefghij")).toBe(false);
    });

    it("rejects all-zeros (fails Modulus 11)", function () {
      expect(v.validateNhsNumber("0000000000")).toBe(false);
    });
  });

  // -------------------------------------------------------------------------
  describe("validateEmail", function () {
    it("accepts a valid email", function () {
      expect(v.validateEmail("user@nhs.net")).toBe(true);
    });

    it("accepts email with subdomain", function () {
      expect(v.validateEmail("a.b@c.example.org")).toBe(true);
    });

    it("rejects missing @", function () {
      expect(v.validateEmail("notanemail")).toBe(false);
    });

    it("rejects missing TLD", function () {
      expect(v.validateEmail("user@domain")).toBe(false);
    });

    it("rejects null", function () {
      expect(v.validateEmail(null)).toBe(false);
    });

    it("rejects empty string", function () {
      expect(v.validateEmail("")).toBe(false);
    });
  });

  // -------------------------------------------------------------------------
  describe("validateDob", function () {
    var VALID_YEAR = new Date().getFullYear() - 30;

    it("accepts a valid adult date of birth", function () {
      expect(v.validateDob("15", "6", String(VALID_YEAR))).toBe(true);
    });

    it("rejects undefined fields", function () {
      expect(v.validateDob(undefined, undefined, undefined)).toBe(false);
    });

    it("rejects future date", function () {
      var futureYear = new Date().getFullYear() + 1;
      expect(v.validateDob("1", "1", String(futureYear))).toBe(false);
    });

    it("rejects participant under 18", function () {
      var under18Year = new Date().getFullYear() - 10;
      expect(v.validateDob("1", "1", String(under18Year))).toBe(false);
    });

    it("rejects invalid calendar date (31 Feb)", function () {
      expect(v.validateDob("31", "2", String(VALID_YEAR))).toBe(false);
    });

    it("rejects non-numeric input", function () {
      expect(v.validateDob("xx", "yy", "zzzz")).toBe(false);
    });

    it("accepts exactly 18 years ago today", function () {
      var now = new Date();
      var y = now.getFullYear() - 18;
      var m = now.getMonth() + 1;
      var d = now.getDate();
      expect(v.validateDob(String(d), String(m), String(y))).toBe(true);
    });
  });

  // -------------------------------------------------------------------------
  describe("validateBpValue", function () {
    it("accepts 50 (minimum)", function () {
      expect(v.validateBpValue("50")).toBe(true);
    });

    it("accepts 300 (maximum)", function () {
      expect(v.validateBpValue("300")).toBe(true);
    });

    it("accepts a typical systolic value", function () {
      expect(v.validateBpValue("120")).toBe(true);
    });

    it("rejects 49 (below minimum)", function () {
      expect(v.validateBpValue("49")).toBe(false);
    });

    it("rejects 301 (above maximum)", function () {
      expect(v.validateBpValue("301")).toBe(false);
    });

    it("rejects negative number", function () {
      expect(v.validateBpValue("-1")).toBe(false);
    });

    it("rejects non-numeric string", function () {
      expect(v.validateBpValue("abc")).toBe(false);
    });

    it("rejects empty string", function () {
      expect(v.validateBpValue("")).toBe(false);
    });

    it("rejects null", function () {
      expect(v.validateBpValue(null)).toBe(false);
    });

    it("rejects decimal number", function () {
      expect(v.validateBpValue("120.5")).toBe(false);
    });
  });
});
