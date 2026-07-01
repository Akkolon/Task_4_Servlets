package com.bazylev.bookshop.dao.impl;

import com.bazylev.bookshop.dao.BookDao;
import com.bazylev.bookshop.entity.Book;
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

public class BookDaoImpl implements BookDao {

  private static final Logger LOGGER = LogManager.getLogger(BookDaoImpl.class);

  private static final String FIND_BY_ID =
      "SELECT id, title, author, genre, price, stock_quantity FROM books WHERE id = ?";
  private static final String FIND_ALL =
      "SELECT id, title, author, genre, price, stock_quantity FROM books ORDER BY title";
  private static final String FIND_BY_GENRE =
      "SELECT id, title, author, genre, price, stock_quantity FROM books WHERE genre = ? ORDER BY title";
  private static final String CREATE =
      "INSERT INTO books(title, author, genre, price, stock_quantity) VALUES(?, ?, ?, ?, ?)";
  private static final String UPDATE =
      "UPDATE books SET title = ?, author = ?, genre = ?, price = ?, stock_quantity = ? WHERE id = ?";
  private static final String DELETE = "DELETE FROM books WHERE id = ?";

  @Override
  public Optional<Book> findById(long id) throws DaoException {
    try (var connection = ConnectionPool.getInstance().getConnection();
        PreparedStatement ps = connection.prepareStatement(FIND_BY_ID)) {
      ps.setLong(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return Optional.of(mapRow(rs));
        }
      }
    } catch (SQLException e) {
      LOGGER.error("findById book failed for id={}", id, e);
      throw new DaoException("findById book failed", e);
    }
    return Optional.empty();
  }

  @Override
  public List<Book> findAll() throws DaoException {
    List<Book> books = new ArrayList<>();
    try (var connection = ConnectionPool.getInstance().getConnection();
        PreparedStatement ps = connection.prepareStatement(FIND_ALL);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        books.add(mapRow(rs));
      }
    } catch (SQLException e) {
      LOGGER.error("findAll books failed", e);
      throw new DaoException("findAll books failed", e);
    }
    return books;
  }

  @Override
  public List<Book> findByGenre(String genre) throws DaoException {
    List<Book> books = new ArrayList<>();
    try (var connection = ConnectionPool.getInstance().getConnection();
        PreparedStatement ps = connection.prepareStatement(FIND_BY_GENRE)) {
      ps.setString(1, genre);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          books.add(mapRow(rs));
        }
      }
    } catch (SQLException e) {
      LOGGER.error("findByGenre failed for genre={}", genre, e);
      throw new DaoException("findByGenre failed", e);
    }
    return books;
  }

  @Override
  public void create(Book book) throws DaoException {
    try (var connection = ConnectionPool.getInstance().getConnection();
        PreparedStatement ps = connection.prepareStatement(CREATE, Statement.RETURN_GENERATED_KEYS)) {
      ps.setString(1, book.getTitle());
      ps.setString(2, book.getAuthor());
      ps.setString(3, book.getGenre());
      ps.setBigDecimal(4, book.getPrice());
      ps.setInt(5, book.getStockQuantity());
      ps.executeUpdate();
      try (ResultSet keys = ps.getGeneratedKeys()) {
        if (keys.next()) {
          book.setId(keys.getLong(1));
        }
      }
    } catch (SQLException e) {
      LOGGER.error("create book failed for title={}", book.getTitle(), e);
      throw new DaoException("create book failed", e);
    }
  }

  @Override
  public void update(Book book) throws DaoException {
    try (var connection = ConnectionPool.getInstance().getConnection();
        PreparedStatement ps = connection.prepareStatement(UPDATE)) {
      ps.setString(1, book.getTitle());
      ps.setString(2, book.getAuthor());
      ps.setString(3, book.getGenre());
      ps.setBigDecimal(4, book.getPrice());
      ps.setInt(5, book.getStockQuantity());
      ps.setLong(6, book.getId());
      ps.executeUpdate();
    } catch (SQLException e) {
      LOGGER.error("update book failed for id={}", book.getId(), e);
      throw new DaoException("update book failed", e);
    }
  }

  @Override
  public void delete(long id) throws DaoException {
    try (var connection = ConnectionPool.getInstance().getConnection();
        PreparedStatement ps = connection.prepareStatement(DELETE)) {
      ps.setLong(1, id);
      ps.executeUpdate();
    } catch (SQLException e) {
      LOGGER.error("delete book failed for id={}", id, e);
      throw new DaoException("delete book failed", e);
    }
  }

  private Book mapRow(ResultSet rs) throws SQLException {
    Book book = new Book();
    book.setId(rs.getLong("id"));
    book.setTitle(rs.getString("title"));
    book.setAuthor(rs.getString("author"));
    book.setGenre(rs.getString("genre"));
    book.setPrice(rs.getBigDecimal("price"));
    book.setStockQuantity(rs.getInt("stock_quantity"));
    return book;
  }
}
