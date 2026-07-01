package com.bazylev.bookshop.service;

import com.bazylev.bookshop.validator.InputValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class InputValidatorTest {

  @Test
  @DisplayName("isValidText returns true for normal text")
  void isValidText_normalText_returnsTrue() {
    assertTrue(InputValidator.isValidText("Hello World"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "   "})
  @DisplayName("isValidText returns false for blank or empty strings")
  void isValidText_blankOrEmpty_returnsFalse(String value) {
    assertFalse(InputValidator.isValidText(value));
  }

  @Test
  @DisplayName("isValidText returns false for null")
  void isValidText_null_returnsFalse() {
    assertFalse(InputValidator.isValidText(null));
  }

  @ParameterizedTest
  @ValueSource(strings = {"user@example.com", "first.last+tag@domain.co.uk"})
  @DisplayName("isValidEmail returns true for valid emails")
  void isValidEmail_validEmails_returnsTrue(String email) {
    assertTrue(InputValidator.isValidEmail(email));
  }

  @ParameterizedTest
  @ValueSource(strings = {"notanemail", "@missing.com", "missing@", ""})
  @DisplayName("isValidEmail returns false for invalid emails")
  void isValidEmail_invalidEmails_returnsFalse(String email) {
    assertFalse(InputValidator.isValidEmail(email));
  }

  @Test
  @DisplayName("isPositive returns true for positive value")
  void isPositive_positiveValue_returnsTrue() {
    assertTrue(InputValidator.isPositive(BigDecimal.valueOf(0.01)));
  }

  @Test
  @DisplayName("isPositive returns false for zero")
  void isPositive_zero_returnsFalse() {
    assertFalse(InputValidator.isPositive(BigDecimal.ZERO));
  }

  @Test
  @DisplayName("isPositive returns false for negative value")
  void isPositive_negative_returnsFalse() {
    assertFalse(InputValidator.isPositive(BigDecimal.valueOf(-5)));
  }

  @Test
  @DisplayName("isValidQuantity returns true for 1 and above")
  void isValidQuantity_positiveQty_returnsTrue() {
    assertTrue(InputValidator.isValidQuantity(1));
    assertTrue(InputValidator.isValidQuantity(100));
  }

  @Test
  @DisplayName("isValidQuantity returns false for zero")
  void isValidQuantity_zero_returnsFalse() {
    assertFalse(InputValidator.isValidQuantity(0));
  }
}
