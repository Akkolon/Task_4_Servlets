package com.bazylev.bookshop.service.impl;

import com.bazylev.bookshop.dao.UserDao;
import com.bazylev.bookshop.dao.impl.UserDaoImpl;
import com.bazylev.bookshop.entity.User;
import com.bazylev.bookshop.entity.UserRole;
import com.bazylev.bookshop.exception.DaoException;
import com.bazylev.bookshop.exception.ServiceException;
import com.bazylev.bookshop.service.AuthenticationService;
import com.bazylev.bookshop.util.PasswordEncoder;
import java.util.Optional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AuthenticationServiceImpl implements AuthenticationService {

  private static final Logger LOGGER = LogManager.getLogger(AuthenticationServiceImpl.class);

  private final UserDao userDao;

  public AuthenticationServiceImpl() {
    this.userDao = new UserDaoImpl();
  }

  AuthenticationServiceImpl(UserDao userDao) {
    this.userDao = userDao;
  }

  @Override
  public User signIn(String username, String password) throws ServiceException {
    if (username == null || username.isBlank() || password == null || password.isBlank()) {
      throw new ServiceException("Username and password must not be empty");
    }
    try {
      Optional<User> found = userDao.findByUsername(username.strip());
      if (found.isEmpty() || !PasswordEncoder.matches(password, found.get().getPasswordHash())) {
        throw new ServiceException("Invalid username or password");
      }
      LOGGER.info("User signed in: {}", username);
      return found.get();
    } catch (DaoException e) {
      LOGGER.error("signIn failed for username={}", username, e);
      throw new ServiceException("Sign-in error", e);
    }
  }

  @Override
  public User signUp(String username, String email, String password) throws ServiceException {
    if (username == null || username.isBlank()
        || email == null || email.isBlank()
        || password == null || password.isBlank()) {
      throw new ServiceException("All fields are required for sign-up");
    }
    try {
      if (userDao.findByUsername(username.strip()).isPresent()) {
        throw new ServiceException("Username already taken: " + username);
      }
      User user = new User();
      user.setUsername(username.strip());
      user.setEmail(email.strip());
      user.setPasswordHash(PasswordEncoder.encode(password));
      user.setRole(UserRole.CLIENT);
      userDao.create(user);
      LOGGER.info("New user registered: {}", username);
      return user;
    } catch (DaoException e) {
      LOGGER.error("signUp failed for username={}", username, e);
      throw new ServiceException("Sign-up error", e);
    }
  }
}
