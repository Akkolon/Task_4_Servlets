package com.bazylev.bookshop.controller.command.impl;

import com.bazylev.bookshop.controller.command.Command;
import com.bazylev.bookshop.controller.command.NavigationResult;
import com.bazylev.bookshop.entity.User;
import com.bazylev.bookshop.entity.UserRole;
import com.bazylev.bookshop.exception.ServiceException;
import com.bazylev.bookshop.service.OrderService;
import com.bazylev.bookshop.service.impl.OrderServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ListOrdersCommand implements Command {

  private static final Logger LOGGER = LogManager.getLogger(ListOrdersCommand.class);

  private final OrderService orderService;

  public ListOrdersCommand() {
    this.orderService = new OrderServiceImpl();
  }

  @Override
  public NavigationResult execute(HttpServletRequest request, HttpServletResponse response) {
    User currentUser = (User) request.getSession().getAttribute("currentUser");
    try {
      if (currentUser.getRole() == UserRole.ADMIN) {
        request.setAttribute("orders", orderService.findAll());
      } else {
        request.setAttribute("orders", orderService.findByUserId(currentUser.getId()));
      }
    } catch (ServiceException e) {
      LOGGER.error("Failed to load orders", e);
      request.setAttribute("errorMessage", "Failed to load orders");
    }
    return NavigationResult.forward("/WEB-INF/jsp/orders.jsp");
  }
}
