<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c"    uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt"  uri="jakarta.tags.fmt" %>
<%@ taglib prefix="tags" tagdir="/WEB-INF/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Orders — Bookshop</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<tags:navbar/>
<main class="container">
  <h1>Orders</h1>

  <c:if test="${not empty requestScope.errorMessage}">
    <p class="error"><c:out value="${requestScope.errorMessage}"/></p>
  </c:if>

  <c:choose>
    <c:when test="${empty requestScope.orders}">
      <p>No orders found.</p>
    </c:when>
    <c:otherwise>
      <table class="data-table">
        <thead>
          <tr>
            <th>#</th>
            <th>Book</th>
            <th>Qty</th>
            <th>Total</th>
            <th>Status</th>
            <th>Date</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          <c:forEach var="order" items="${requestScope.orders}">
            <tr>
              <td>${order.id}</td>
              <td><c:out value="${order.bookTitle}"/></td>
              <td>${order.quantity}</td>
              <td>$<fmt:formatNumber value="${order.totalPrice}" pattern="#,##0.00"/></td>
              <td>
                <span class="badge badge-${order.status.name().toLowerCase()}">
                  <c:out value="${order.status}"/>
                </span>
              </td>
              <td>
                <fmt:parseDate value="${order.createdAt}" pattern="yyyy-MM-dd'T'HH:mm"
                               var="parsedDate" type="both"/>
                <fmt:formatDate value="${parsedDate}" pattern="dd.MM.yyyy HH:mm"/>
              </td>
              <td class="actions">
                <c:if test="${order.status == 'PENDING'}">
                  <form action="${pageContext.request.contextPath}/controller"
                        method="post" style="display:inline"
                        onsubmit="return confirm('Cancel this order?')">
                    <input type="hidden" name="action"  value="cancel_order">
                    <input type="hidden" name="orderId" value="${order.id}">
                    <button type="submit" class="btn-danger">Cancel</button>
                  </form>
                  <c:if test="${sessionScope.currentUser.role == 'ADMIN'}">
                    <form action="${pageContext.request.contextPath}/controller"
                          method="post" style="display:inline">
                      <input type="hidden" name="action"  value="confirm_order">
                      <input type="hidden" name="orderId" value="${order.id}">
                      <button type="submit" class="btn-primary">Confirm</button>
                    </form>
                  </c:if>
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
