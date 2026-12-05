
package com.bank;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.*;
import java.util.*;

@WebServlet("/statement")
public class StatementServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        long accountNo;

        try {
            accountNo = Long.parseLong(
                    request.getParameter("account_no"));

            if (accountNo <= 0) {
                response.sendError(400, "Invalid account number");
                return;
            }

        } catch (Exception e) {
            response.sendError(400, "Invalid account number");
            return;
        }

        List<Map<String, Object>> transactions = new ArrayList<>();

        String sql = "SELECT log_id, amount, transaction_type, timestamp " +
                "FROM logs WHERE account_no=? ORDER BY timestamp DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, accountNo);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Map<String, Object> row = new HashMap<>();

                    row.put("logId", rs.getInt("log_id"));
                    row.put("amount", rs.getBigDecimal("amount"));
                    row.put("type", rs.getString("transaction_type"));
                    row.put("timestamp", rs.getTimestamp("timestamp"));

                    transactions.add(row);
                }
            }

        } catch (Exception e) {
            throw new ServletException(e);
        }

        request.setAttribute("transactions", transactions);
        request.setAttribute("accountNo", accountNo);

        request.getRequestDispatcher("/statement.jsp")
                .forward(request, response);
    }
}
