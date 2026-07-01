package com.bazylev.bookshop.controller.command.impl;

import com.bazylev.bookshop.controller.command.Command;
import com.bazylev.bookshop.controller.command.NavigationResult;
import com.bazylev.bookshop.exception.ServiceException;
import com.bazylev.bookshop.service.BookService;
import com.bazylev.bookshop.service.impl.BookServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AddBookCommand implements Command {

  private static final Logger LOGGER = LogManager.getLogger(AddBookCommand.class);

  private final BookService bookService;

  public AddBookCommand() {
    this.bookService = new BookServiceImpl();
  }

  @Override
  public NavigationResult execute(HttpServletRequest request, HttpServletResponse response) {
    try {
      String title  = request.getParameter("title");
      String author = request.getParameter("author");
      String genre  = request.getParameter("genre");
      BigDecimal price = new BigDecimal(request.getParameter("price"));
      int stock = Integer.parseInt(request.getParameter("stockQuantity"));
      bookService.addBook(title, author, genre, price, stock);
      return NavigationResult.redirect(
          request.getContextPath() + "/controller?action=list_books");
    } catch (ServiceException | NumberFormatException e) {
      LOGGER.warn("AddBook failed: {}", e.getMessage());
      request.setAttribute("errorMessage", e.getMessage());
      return NavigationResult.forward("/WEB-INF/jsp/book-form.jsp");
    }
  }
}
