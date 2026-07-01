package com.bazylev.bookshop.controller.command;

public final class NavigationResult {

  private final String path;
  private final boolean redirect;

  private NavigationResult(String path, boolean redirect) {
    this.path = path;
    this.redirect = redirect;
  }

  public static NavigationResult forward(String path) {
    return new NavigationResult(path, false);
  }

  public static NavigationResult redirect(String path) {
    return new NavigationResult(path, true);
  }

  public String getPath() { return path; }

  public boolean isRedirect() { return redirect; }
}
