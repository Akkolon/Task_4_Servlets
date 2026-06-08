package com.bazylev.bookshop.controller.command.impl;

import com.bazylev.bookshop.controller.command.Command;
import com.bazylev.bookshop.controller.command.NavigationResult;
import com.bazylev.bookshop.entity.User;
import com.bazylev.bookshop.exception.ServiceException;
import com.bazylev.bookshop.service.OrderService;
import com.bazylev.bookshop.service.impl.OrderServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PlaceOrderCommand implements Command {

  private static final Logger LOGGER = LogManager.getLogger(PlaceOrderCommand.class);

  private final OrderService orderService;

  public PlaceOrderCommand() {
    this.orderService = new OrderServiceImpl();
  }

  @Override
  public NavigationResult execute(HttpServletRequest request, HttpServletResponse response) {
    User currentUser = (User) request.getSession().getAttribute("currentUser");
    try {
      long bookId  = Long.parseLong(request.getParameter("bookId"));
      int quantity = Integer.parseInt(request.getParameter("quantity"));
      orderService.placeOrder(currentUser.getId(), bookId, quantity);
      return NavigationResult.redirect(
          request.getContextPath() + "/controller?action=list_orders");
    } catch (ServiceException | NumberFormatException e) {
      LOGGER.warn("PlaceOrder failed: {}", e.getMessage());
      request.setAttribute("errorMessage", e.getMessage());
      return NavigationResult.redirect(
          request.getContextPath() + "/controller?action=list_books");
    }
  }
}
