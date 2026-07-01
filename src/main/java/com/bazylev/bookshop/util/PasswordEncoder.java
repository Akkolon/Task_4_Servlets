package com.bazylev.bookshop.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public final class PasswordEncoder {

  private static final String ALGORITHM = "SHA-256";

  private PasswordEncoder() {}

  public static String encode(String plainPassword) {
    try {
      MessageDigest digest = MessageDigest.getInstance(ALGORITHM);
      byte[] hash = digest.digest(plainPassword.getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(hash);
    } catch (NoSuchAlgorithmException e) {
      throw new RuntimeException("SHA-256 algorithm not available", e);
    }
  }

  public static boolean matches(String plainPassword, String hash) {
    return encode(plainPassword).equals(hash);
  }
}
