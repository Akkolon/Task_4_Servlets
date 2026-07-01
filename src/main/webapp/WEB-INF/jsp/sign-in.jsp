<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c"   uri="jakarta.tags.core" %>
<%@ taglib prefix="tags" tagdir="/WEB-INF/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Sign In — Bookshop</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<tags:navbar/>
<main class="container">
  <h1>Sign In</h1>

  <c:if test="${not empty requestScope.errorMessage}">
    <p class="error"><c:out value="${requestScope.errorMessage}"/></p>
  </c:if>

  <form action="${pageContext.request.contextPath}/controller" method="post"
        onsubmit="return validateSignIn()">
    <input type="hidden" name="action" value="sign_in">

    <label for="username">Username</label>
    <input type="text" id="username" name="username"
           required maxlength="64" autocomplete="username">

    <label for="password">Password</label>
    <input type="password" id="password" name="password"
           required maxlength="128" autocomplete="current-password">

    <button type="submit">Sign In</button>
  </form>
  <p>No account? <a href="${pageContext.request.contextPath}/controller?action=sign_up">Sign Up</a></p>
</main>
<script>
  function validateSignIn() {
    const u = document.getElementById('username').value.trim();
    const p = document.getElementById('password').value;
    if (!u || !p) { alert('Please fill in all fields.'); return false; }
    return true;
  }
</script>
</body>
</html>
