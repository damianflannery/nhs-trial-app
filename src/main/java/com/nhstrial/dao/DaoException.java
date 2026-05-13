package com.nhstrial.dao;

/** Wraps checked SQLExceptions so callers above the DAO layer need not declare them. */
public class DaoException extends RuntimeException {

  public DaoException(String message, Throwable cause) {
    super(message, cause);
  }
}
