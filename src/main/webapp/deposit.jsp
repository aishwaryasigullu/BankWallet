
<%@ page contentType="text/html;charset=UTF-8" %>

<html>
<head>
    <title>Bank Wallet</title>
</head>
<body>

    <h2>Bank Wallet</h2>

    <% if ("success".equals(request.getParameter("status"))) { %>
        <p style="color:green;">Transaction Successful!</p>
    <% } %>

    <% if ("failed".equals(request.getParameter("status"))) { %>
        <p style="color:red;">Invalid Account or Insufficient Balance!</p>
    <% } %>

    <% if ("invalid".equals(request.getParameter("status"))) { %>
        <p style="color:red;">Please enter valid details!</p>
    <% } %>

    <h3>Account Number: ${accountNo}</h3>
    <h3>Current Balance: Rs. ${balance}</h3>

    <!-- Deposit and Withdraw Form -->
    <form action="${pageContext.request.contextPath}/deposit"
          method="post">

        Account Number:
        <input type="number" name="account_no"
               value="${accountNo}" required>

        <br><br>

        Amount:
        <input type="number" name="amount"
               min="0.01" step="0.01" required>

        <br><br>

        <button type="submit" name="type" value="deposit">
            Deposit
        </button>

        <button type="submit" name="type" value="withdraw">
            Withdraw
        </button>

    </form>

    <br>

    <form action="${pageContext.request.contextPath}/statement"
          method="get">

        <input type="hidden" name="account_no"
               value="${accountNo}">

        <button type="submit">Statement</button>

    </form>

</body>
</html>
