package com.bazylev.bookshop.controller.command.impl;

import com.bazylev.bookshop.controller.command.Command;
import com.bazylev.bookshop.controller.command.NavigationResult;
import com.bazylev.bookshop.exception.ServiceException;
import com.bazylev.bookshop.service.OrderService;
import com.bazylev.bookshop.service.impl.OrderServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ConfirmOrderCommand implements Command {

  private static final Logger LOGGER = LogManager.getLogger(ConfirmOrderCommand.class);

  private final OrderService orderService;

  public ConfirmOrderCommand() {
    this.orderService = new OrderServiceImpl();
  }

  @Override
  public NavigationResult execute(HttpServletRequest request, HttpServletResponse response) {
    try {
      long orderId = Long.parseLong(request.getParameter("orderId"));
      orderService.confirmOrder(orderId);
    } catch (ServiceException | NumberFormatException e) {
      LOGGER.warn("ConfirmOrder failed: {}", e.getMessage());
    }
    return NavigationResult.redirect(request.getContextPath() + "/controller?action=list_orders");
  }
}
