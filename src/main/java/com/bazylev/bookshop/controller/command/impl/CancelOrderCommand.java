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

public class CancelOrderCommand implements Command {

  private static final Logger LOGGER = LogManager.getLogger(CancelOrderCommand.class);

  private final OrderService orderService;

  public CancelOrderCommand() {
    this.orderService = new OrderServiceImpl();
  }

  @Override
  public NavigationResult execute(HttpServletRequest request, HttpServletResponse response) {
    User currentUser = (User) request.getSession().getAttribute("currentUser");
    try {
      long orderId = Long.parseLong(request.getParameter("orderId"));
      orderService.cancelOrder(orderId, currentUser.getId());
    } catch (ServiceException | NumberFormatException e) {
      LOGGER.warn("CancelOrder failed: {}", e.getMessage());
    }
    return NavigationResult.redirect(request.getContextPath() + "/controller?action=list_orders");
  }
}
