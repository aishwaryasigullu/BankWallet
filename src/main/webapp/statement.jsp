
<html>
<head>
    <title>Account Statement</title>
</head>
<body>

    <h2>Account Statement</h2>

    <h3>Account Number: ${accountNo}</h3>

    <table border="1" cellpadding="10">

        <tr>
            <th>Transaction ID</th>
            <th>Transaction Type</th>
            <th>Amount</th>
            <th>Date and Time</th>
        </tr>

        <%
            List<Map<String, Object>> transactions =
                (List<Map<String, Object>>) request.getAttribute("transactions");

            if (transactions != null && !transactions.isEmpty()) {

                for (Map<String, Object> t : transactions) {
        %>

        <tr>
            <td><%= t.get("logId") %></td>
            <td><%= t.get("type") %></td>
            <td>Rs. <%= t.get("amount") %></td>
            <td><%= t.get("timestamp") %></td>
        </tr>

        <%
                }
            } else {
        %>

        <tr>
            <td colspan="4">No Transactions Found</td>
        </tr>

        <%
            }
        %>

    </table>

    <br>

    <a href="${pageContext.request.contextPath}/deposit?account_no=${accountNo}">
        Back to Bank Wallet
    </a>

</body>
</html>