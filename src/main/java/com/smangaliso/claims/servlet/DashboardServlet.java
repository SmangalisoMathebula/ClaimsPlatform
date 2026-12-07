package com.smangaliso.claims.servlet;

import com.smangaliso.claims.dao.ClaimDAO;
import com.smangaliso.claims.dao.PolicyDAO;
import com.smangaliso.claims.model.User;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private final PolicyDAO policyDAO = new PolicyDAO();
    private final ClaimDAO claimDAO = new ClaimDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("user");

        if ("CUSTOMER".equals(user.getRole())) {
            try {
                req.setAttribute("policies", policyDAO.findByCustomer(user.getId()));
                req.setAttribute("claims", claimDAO.findByCustomer(user.getId()));
            } catch (SQLException e) {
                e.printStackTrace();
                req.setAttribute("error", "Could not load your policies and claims.");
            }
        }

        req.getRequestDispatcher("/dashboard.jsp").forward(req, resp);
    }
}