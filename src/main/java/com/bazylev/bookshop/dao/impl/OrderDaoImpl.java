package com.bazylev.bookshop.dao.impl;

import com.bazylev.bookshop.dao.OrderDao;
import com.bazylev.bookshop.entity.BookOrder;
import com.bazylev.bookshop.entity.OrderStatus;
import com.bazylev.bookshop.exception.DaoException;
import com.bazylev.bookshop.util.ConnectionPool;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class OrderDaoImpl implements OrderDao {

  private static final Logger LOGGER = LogManager.getLogger(OrderDaoImpl.class);

  private static final String FIND_BY_ID =
      "SELECT o.id, o.user_id, o.book_id, b.title AS book_title, "
          + "o.quantity, o.total_price, o.status, o.created_at "
          + "FROM orders o JOIN books b ON o.book_id = b.id WHERE o.id = ?";
  private static final String FIND_ALL =
      "SELECT o.id, o.user_id, o.book_id, b.title AS book_title, "
          + "o.quantity, o.total_price, o.status, o.created_at "
          + "FROM orders o JOIN books b ON o.book_id = b.id ORDER BY o.created_at DESC";
  private static final String FIND_BY_USER =
      "SELECT o.id, o.user_id, o.book_id, b.title AS book_title, "
          + "o.quantity, o.total_price, o.status, o.created_at "
          + "FROM orders o JOIN books b ON o.book_id = b.id "
          + "WHERE o.user_id = ? ORDER BY o.created_at DESC";
  private static final String CREATE =
      "INSERT INTO orders(user_id, book_id, quantity, total_price, status) VALUES(?, ?, ?, ?, ?)";
  private static final String UPDATE_STATUS =
      "UPDATE orders SET status = ? WHERE id = ?";
  private static final String DELETE = "DELETE FROM orders WHERE id = ?";

  @Override
  public Optional<BookOrder> findById(long id) throws DaoException {
    try (var connection = ConnectionPool.getInstance().getConnection();
        PreparedStatement ps = connection.prepareStatement(FIND_BY_ID)) {
      ps.setLong(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return Optional.of(mapRow(rs));
        }
      }
    } catch (SQLException e) {
      LOGGER.error("findById order failed for id={}", id, e);
      throw new DaoException("findById order failed", e);
    }
    return Optional.empty();
  }

  @Override
  public List<BookOrder> findAll() throws DaoException {
    List<BookOrder> orders = new ArrayList<>();
    try (var connection = ConnectionPool.getInstance().getConnection();
        PreparedStatement ps = connection.prepareStatement(FIND_ALL);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        orders.add(mapRow(rs));
      }
    } catch (SQLException e) {
      LOGGER.error("findAll orders failed", e);
      throw new DaoException("findAll orders failed", e);
    }
    return orders;
  }

  @Override
  public List<BookOrder> findByUserId(long userId) throws DaoException {
    List<BookOrder> orders = new ArrayList<>();
    try (var connection = ConnectionPool.getInstance().getConnection();
        PreparedStatement ps = connection.prepareStatement(FIND_BY_USER)) {
      ps.setLong(1, userId);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          orders.add(mapRow(rs));
        }
      }
    } catch (SQLException e) {
      LOGGER.error("findByUserId orders failed for userId={}", userId, e);
      throw new DaoException("findByUserId orders failed", e);
    }
    return orders;
  }

  @Override
  public void create(BookOrder order) throws DaoException {
    try (var connection = ConnectionPool.getInstance().getConnection();
        PreparedStatement ps = connection.prepareStatement(CREATE, Statement.RETURN_GENERATED_KEYS)) {
      ps.setLong(1, order.getUserId());
      ps.setLong(2, order.getBookId());
      ps.setInt(3, order.getQuantity());
      ps.setBigDecimal(4, order.getTotalPrice());
      ps.setString(5, order.getStatus().name());
      ps.executeUpdate();
      try (ResultSet keys = ps.getGeneratedKeys()) {
        if (keys.next()) {
          order.setId(keys.getLong(1));
        }
      }
    } catch (SQLException e) {
      LOGGER.error("create order failed", e);
      throw new DaoException("create order failed", e);
    }
  }

  @Override
  public void updateStatus(long orderId, String status) throws DaoException {
    try (var connection = ConnectionPool.getInstance().getConnection();
        PreparedStatement ps = connection.prepareStatement(UPDATE_STATUS)) {
      ps.setString(1, status);
      ps.setLong(2, orderId);
      ps.executeUpdate();
    } catch (SQLException e) {
      LOGGER.error("updateStatus order failed for orderId={}", orderId, e);
      throw new DaoException("updateStatus order failed", e);
    }
  }

  @Override
  public void delete(long id) throws DaoException {
    try (var connection = ConnectionPool.getInstance().getConnection();
        PreparedStatement ps = connection.prepareStatement(DELETE)) {
      ps.setLong(1, id);
      ps.executeUpdate();
    } catch (SQLException e) {
      LOGGER.error("delete order failed for id={}", id, e);
      throw new DaoException("delete order failed", e);
    }
  }

  private BookOrder mapRow(ResultSet rs) throws SQLException {
    BookOrder order = new BookOrder();
    order.setId(rs.getLong("id"));
    order.setUserId(rs.getLong("user_id"));
    order.setBookId(rs.getLong("book_id"));
    order.setBookTitle(rs.getString("book_title"));
    order.setQuantity(rs.getInt("quantity"));
    order.setTotalPrice(rs.getBigDecimal("total_price"));
    order.setStatus(OrderStatus.valueOf(rs.getString("status")));
    Timestamp ts = rs.getTimestamp("created_at");
    if (ts != null) {
      order.setCreatedAt(ts.toLocalDateTime());
    }
    return order;
  }
}
