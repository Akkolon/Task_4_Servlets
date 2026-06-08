package com.bazylev.bookshop.dao;

import com.bazylev.bookshop.entity.User;
import com.bazylev.bookshop.exception.DaoException;
import java.util.List;
import java.util.Optional;

public interface UserDao {
  Optional<User> findById(long id) throws DaoException;

  Optional<User> findByUsername(String username) throws DaoException;

  List<User> findAll() throws DaoException;

  void create(User user) throws DaoException;

  void update(User user) throws DaoException;

  void delete(long id) throws DaoException;
}
