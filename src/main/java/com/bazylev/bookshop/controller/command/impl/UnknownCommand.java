package com.bazylev.bookshop.controller.command.impl;

import com.bazylev.bookshop.controller.command.Command;
import com.bazylev.bookshop.controller.command.NavigationResult;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class UnknownCommand implements Command {

  @Override
  public NavigationResult execute(HttpServletRequest request, HttpServletResponse response) {
    request.setAttribute("errorMessage", "Unknown action requested");
    return NavigationResult.forward("/WEB-INF/jsp/error.jsp");
  }
}
