package com.bazylev.bookshop.controller.command.impl;

import com.bazylev.bookshop.controller.command.Command;
import com.bazylev.bookshop.controller.command.NavigationResult;
import com.bazylev.bookshop.entity.Book;
import com.bazylev.bookshop.exception.ServiceException;
import com.bazylev.bookshop.service.BookService;
import com.bazylev.bookshop.service.impl.BookServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EditBookCommand implements Command {

  private static final Logger LOGGER = LogManager.getLogger(EditBookCommand.class);

  private final BookService bookService;

  public EditBookCommand() {
    this.bookService = new BookServiceImpl();
  }

  @Override
  public NavigationResult execute(HttpServletRequest request, HttpServletResponse response) {
    try {
      long id = Long.parseLong(request.getParameter("id"));
      Book book = bookService.findById(id);
      book.setTitle(request.getParameter("title"));
      book.setAuthor(request.getParameter("author"));
      book.setGenre(request.getParameter("genre"));
      book.setPrice(new BigDecimal(request.getParameter("price")));
      book.setStockQuantity(Integer.parseInt(request.getParameter("stockQuantity")));
      bookService.updateBook(book);
      return NavigationResult.redirect(
          request.getContextPath() + "/controller?action=list_books");
    } catch (ServiceException | NumberFormatException e) {
      LOGGER.warn("EditBook failed: {}", e.getMessage());
      request.setAttribute("errorMessage", e.getMessage());
      return NavigationResult.forward("/WEB-INF/jsp/book-form.jsp");
    }
  }
}
