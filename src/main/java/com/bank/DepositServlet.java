package com.bank;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.math.BigDecimal;
import java.sql.*;

@WebServlet("/deposit")
public class DepositServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        long accountNo = 1001;

        String acc = request.getParameter("account_no");

        if (acc != null && !acc.isBlank()) {
            accountNo = Long.parseLong(acc);
        }

        try (Connection con = DBConnection.getConnection()) {

            PreparedStatement ps = con.prepareStatement(
                    "SELECT balance FROM accounts WHERE account_no=?");

            ps.setLong(1, accountNo);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                request.setAttribute("accountNo", accountNo);
                request.setAttribute("balance",
                        rs.getBigDecimal("balance"));

                request.getRequestDispatcher("/deposit.jsp")
                        .forward(request, response);
            } else {
                response.sendError(404, "Account not found");
            }

        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        long accountNo;
        BigDecimal amount;

        String type = request.getParameter("type");

        try {
            accountNo = Long.parseLong(
                    request.getParameter("account_no"));

            String input = request.getParameter("amount");

            amount = new BigDecimal(input);

            if (accountNo <= 0 ||
                    amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new Exception();
            }

        } catch (Exception e) {
            response.sendError(400, "Invalid input");
            return;
        }

        boolean withdraw = "withdraw".equals(type);

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                String sql;

                if (withdraw) {
                    sql = "UPDATE accounts SET balance = balance - ? " +
                            "WHERE account_no = ? AND balance >= ?";
                } else {
                    sql = "UPDATE accounts SET balance = balance + ? " +
                            "WHERE account_no = ?";
                }

                PreparedStatement ps = con.prepareStatement(sql);

                ps.setBigDecimal(1, amount);
                ps.setLong(2, accountNo);

                if (withdraw) {
                    ps.setBigDecimal(3, amount);
                }

                int result = ps.executeUpdate();

                if (result == 0) {
                    con.rollback();
                    response.getWriter().println(
                            "Invalid account or Insufficient balance!");
                    return;
                }

                String logSQL =
                        "INSERT INTO logs (account_no, amount) VALUES (?, ?)";

                PreparedStatement log = con.prepareStatement(logSQL);

                log.setLong(1, accountNo);
                log.setBigDecimal(2, amount);
                log.executeUpdate();

                con.commit();

            } catch (Exception e) {
                con.rollback();
                throw e;
            }

        } catch (Exception e) {
            throw new ServletException(e);
        }

        response.sendRedirect(
                "deposit?account_no=" + accountNo + "&status=success");
    }
}