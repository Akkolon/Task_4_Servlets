package com.bazylev.bookshop.controller.command.impl;

import com.bazylev.bookshop.controller.command.Command;
import com.bazylev.bookshop.controller.command.NavigationResult;
import com.bazylev.bookshop.entity.User;
import com.bazylev.bookshop.exception.ServiceException;
import com.bazylev.bookshop.service.AuthenticationService;
import com.bazylev.bookshop.service.impl.AuthenticationServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SignInCommand implements Command {

  private static final Logger LOGGER = LogManager.getLogger(SignInCommand.class);

  private final AuthenticationService authService;

  public SignInCommand() {
    this.authService = new AuthenticationServiceImpl();
  }

  @Override
  public NavigationResult execute(HttpServletRequest request, HttpServletResponse response) {
    String username = request.getParameter("username");
    String password = request.getParameter("password");
    try {
      User user = authService.signIn(username, password);
      HttpSession session = request.getSession(true);
      session.setAttribute("currentUser", user);
      return NavigationResult.redirect(request.getContextPath() + "/controller?action=list_books");
    } catch (ServiceException e) {
      LOGGER.warn("Sign-in failed for username={}: {}", username, e.getMessage());
      request.setAttribute("errorMessage", e.getMessage());
      return NavigationResult.forward("/WEB-INF/jsp/sign-in.jsp");
    }
  }
}
