package com.bazylev.bookshop.controller.command.impl;

import com.bazylev.bookshop.controller.command.Command;
import com.bazylev.bookshop.controller.command.NavigationResult;
import com.bazylev.bookshop.exception.ServiceException;
import com.bazylev.bookshop.service.BookService;
import com.bazylev.bookshop.service.impl.BookServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ShowBookFormCommand implements Command {

  private static final Logger LOGGER = LogManager.getLogger(ShowBookFormCommand.class);

  private final BookService bookService;

  public ShowBookFormCommand() {
    this.bookService = new BookServiceImpl();
  }

  @Override
  public NavigationResult execute(HttpServletRequest request, HttpServletResponse response) {
    String idParam = request.getParameter("id");
    if (idParam != null && !idParam.isBlank()) {
      try {
        request.setAttribute("book", bookService.findById(Long.parseLong(idParam)));
      } catch (ServiceException | NumberFormatException e) {
        LOGGER.warn("Could not load book for editing id={}", idParam, e);
        request.setAttribute("errorMessage", "Book not found");
      }
    }
    return NavigationResult.forward("/WEB-INF/jsp/book-form.jsp");
  }
}
