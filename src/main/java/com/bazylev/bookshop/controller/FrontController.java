package com.bazylev.bookshop.controller;

import com.bazylev.bookshop.controller.command.Command;
import com.bazylev.bookshop.controller.command.CommandFactory;
import com.bazylev.bookshop.controller.command.NavigationResult;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@WebServlet("/controller")
public class FrontController extends HttpServlet {

  private static final Logger LOGGER = LogManager.getLogger(FrontController.class);
  private static final String PARAM_ACTION = "action";

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    processRequest(request, response);
  }

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    processRequest(request, response);
  }

  private void processRequest(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    String action = request.getParameter(PARAM_ACTION);
    LOGGER.debug("Dispatching action={}", action);
    Command command = CommandFactory.of(action);
    NavigationResult result = command.execute(request, response);
    if (result.isRedirect()) {
      response.sendRedirect(result.getPath());
    } else {
      request.getRequestDispatcher(result.getPath()).forward(request, response);
    }
  }
}
