package com.bazylev.bookshop.service;

import com.bazylev.bookshop.dao.UserDao;
import com.bazylev.bookshop.entity.User;
import com.bazylev.bookshop.entity.UserRole;
import com.bazylev.bookshop.exception.DaoException;
import com.bazylev.bookshop.exception.ServiceException;
import com.bazylev.bookshop.service.impl.AuthenticationServiceImpl;
import com.bazylev.bookshop.util.PasswordEncoder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceImplTest {

  @Mock
  private UserDao userDao;

  private AuthenticationService authService;

  @BeforeEach
  void setUp() {
    authService = new AuthenticationServiceImpl(userDao);
  }

  @Test
  @DisplayName("signIn returns user when credentials are valid")
  void signIn_validCredentials_returnsUser() throws DaoException, ServiceException {
    String rawPassword = "secret123";
    User stored = new User(1L, "alice", "alice@example.com",
        PasswordEncoder.encode(rawPassword), UserRole.CLIENT);
    when(userDao.findByUsername("alice")).thenReturn(Optional.of(stored));

    User result = authService.signIn("alice", rawPassword);

    assertEquals("alice", result.getUsername());
    verify(userDao, times(1)).findByUsername("alice");
  }

  @Test
  @DisplayName("signIn throws ServiceException when password is wrong")
  void signIn_wrongPassword_throwsServiceException() throws DaoException {
    User stored = new User(1L, "alice", "alice@example.com",
        PasswordEncoder.encode("correct"), UserRole.CLIENT);
    when(userDao.findByUsername("alice")).thenReturn(Optional.of(stored));

    assertThrows(ServiceException.class, () -> authService.signIn("alice", "wrong"));
  }

  @Test
  @DisplayName("signIn throws ServiceException when user does not exist")
  void signIn_unknownUser_throwsServiceException() throws DaoException {
    when(userDao.findByUsername("ghost")).thenReturn(Optional.empty());

    assertThrows(ServiceException.class, () -> authService.signIn("ghost", "any"));
  }

  @Test
  @DisplayName("signIn throws ServiceException when username is blank")
  void signIn_blankUsername_throwsServiceException() {
    assertThrows(ServiceException.class, () -> authService.signIn("  ", "pass"));
  }

  @Test
  @DisplayName("signUp creates and returns a new user")
  void signUp_newUser_createsUser() throws DaoException, ServiceException {
    when(userDao.findByUsername("bob")).thenReturn(Optional.empty());

    User created = authService.signUp("bob", "bob@example.com", "pass123");

    assertEquals("bob", created.getUsername());
    assertEquals(UserRole.CLIENT, created.getRole());
    assertNotNull(created.getPasswordHash());
    assertNotEquals("pass123", created.getPasswordHash());
    verify(userDao, times(1)).create(any(User.class));
  }

  @Test
  @DisplayName("signUp throws ServiceException when username is already taken")
  void signUp_duplicateUsername_throwsServiceException() throws DaoException {
    User existing = new User(1L, "bob", "bob@example.com", "hash", UserRole.CLIENT);
    when(userDao.findByUsername("bob")).thenReturn(Optional.of(existing));

    assertThrows(ServiceException.class,
        () -> authService.signUp("bob", "other@example.com", "pass123"));
    verify(userDao, never()).create(any());
  }

  @Test
  @DisplayName("signUp throws ServiceException when email is blank")
  void signUp_blankEmail_throwsServiceException() {
    assertThrows(ServiceException.class,
        () -> authService.signUp("charlie", "  ", "pass123"));
  }
}
