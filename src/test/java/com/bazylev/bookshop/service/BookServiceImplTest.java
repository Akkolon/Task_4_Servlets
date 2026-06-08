package com.bazylev.bookshop.service;

import com.bazylev.bookshop.dao.BookDao;
import com.bazylev.bookshop.entity.Book;
import com.bazylev.bookshop.exception.DaoException;
import com.bazylev.bookshop.exception.ServiceException;
import com.bazylev.bookshop.service.impl.BookServiceImpl;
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
class BookServiceImplTest {

  @Mock
  private BookDao bookDao;

  private BookService bookService;

  @BeforeEach
  void setUp() {
    bookService = new BookServiceImpl(bookDao);
  }

  @Test
  @DisplayName("findAll returns list from DAO")
  void findAll_returnsList() throws DaoException, ServiceException {
    Book b1 = new Book(1L, "Title A", "Author A", "Fiction",
        BigDecimal.valueOf(10.00), 5);
    Book b2 = new Book(2L, "Title B", "Author B", "Tech",
        BigDecimal.valueOf(25.00), 3);
    when(bookDao.findAll()).thenReturn(List.of(b1, b2));

    List<Book> result = bookService.findAll();

    assertEquals(2, result.size());
    verify(bookDao, times(1)).findAll();
  }

  @Test
  @DisplayName("findAll returns empty list when catalogue is empty")
  void findAll_returnsEmptyList() throws DaoException, ServiceException {
    when(bookDao.findAll()).thenReturn(List.of());

    List<Book> result = bookService.findAll();

    assertNotNull(result);
    assertTrue(result.isEmpty());
  }

  @Test
  @DisplayName("findById returns book when it exists")
  void findById_existingId_returnsBook() throws DaoException, ServiceException {
    Book book = new Book(1L, "Clean Code", "Robert Martin", "Tech",
        BigDecimal.valueOf(29.99), 10);
    when(bookDao.findById(1L)).thenReturn(Optional.of(book));

    Book result = bookService.findById(1L);

    assertEquals("Clean Code", result.getTitle());
  }

  @Test
  @DisplayName("findById throws ServiceException when book not found")
  void findById_missingId_throwsServiceException() throws DaoException {
    when(bookDao.findById(99L)).thenReturn(Optional.empty());

    assertThrows(ServiceException.class, () -> bookService.findById(99L));
  }

  @Test
  @DisplayName("addBook creates book and returns it with generated id")
  void addBook_validData_createsBook() throws DaoException, ServiceException {
    bookService.addBook("New Book", "Author", "Drama", BigDecimal.valueOf(9.99), 5);

    verify(bookDao, times(1)).create(any(Book.class));
  }

  @Test
  @DisplayName("addBook throws ServiceException when title is blank")
  void addBook_blankTitle_throwsServiceException() {
    assertThrows(ServiceException.class,
        () -> bookService.addBook("  ", "Author", "Drama", BigDecimal.valueOf(9.99), 5));
    verifyNoInteractions(bookDao);
  }

  @Test
  @DisplayName("addBook throws ServiceException when price is zero")
  void addBook_zeroPrice_throwsServiceException() {
    assertThrows(ServiceException.class,
        () -> bookService.addBook("Title", "Author", "Genre", BigDecimal.ZERO, 5));
  }

  @Test
  @DisplayName("deleteBook delegates to DAO")
  void deleteBook_callsDao() throws DaoException, ServiceException {
    bookService.deleteBook(3L);

    verify(bookDao, times(1)).delete(3L);
  }

  @Test
  @DisplayName("updateBook delegates to DAO when data is valid")
  void updateBook_validBook_callsDao() throws DaoException, ServiceException {
    Book book = new Book(1L, "Title", "Author", "Genre",
        BigDecimal.valueOf(12.00), 4);

    bookService.updateBook(book);

    verify(bookDao, times(1)).update(book);
  }

  @Test
  @DisplayName("updateBook throws ServiceException when book is null")
  void updateBook_nullBook_throwsServiceException() {
    assertThrows(ServiceException.class, () -> bookService.updateBook(null));
  }
}
