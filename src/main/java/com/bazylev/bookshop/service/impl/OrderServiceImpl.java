package com.bazylev.bookshop.service.impl;

import com.bazylev.bookshop.dao.BookDao;
import com.bazylev.bookshop.dao.OrderDao;
import com.bazylev.bookshop.dao.impl.BookDaoImpl;
import com.bazylev.bookshop.dao.impl.OrderDaoImpl;
import com.bazylev.bookshop.entity.Book;
import com.bazylev.bookshop.entity.BookOrder;
import com.bazylev.bookshop.entity.OrderStatus;
import com.bazylev.bookshop.exception.DaoException;
import com.bazylev.bookshop.exception.ServiceException;
import com.bazylev.bookshop.service.OrderService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class OrderServiceImpl implements OrderService {

  private static final Logger LOGGER = LogManager.getLogger(OrderServiceImpl.class);

  private final OrderDao orderDao;
  private final BookDao bookDao;

  public OrderServiceImpl() {
    this.orderDao = new OrderDaoImpl();
    this.bookDao = new BookDaoImpl();
  }

  OrderServiceImpl(OrderDao orderDao, BookDao bookDao) {
    this.orderDao = orderDao;
    this.bookDao = bookDao;
  }

  @Override
  public List<BookOrder> findAll() throws ServiceException {
    try {
      return orderDao.findAll();
    } catch (DaoException e) {
      LOGGER.error("findAll orders failed", e);
      throw new ServiceException("Failed to load orders", e);
    }
  }

  @Override
  public List<BookOrder> findByUserId(long userId) throws ServiceException {
    try {
      return orderDao.findByUserId(userId);
    } catch (DaoException e) {
      LOGGER.error("findByUserId orders failed for userId={}", userId, e);
      throw new ServiceException("Failed to load user orders", e);
    }
  }

  @Override
  public BookOrder placeOrder(long userId, long bookId, int quantity) throws ServiceException {
    if (quantity <= 0) {
      throw new ServiceException("Quantity must be at least 1");
    }
    try {
      Optional<Book> bookOpt = bookDao.findById(bookId);
      if (bookOpt.isEmpty()) {
        throw new ServiceException("Book not found: id=" + bookId);
      }
      Book book = bookOpt.get();
      if (book.getStockQuantity() < quantity) {
        throw new ServiceException("Insufficient stock for book: " + book.getTitle());
      }
      BigDecimal totalPrice = book.getPrice().multiply(BigDecimal.valueOf(quantity));
      BookOrder order = new BookOrder();
      order.setUserId(userId);
      order.setBookId(bookId);
      order.setQuantity(quantity);
      order.setTotalPrice(totalPrice);
      order.setStatus(OrderStatus.PENDING);

      book.setStockQuantity(book.getStockQuantity() - quantity);
      bookDao.update(book);
      orderDao.create(order);
      LOGGER.info("Order placed: userId={}, bookId={}, qty={}", userId, bookId, quantity);
      return order;
    } catch (DaoException e) {
      LOGGER.error("placeOrder failed for userId={}, bookId={}", userId, bookId, e);
      throw new ServiceException("Failed to place order", e);
    }
  }

  @Override
  public void cancelOrder(long orderId, long userId) throws ServiceException {
    try {
      Optional<BookOrder> orderOpt = orderDao.findById(orderId);
      if (orderOpt.isEmpty()) {
        throw new ServiceException("Order not found: id=" + orderId);
      }
      BookOrder order = orderOpt.get();
      if (order.getUserId() != userId) {
        throw new ServiceException("Order does not belong to the requesting user");
      }
      if (order.getStatus() == OrderStatus.CANCELLED) {
        throw new ServiceException("Order is already cancelled");
      }
      orderDao.updateStatus(orderId, OrderStatus.CANCELLED.name());

      Optional<Book> bookOpt = bookDao.findById(order.getBookId());
      if (bookOpt.isPresent()) {
        Book book = bookOpt.get();
        book.setStockQuantity(book.getStockQuantity() + order.getQuantity());
        bookDao.update(book);
      }
      LOGGER.info("Order cancelled: orderId={}", orderId);
    } catch (DaoException e) {
      LOGGER.error("cancelOrder failed for orderId={}", orderId, e);
      throw new ServiceException("Failed to cancel order", e);
    }
  }

  @Override
  public void confirmOrder(long orderId) throws ServiceException {
    try {
      Optional<BookOrder> orderOpt = orderDao.findById(orderId);
      if (orderOpt.isEmpty()) {
        throw new ServiceException("Order not found: id=" + orderId);
      }
      orderDao.updateStatus(orderId, OrderStatus.CONFIRMED.name());
      LOGGER.info("Order confirmed: orderId={}", orderId);
    } catch (DaoException e) {
      LOGGER.error("confirmOrder failed for orderId={}", orderId, e);
      throw new ServiceException("Failed to confirm order", e);
    }
  }
}
