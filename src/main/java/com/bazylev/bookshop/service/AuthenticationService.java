package com.bazylev.bookshop.service;

import com.bazylev.bookshop.entity.User;
import com.bazylev.bookshop.exception.ServiceException;

public interface AuthenticationService {

  User signIn(String username, String password) throws ServiceException;

  User signUp(String username, String email, String password) throws ServiceException;
}
