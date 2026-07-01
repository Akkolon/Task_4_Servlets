<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c"    uri="jakarta.tags.core" %>
<%@ taglib prefix="tags" tagdir="/WEB-INF/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title><c:choose><c:when test="${not empty requestScope.book}">Edit</c:when>
    <c:otherwise>Add</c:otherwise></c:choose> Book — Bookshop</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<tags:navbar/>
<main class="container">
  <h1>
    <c:choose>
      <c:when test="${not empty requestScope.book}">Edit Book</c:when>
      <c:otherwise>Add New Book</c:otherwise>
    </c:choose>
  </h1>

  <c:if test="${not empty requestScope.errorMessage}">
    <p class="error"><c:out value="${requestScope.errorMessage}"/></p>
  </c:if>

  <form action="${pageContext.request.contextPath}/controller" method="post"
        onsubmit="return validateBookForm()">
    <c:choose>
      <c:when test="${not empty requestScope.book}">
        <input type="hidden" name="action" value="edit_book">
        <input type="hidden" name="id"     value="${requestScope.book.id}">
      </c:when>
      <c:otherwise>
        <input type="hidden" name="action" value="add_book">
      </c:otherwise>
    </c:choose>

    <label for="title">Title</label>
    <input type="text" id="title" name="title" required maxlength="255"
           value="<c:out value='${requestScope.book.title}'/>">

    <label for="author">Author</label>
    <input type="text" id="author" name="author" required maxlength="255"
           value="<c:out value='${requestScope.book.author}'/>">

    <label for="genre">Genre</label>
    <input type="text" id="genre" name="genre" required maxlength="100"
           value="<c:out value='${requestScope.book.genre}'/>">

    <label for="price">Price ($)</label>
    <input type="number" id="price" name="price" required min="0.01" step="0.01"
           value="<c:out value='${requestScope.book.price}'/>">

    <label for="stockQuantity">Stock Quantity</label>
    <input type="number" id="stockQuantity" name="stockQuantity" required min="0"
           value="<c:out value='${requestScope.book.stockQuantity}'/>">

    <button type="submit" class="btn-primary">Save</button>
    <a class="btn-secondary"
       href="${pageContext.request.contextPath}/controller?action=list_books">Cancel</a>
  </form>
</main>
<script>
  function validateBookForm() {
    const title  = document.getElementById('title').value.trim();
    const author = document.getElementById('author').value.trim();
    const genre  = document.getElementById('genre').value.trim();
    const price  = parseFloat(document.getElementById('price').value);
    const stock  = parseInt(document.getElementById('stockQuantity').value, 10);
    if (!title || !author || !genre) { alert('Title, author and genre are required.'); return false; }
    if (isNaN(price) || price <= 0) { alert('Price must be a positive number.'); return false; }
    if (isNaN(stock) || stock < 0)  { alert('Stock must be 0 or more.'); return false; }
    return true;
  }
</script>
</body>
</html>
