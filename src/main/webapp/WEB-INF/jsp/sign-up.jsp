<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c"    uri="jakarta.tags.core" %>
<%@ taglib prefix="tags" tagdir="/WEB-INF/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Sign Up — Bookshop</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<tags:navbar/>
<main class="container">
  <h1>Sign Up</h1>

  <c:if test="${not empty requestScope.errorMessage}">
    <p class="error"><c:out value="${requestScope.errorMessage}"/></p>
  </c:if>

  <form action="${pageContext.request.contextPath}/controller" method="post"
        onsubmit="return validateSignUp()">
    <input type="hidden" name="action" value="sign_up">

    <label for="username">Username</label>
    <input type="text" id="username" name="username"
           required maxlength="64" autocomplete="username">

    <label for="email">Email</label>
    <input type="email" id="email" name="email"
           required maxlength="255" autocomplete="email">

    <label for="password">Password</label>
    <input type="password" id="password" name="password"
           required minlength="6" maxlength="128" autocomplete="new-password">

    <button type="submit">Sign Up</button>
  </form>
  <p>Already registered? <a href="${pageContext.request.contextPath}/controller?action=sign_in">Sign In</a></p>
</main>
<script>
  function validateSignUp() {
    const u = document.getElementById('username').value.trim();
    const e = document.getElementById('email').value.trim();
    const p = document.getElementById('password').value;
    if (!u || !e || !p) { alert('All fields are required.'); return false; }
    if (p.length < 6) { alert('Password must be at least 6 characters.'); return false; }
    const emailRe = /^[\w.+-]+@[\w-]+\.[\w.]{2,}$/;
    if (!emailRe.test(e)) { alert('Please enter a valid email address.'); return false; }
    return true;
  }
</script>
</body>
</html>
