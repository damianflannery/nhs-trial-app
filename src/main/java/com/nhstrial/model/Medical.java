package com.nhstrial.model;

import java.time.LocalDateTime;

/** Clinical measurements for a trial participant. */
public class Medical {

  private int id;
  private int personId;
  private LocalDateTime createdAt;
  private int bpSystolic;
  private int bpDiastolic;
  private String treatment;
  private String sideEffects;

  public Medical() {}

  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public int getPersonId() {
    return personId;
  }

  public void setPersonId(int personId) {
    this.personId = personId;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }

  public int getBpSystolic() {
    return bpSystolic;
  }

  public void setBpSystolic(int bpSystolic) {
    this.bpSystolic = bpSystolic;
  }

  public int getBpDiastolic() {
    return bpDiastolic;
  }

  public void setBpDiastolic(int bpDiastolic) {
    this.bpDiastolic = bpDiastolic;
  }

  public String getTreatment() {
    return treatment;
  }

  public void setTreatment(String treatment) {
    this.treatment = treatment;
  }

  public String getSideEffects() {
    return sideEffects;
  }

  public void setSideEffects(String sideEffects) {
    this.sideEffects = sideEffects;
  }

  @Override
  public String toString() {
    return "Medical{id="
        + id
        + ", personId="
        + personId
        + ", bpSystolic="
        + bpSystolic
        + ", bpDiastolic="
        + bpDiastolic
        + ", treatment='"
        + treatment
        + "'}";
  }
}
