package com.bazylev.bookshop.dao;

import com.bazylev.bookshop.entity.Book;
import com.bazylev.bookshop.exception.DaoException;
import java.util.List;
import java.util.Optional;

public interface BookDao {

  Optional<Book> findById(long id) throws DaoException;

  List<Book> findAll() throws DaoException;

  List<Book> findByGenre(String genre) throws DaoException;

  void create(Book book) throws DaoException;

  void update(Book book) throws DaoException;

  void delete(long id) throws DaoException;
}
