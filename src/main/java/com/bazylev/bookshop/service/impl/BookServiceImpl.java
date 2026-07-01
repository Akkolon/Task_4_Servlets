package com.bazylev.bookshop.service.impl;

import com.bazylev.bookshop.dao.BookDao;
import com.bazylev.bookshop.dao.impl.BookDaoImpl;
import com.bazylev.bookshop.entity.Book;
import com.bazylev.bookshop.exception.DaoException;
import com.bazylev.bookshop.exception.ServiceException;
import com.bazylev.bookshop.service.BookService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BookServiceImpl implements BookService {

  private static final Logger LOGGER = LogManager.getLogger(BookServiceImpl.class);

  private final BookDao bookDao;

  public BookServiceImpl() {
    this.bookDao = new BookDaoImpl();
  }

  BookServiceImpl(BookDao bookDao) {
    this.bookDao = bookDao;
  }

  @Override
  public Book findById(long id) throws ServiceException {
    try {
      Optional<Book> book = bookDao.findById(id);
      return book.orElseThrow(() -> new ServiceException("Book not found: id=" + id));
    } catch (DaoException e) {
      LOGGER.error("findById book failed for id={}", id, e);
      throw new ServiceException("Failed to find book", e);
    }
  }

  @Override
  public List<Book> findAll() throws ServiceException {
    try {
      return bookDao.findAll();
    } catch (DaoException e) {
      LOGGER.error("findAll books failed", e);
      throw new ServiceException("Failed to load books", e);
    }
  }

  @Override
  public Book addBook(String title, String author, String genre,
      BigDecimal price, int stockQuantity) throws ServiceException {
    validateBookFields(title, author, genre, price, stockQuantity);
    Book book = new Book();
    book.setTitle(title.strip());
    book.setAuthor(author.strip());
    book.setGenre(genre.strip());
    book.setPrice(price);
    book.setStockQuantity(stockQuantity);
    try {
      bookDao.create(book);
      LOGGER.info("Book added: {}", book.getTitle());
      return book;
    } catch (DaoException e) {
      LOGGER.error("addBook failed for title={}", title, e);
      throw new ServiceException("Failed to add book", e);
    }
  }

  @Override
  public void updateBook(Book book) throws ServiceException {
    if (book == null) {
      throw new ServiceException("Book must not be null");
    }
    validateBookFields(book.getTitle(), book.getAuthor(),
        book.getGenre(), book.getPrice(), book.getStockQuantity());
    try {
      bookDao.update(book);
      LOGGER.info("Book updated: id={}", book.getId());
    } catch (DaoException e) {
      LOGGER.error("updateBook failed for id={}", book.getId(), e);
      throw new ServiceException("Failed to update book", e);
    }
  }

  @Override
  public void deleteBook(long id) throws ServiceException {
    try {
      bookDao.delete(id);
      LOGGER.info("Book deleted: id={}", id);
    } catch (DaoException e) {
      LOGGER.error("deleteBook failed for id={}", id, e);
      throw new ServiceException("Failed to delete book", e);
    }
  }

  private void validateBookFields(String title, String author, String genre,
      BigDecimal price, int stockQuantity) throws ServiceException {
    if (title == null || title.isBlank()) {
      throw new ServiceException("Book title must not be empty");
    }
    if (author == null || author.isBlank()) {
      throw new ServiceException("Book author must not be empty");
    }
    if (genre == null || genre.isBlank()) {
      throw new ServiceException("Book genre must not be empty");
    }
    if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
      throw new ServiceException("Book price must be positive");
    }
    if (stockQuantity < 0) {
      throw new ServiceException("Stock quantity must not be negative");
    }
  }
}
