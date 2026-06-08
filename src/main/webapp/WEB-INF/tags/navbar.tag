<%@ tag language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<nav class="navbar">
  <a class="brand" href="${pageContext.request.contextPath}/controller?action=list_books">Bookshop</a>
  <div class="nav-links">
    <a href="${pageContext.request.contextPath}/controller?action=list_books">Catalogue</a>
    <c:if test="${not empty sessionScope.currentUser}">
      <a href="${pageContext.request.contextPath}/controller?action=list_orders">My Orders</a>
      <c:if test="${sessionScope.currentUser.role == 'ADMIN'}">
        <a href="${pageContext.request.contextPath}/controller?action=show_book_form">Add Book</a>
      </c:if>
      <span class="user-info">Hello, <c:out value="${sessionScope.currentUser.username}"/></span>
      <a href="${pageContext.request.contextPath}/controller?action=sign_out">Sign Out</a>
    </c:if>
    <c:if test="${empty sessionScope.currentUser}">
      <a href="${pageContext.request.contextPath}/controller?action=sign_in">Sign In</a>
      <a href="${pageContext.request.contextPath}/controller?action=sign_up">Sign Up</a>
    </c:if>
  </div>
</nav>
