package com.nhstrial.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Represents a trial participant. NHS number is PII — never include it in log output. */
public class Person {

  private int id;
  private LocalDateTime createdAt;
  private String nhsNumber; // PII — do not log
  private String firstName;
  private String lastName;
  private String email;
  private LocalDate dob;
  private String gender;

  public Person() {}

  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }

  public String getNhsNumber() {
    return nhsNumber;
  }

  public void setNhsNumber(String nhsNumber) {
    this.nhsNumber = nhsNumber;
  }

  public String getFirstName() {
    return firstName;
  }

  public void setFirstName(String firstName) {
    this.firstName = firstName;
  }

  public String getLastName() {
    return lastName;
  }

  public void setLastName(String lastName) {
    this.lastName = lastName;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public LocalDate getDob() {
    return dob;
  }

  public void setDob(LocalDate dob) {
    this.dob = dob;
  }

  public String getGender() {
    return gender;
  }

  public void setGender(String gender) {
    this.gender = gender;
  }

  /** NHS number deliberately excluded to prevent accidental PII leakage in logs. */
  @Override
  public String toString() {
    return "Person{id=" + id + ", name=" + firstName + " " + lastName + ", gender=" + gender + "}";
  }
}
