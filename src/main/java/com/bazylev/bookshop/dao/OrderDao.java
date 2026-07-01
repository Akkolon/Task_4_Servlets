package com.bazylev.bookshop.dao;

import com.bazylev.bookshop.entity.BookOrder;
import com.bazylev.bookshop.exception.DaoException;
import java.util.List;
import java.util.Optional;

public interface OrderDao {

  Optional<BookOrder> findById(long id) throws DaoException;

  List<BookOrder> findAll() throws DaoException;

  List<BookOrder> findByUserId(long userId) throws DaoException;

  void create(BookOrder order) throws DaoException;

  void updateStatus(long orderId, String status) throws DaoException;

  void delete(long id) throws DaoException;
}
