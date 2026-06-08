package com.bazylev.bookshop.service;

import com.bazylev.bookshop.entity.Book;
import com.bazylev.bookshop.exception.ServiceException;
import java.math.BigDecimal;
import java.util.List;

public interface BookService {

  Book findById(long id) throws ServiceException;

  List<Book> findAll() throws ServiceException;

  Book addBook(String title, String author, String genre,
      BigDecimal price, int stockQuantity) throws ServiceException;

  void updateBook(Book book) throws ServiceException;

  void deleteBook(long id) throws ServiceException;
}
