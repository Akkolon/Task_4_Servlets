package com.bazylev.bookshop.dao.impl;

import com.bazylev.bookshop.dao.UserDao;
import com.bazylev.bookshop.entity.User;
import com.bazylev.bookshop.entity.UserRole;
import com.bazylev.bookshop.exception.DaoException;
import com.bazylev.bookshop.util.ConnectionPool;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class UserDaoImpl implements UserDao {

  private static final Logger LOGGER = LogManager.getLogger(UserDaoImpl.class);

  private static final String FIND_BY_ID =
      "SELECT id, username, email, password_hash, role FROM users WHERE id = ?";
  private static final String FIND_BY_USERNAME =
      "SELECT id, username, email, password_hash, role FROM users WHERE username = ?";
  private static final String FIND_ALL =
      "SELECT id, username, email, password_hash, role FROM users";
  private static final String CREATE =
      "INSERT INTO users(username, email, password_hash, role) VALUES(?, ?, ?, ?)";
  private static final String UPDATE =
      "UPDATE users SET username = ?, email = ?, password_hash = ?, role = ? WHERE id = ?";
  private static final String DELETE = "DELETE FROM users WHERE id = ?";

  @Override
  public Optional<User> findById(long id) throws DaoException {
    try (var connection = ConnectionPool.getInstance().getConnection();
        PreparedStatement ps = connection.prepareStatement(FIND_BY_ID)) {
      ps.setLong(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return Optional.of(mapRow(rs));
        }
      }
    } catch (SQLException e) {
      LOGGER.error("findById failed for id={}", id, e);
      throw new DaoException("findById failed", e);
    }
    return Optional.empty();
  }

  @Override
  public Optional<User> findByUsername(String username) throws DaoException {
    try (var connection = ConnectionPool.getInstance().getConnection();
        PreparedStatement ps = connection.prepareStatement(FIND_BY_USERNAME)) {
      ps.setString(1, username);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return Optional.of(mapRow(rs));
        }
      }
    } catch (SQLException e) {
      LOGGER.error("findByUsername failed for username={}", username, e);
      throw new DaoException("findByUsername failed", e);
    }
    return Optional.empty();
  }

  @Override
  public List<User> findAll() throws DaoException {
    List<User> users = new ArrayList<>();
    try (var connection = ConnectionPool.getInstance().getConnection();
        PreparedStatement ps = connection.prepareStatement(FIND_ALL);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        users.add(mapRow(rs));
      }
    } catch (SQLException e) {
      LOGGER.error("findAll users failed", e);
      throw new DaoException("findAll failed", e);
    }
    return users;
  }

  @Override
  public void create(User user) throws DaoException {
    try (var connection = ConnectionPool.getInstance().getConnection();
        PreparedStatement ps = connection.prepareStatement(CREATE, Statement.RETURN_GENERATED_KEYS)) {
      ps.setString(1, user.getUsername());
      ps.setString(2, user.getEmail());
      ps.setString(3, user.getPasswordHash());
      ps.setString(4, user.getRole().name());
      ps.executeUpdate();
      try (ResultSet keys = ps.getGeneratedKeys()) {
        if (keys.next()) {
          user.setId(keys.getLong(1));
        }
      }
    } catch (SQLException e) {
      LOGGER.error("create user failed for username={}", user.getUsername(), e);
      throw new DaoException("create user failed", e);
    }
  }

  @Override
  public void update(User user) throws DaoException {
    try (var connection = ConnectionPool.getInstance().getConnection();
        PreparedStatement ps = connection.prepareStatement(UPDATE)) {
      ps.setString(1, user.getUsername());
      ps.setString(2, user.getEmail());
      ps.setString(3, user.getPasswordHash());
      ps.setString(4, user.getRole().name());
      ps.setLong(5, user.getId());
      ps.executeUpdate();
    } catch (SQLException e) {
      LOGGER.error("update user failed for id={}", user.getId(), e);
      throw new DaoException("update user failed", e);
    }
  }

  @Override
  public void delete(long id) throws DaoException {
    try (var connection = ConnectionPool.getInstance().getConnection();
        PreparedStatement ps = connection.prepareStatement(DELETE)) {
      ps.setLong(1, id);
      ps.executeUpdate();
    } catch (SQLException e) {
      LOGGER.error("delete user failed for id={}", id, e);
      throw new DaoException("delete user failed", e);
    }
  }

  private User mapRow(ResultSet rs) throws SQLException {
    User user = new User();
    user.setId(rs.getLong("id"));
    user.setUsername(rs.getString("username"));
    user.setEmail(rs.getString("email"));
    user.setPasswordHash(rs.getString("password_hash"));
    user.setRole(UserRole.valueOf(rs.getString("role")));
    return user;
  }
}
