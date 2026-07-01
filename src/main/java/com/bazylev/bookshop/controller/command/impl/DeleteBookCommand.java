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

public class DeleteBookCommand implements Command {

  private static final Logger LOGGER = LogManager.getLogger(DeleteBookCommand.class);

  private final BookService bookService;

  public DeleteBookCommand() {
    this.bookService = new BookServiceImpl();
  }

  @Override
  public NavigationResult execute(HttpServletRequest request, HttpServletResponse response) {
    try {
      long id = Long.parseLong(request.getParameter("id"));
      bookService.deleteBook(id);
    } catch (ServiceException | NumberFormatException e) {
      LOGGER.warn("DeleteBook failed: {}", e.getMessage());
    }
    return NavigationResult.redirect(request.getContextPath() + "/controller?action=list_books");
  }
}
