<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c"    uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt"  uri="jakarta.tags.fmt" %>
<%@ taglib prefix="tags" tagdir="/WEB-INF/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Book Catalogue — Bookshop</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<tags:navbar/>
<main class="container">
  <h1>Book Catalogue</h1>

  <c:if test="${not empty requestScope.errorMessage}">
    <p class="error"><c:out value="${requestScope.errorMessage}"/></p>
  </c:if>

  <c:choose>
    <c:when test="${empty requestScope.books}">
      <p>No books available at the moment.</p>
    </c:when>
    <c:otherwise>
      <table class="data-table">
        <thead>
          <tr>
            <th>Title</th>
            <th>Author</th>
            <th>Genre</th>
            <th>Price</th>
            <th>Stock</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          <c:forEach var="book" items="${requestScope.books}">
            <tr>
              <td><c:out value="${book.title}"/></td>
              <td><c:out value="${book.author}"/></td>
              <td><c:out value="${book.genre}"/></td>
              <td>$<fmt:formatNumber value="${book.price}" pattern="#,##0.00"/></td>
              <td>${book.stockQuantity}</td>
              <td class="actions">
                <c:if test="${not empty sessionScope.currentUser and book.stockQuantity > 0}">
                  <form action="${pageContext.request.contextPath}/controller"
                        method="post" style="display:inline">
                    <input type="hidden" name="action"  value="place_order">
                    <input type="hidden" name="bookId"  value="${book.id}">
                    <input type="number" name="quantity" value="1"
                           min="1" max="${book.stockQuantity}" style="width:55px">
                    <button type="submit" class="btn-primary">Order</button>
                  </form>
                </c:if>
                <c:if test="${sessionScope.currentUser.role == 'ADMIN'}">
                  <a class="btn-secondary"
                     href="${pageContext.request.contextPath}/controller?action=show_book_form&id=${book.id}">Edit</a>
                  <form action="${pageContext.request.contextPath}/controller"
                        method="post" style="display:inline"
                        onsubmit="return confirm('Delete this book?')">
                    <input type="hidden" name="action" value="delete_book">
                    <input type="hidden" name="id"     value="${book.id}">
                    <button type="submit" class="btn-danger">Delete</button>
                  </form>
                </c:if>
              </td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </c:otherwise>
  </c:choose>
</main>
</body>
</html>
