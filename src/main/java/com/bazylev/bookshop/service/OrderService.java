package com.bazylev.bookshop.service;

import com.bazylev.bookshop.entity.BookOrder;
import com.bazylev.bookshop.exception.ServiceException;
import java.util.List;

public interface OrderService {

  List<BookOrder> findAll() throws ServiceException;

  List<BookOrder> findByUserId(long userId) throws ServiceException;

  BookOrder placeOrder(long userId, long bookId, int quantity) throws ServiceException;

  void cancelOrder(long orderId, long userId) throws ServiceException;

  void confirmOrder(long orderId) throws ServiceException;
}
