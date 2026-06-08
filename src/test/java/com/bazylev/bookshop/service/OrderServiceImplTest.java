package com.bazylev.bookshop.service;

import com.bazylev.bookshop.dao.BookDao;
import com.bazylev.bookshop.dao.OrderDao;
import com.bazylev.bookshop.entity.Book;
import com.bazylev.bookshop.entity.BookOrder;
import com.bazylev.bookshop.entity.OrderStatus;
import com.bazylev.bookshop.exception.DaoException;
import com.bazylev.bookshop.exception.ServiceException;
import com.bazylev.bookshop.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

  @Mock
  private OrderDao orderDao;

  @Mock
  private BookDao bookDao;

  private OrderService orderService;

  @BeforeEach
  void setUp() {
    orderService = new OrderServiceImpl(orderDao, bookDao);
  }

  @Test
  @DisplayName("placeOrder creates order and decrements stock")
  void placeOrder_sufficientStock_createsOrder() throws DaoException, ServiceException {
    Book book = new Book(1L, "Clean Code", "Robert Martin", "Tech",
        BigDecimal.valueOf(29.99), 10);
    when(bookDao.findById(1L)).thenReturn(Optional.of(book));

    BookOrder order = orderService.placeOrder(2L, 1L, 3);

    assertEquals(OrderStatus.PENDING, order.getStatus());
    assertEquals(3, order.getQuantity());
    assertEquals(BigDecimal.valueOf(29.99).multiply(BigDecimal.valueOf(3)), order.getTotalPrice());
    verify(bookDao, times(1)).update(book);
    verify(orderDao, times(1)).create(any(BookOrder.class));
    assertEquals(7, book.getStockQuantity());
  }

  @Test
  @DisplayName("placeOrder throws ServiceException when stock is insufficient")
  void placeOrder_insufficientStock_throwsServiceException() throws DaoException {
    Book book = new Book(1L, "Rare Book", "Author", "Sci-Fi",
        BigDecimal.valueOf(15.00), 2);
    when(bookDao.findById(1L)).thenReturn(Optional.of(book));

    assertThrows(ServiceException.class, () -> orderService.placeOrder(5L, 1L, 5));
    verify(orderDao, never()).create(any());
  }

  @Test
  @DisplayName("placeOrder throws ServiceException when quantity is zero")
  void placeOrder_zeroQuantity_throwsServiceException() {
    assertThrows(ServiceException.class, () -> orderService.placeOrder(1L, 1L, 0));
    verifyNoInteractions(bookDao);
  }

  @Test
  @DisplayName("placeOrder throws ServiceException when book does not exist")
  void placeOrder_missingBook_throwsServiceException() throws DaoException {
    when(bookDao.findById(99L)).thenReturn(Optional.empty());

    assertThrows(ServiceException.class, () -> orderService.placeOrder(1L, 99L, 1));
  }

  @Test
  @DisplayName("cancelOrder changes status to CANCELLED and restores stock")
  void cancelOrder_ownedPendingOrder_cancels() throws DaoException, ServiceException {
    BookOrder order = new BookOrder();
    order.setId(10L);
    order.setUserId(3L);
    order.setBookId(1L);
    order.setQuantity(2);
    order.setStatus(OrderStatus.PENDING);
    when(orderDao.findById(10L)).thenReturn(Optional.of(order));

    Book book = new Book(1L, "Title", "Author", "Genre",
        BigDecimal.valueOf(10.00), 5);
    when(bookDao.findById(1L)).thenReturn(Optional.of(book));

    orderService.cancelOrder(10L, 3L);

    verify(orderDao).updateStatus(10L, OrderStatus.CANCELLED.name());
    assertEquals(7, book.getStockQuantity());
    verify(bookDao).update(book);
  }

  @Test
  @DisplayName("cancelOrder throws ServiceException when order belongs to another user")
  void cancelOrder_wrongUser_throwsServiceException() throws DaoException {
    BookOrder order = new BookOrder();
    order.setId(10L);
    order.setUserId(3L);
    order.setStatus(OrderStatus.PENDING);
    when(orderDao.findById(10L)).thenReturn(Optional.of(order));

    assertThrows(ServiceException.class, () -> orderService.cancelOrder(10L, 99L));
    verify(orderDao, never()).updateStatus(anyLong(), any());
  }

  @Test
  @DisplayName("cancelOrder throws ServiceException when order is already cancelled")
  void cancelOrder_alreadyCancelled_throwsServiceException() throws DaoException {
    BookOrder order = new BookOrder();
    order.setId(5L);
    order.setUserId(2L);
    order.setStatus(OrderStatus.CANCELLED);
    when(orderDao.findById(5L)).thenReturn(Optional.of(order));

    assertThrows(ServiceException.class, () -> orderService.cancelOrder(5L, 2L));
  }

  @Test
  @DisplayName("confirmOrder delegates status change to DAO")
  void confirmOrder_existingOrder_confirms() throws DaoException, ServiceException {
    BookOrder order = new BookOrder();
    order.setId(7L);
    order.setStatus(OrderStatus.PENDING);
    when(orderDao.findById(7L)).thenReturn(Optional.of(order));

    orderService.confirmOrder(7L);

    verify(orderDao).updateStatus(7L, OrderStatus.CONFIRMED.name());
  }

  @Test
  @DisplayName("findByUserId returns only that user's orders")
  void findByUserId_returnsUserOrders() throws DaoException, ServiceException {
    BookOrder o1 = new BookOrder();
    o1.setUserId(4L);
    when(orderDao.findByUserId(4L)).thenReturn(List.of(o1));

    List<BookOrder> result = orderService.findByUserId(4L);

    assertEquals(1, result.size());
    assertEquals(4L, result.get(0).getUserId());
  }
}
