package com.bazylev.bookshop.validator;

import java.math.BigDecimal;
import java.util.regex.Pattern;

public final class InputValidator {

  private static final Pattern EMAIL_PATTERN =
      Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[\\w.]{2,}$");
  private static final int MAX_LENGTH = 255;

  private InputValidator() {}

  public static boolean isValidText(String value) {
    return value != null && !value.isBlank() && value.strip().length() <= MAX_LENGTH;
  }

  public static boolean isValidEmail(String email) {
    return email != null && EMAIL_PATTERN.matcher(email.strip()).matches();
  }

  public static boolean isPositive(BigDecimal value) {
    return value != null && value.compareTo(BigDecimal.ZERO) > 0;
  }

  public static boolean isValidQuantity(int quantity) {
    return quantity >= 1;
  }
}
