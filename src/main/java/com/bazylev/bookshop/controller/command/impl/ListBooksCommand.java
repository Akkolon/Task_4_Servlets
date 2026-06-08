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

public class ListBooksCommand implements Command {

  private static final Logger LOGGER = LogManager.getLogger(ListBooksCommand.class);

  private final BookService bookService;

  public ListBooksCommand() {
    this.bookService = new BookServiceImpl();
  }

  @Override
  public NavigationResult execute(HttpServletRequest request, HttpServletResponse response) {
    try {
      request.setAttribute("books", bookService.findAll());
    } catch (ServiceException e) {
      LOGGER.error("Failed to load books", e);
      request.setAttribute("errorMessage", "Failed to load the book catalogue");
    }
    return NavigationResult.forward("/WEB-INF/jsp/books.jsp");
  }
}
