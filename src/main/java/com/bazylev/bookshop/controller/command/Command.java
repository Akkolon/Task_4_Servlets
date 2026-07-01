package com.bazylev.bookshop.controller.command;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface Command {
  NavigationResult execute(HttpServletRequest request, HttpServletResponse response);
}
