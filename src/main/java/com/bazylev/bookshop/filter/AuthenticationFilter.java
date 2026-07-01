package com.bazylev.bookshop.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Set;

@WebFilter("/controller")
public class AuthenticationFilter implements Filter {

  private static final Set<String> PUBLIC_ACTIONS = Set.of("sign_in", "sign_up");

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    HttpServletRequest httpRequest   = (HttpServletRequest) request;
    HttpServletResponse httpResponse = (HttpServletResponse) response;

    String action = httpRequest.getParameter("action");
    if (PUBLIC_ACTIONS.contains(action)) {
      chain.doFilter(request, response);
      return;
    }

    HttpSession session = httpRequest.getSession(false);
    boolean authenticated = session != null && session.getAttribute("currentUser") != null;
    if (authenticated) {
      chain.doFilter(request, response);
    } else {
      httpResponse.sendRedirect(
          httpRequest.getContextPath() + "/controller?action=sign_in");
    }
  }
}
