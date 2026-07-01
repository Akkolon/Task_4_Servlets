<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c"    uri="jakarta.tags.core" %>
<%@ taglib prefix="tags" tagdir="/WEB-INF/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Error — Bookshop</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<tags:navbar/>
<main class="container">
  <h1>Something went wrong</h1>
  <c:choose>
    <c:when test="${not empty requestScope.errorMessage}">
      <p class="error"><c:out value="${requestScope.errorMessage}"/></p>
    </c:when>
    <c:otherwise>
      <p class="error">An unexpected error occurred. Please try again later.</p>
    </c:otherwise>
  </c:choose>
  <a class="btn-secondary"
     href="${pageContext.request.contextPath}/controller?action=list_books">
    Back to Catalogue
  </a>
</main>
</body>
</html>
