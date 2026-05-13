const { test, expect } = require("@playwright/test");

const VALID_PERSON = {
  nhsNumber: "9434765919",
  firstName: "Jane",
  lastName: "Doe",
  email: "jane.doe@e2e.test",
  dobDay: "15",
  dobMonth: "6",
  dobYear: "1985",
  gender: "Female",
};

const VALID_MEDICAL = {
  bpSystolic: "120",
  bpDiastolic: "80",
  treatment: "Drug",
  sideEffects: "None observed",
};

// ---------------------------------------------------------------------------
test.describe("Dashboard", () => {
  test("shows enrol link", async ({ page }) => {
    await page.goto("/");
    await expect(page.getByTestId("enrol-link")).toBeVisible();
  });
});

// ---------------------------------------------------------------------------
test.describe("Person form", () => {
  test.beforeEach(async ({ page }) => {
    await page.goto("/person");
  });

  test("renders all required fields", async ({ page }) => {
    await expect(page.locator("#nhsNumber")).toBeVisible();
    await expect(page.locator("#firstName")).toBeVisible();
    await expect(page.locator("#lastName")).toBeVisible();
    await expect(page.locator("#email")).toBeVisible();
    await expect(page.locator("#dobDay")).toBeVisible();
    await expect(page.locator("#gender-1")).toBeVisible();
    await expect(page.locator("#gender-2")).toBeVisible();
  });

  test("client-side validation fires on empty submit", async ({ page }) => {
    await page.getByTestId("next-btn").click();
    await expect(page.locator(".nhsuk-error-summary")).toBeVisible();
  });

  test("server-side validation rejects invalid NHS number", async ({ page }) => {
    await fillPersonForm(page, { ...VALID_PERSON, nhsNumber: "123456789" }); // 9 digits — too short
    await page.getByTestId("next-btn").click();
    await expect(page.locator(".nhsuk-error-summary")).toBeVisible();
    await expect(page.locator("#nhsNumber")).toBeVisible(); // stayed on same page
  });

  test("valid person form advances to medical page", async ({ page }) => {
    // Disable client-side JS validation so we test the server round-trip
    await page.evaluate(() => {
      document.getElementById("person-form").removeAttribute("novalidate");
    });
    await fillPersonForm(page, VALID_PERSON);
    await page.getByTestId("next-btn").click();
    await expect(page).toHaveURL(/\/medical/);
  });
});

// ---------------------------------------------------------------------------
test.describe("Medical form", () => {
  test.beforeEach(async ({ page }) => {
    // Navigate through person form first
    await page.goto("/person");
    await fillPersonForm(page, VALID_PERSON);
    await page.getByTestId("next-btn").click();
    await page.waitForURL(/\/medical/);
  });

  test("renders all required fields", async ({ page }) => {
    await expect(page.locator("#bpSystolic")).toBeVisible();
    await expect(page.locator("#bpDiastolic")).toBeVisible();
    await expect(page.locator("#treatment-1")).toBeVisible();
    await expect(page.locator("#sideEffects")).toBeVisible();
  });

  test("client-side validation fires on empty submit", async ({ page }) => {
    await page.getByTestId("finish-btn").click();
    await expect(page.locator(".nhsuk-error-summary")).toBeVisible();
  });

  test("out-of-range BP rejected by server", async ({ page }) => {
    await fillMedicalForm(page, { ...VALID_MEDICAL, bpSystolic: "999" });
    await page.getByTestId("finish-btn").click();
    await expect(page.locator(".nhsuk-error-summary")).toBeVisible();
  });
});

// ---------------------------------------------------------------------------
test.describe("Full happy path", () => {
  test("completes full enrolment and shows thank-you page", async ({ page }) => {
    await page.goto("/person");
    await fillPersonForm(page, VALID_PERSON);
    await page.getByTestId("next-btn").click();
    await page.waitForURL(/\/medical/);

    await fillMedicalForm(page, VALID_MEDICAL);
    await page.getByTestId("finish-btn").click();
    await page.waitForURL(/\/thankyou/);

    await expect(page.locator(".nhsuk-panel--confirmation")).toBeVisible();
    await expect(page.getByTestId("enrol-another")).toBeVisible();
    await expect(page.getByTestId("go-to-dashboard")).toBeVisible();
  });

  test("navigating to medical directly redirects to person", async ({ page }) => {
    await page.goto("/medical");
    await expect(page).toHaveURL(/\/person/);
  });
});

// ---------------------------------------------------------------------------
// Helpers

async function fillPersonForm(page, data) {
  await page.locator("#nhsNumber").fill(data.nhsNumber);
  await page.locator("#firstName").fill(data.firstName);
  await page.locator("#lastName").fill(data.lastName);
  await page.locator("#email").fill(data.email);
  await page.locator("#dobDay").fill(data.dobDay);
  await page.locator("#dobMonth").fill(data.dobMonth);
  await page.locator("#dobYear").fill(data.dobYear);
  await page
    .locator(`input[name="gender"][value="${data.gender}"]`)
    .check();
}

async function fillMedicalForm(page, data) {
  await page.locator("#bpSystolic").fill(data.bpSystolic);
  await page.locator("#bpDiastolic").fill(data.bpDiastolic);
  await page
    .locator(`input[name="treatment"][value="${data.treatment}"]`)
    .check();
  if (data.sideEffects) {
    await page.locator("#sideEffects").fill(data.sideEffects);
  }
}
