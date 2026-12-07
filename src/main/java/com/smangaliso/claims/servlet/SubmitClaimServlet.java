package com.smangaliso.claims.servlet;

import com.smangaliso.claims.dao.PolicyDAO;
import com.smangaliso.claims.model.User;
import com.smangaliso.claims.service.ClaimService;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/claims/new")
public class SubmitClaimServlet extends HttpServlet {

    private final PolicyDAO policyDAO = new PolicyDAO();
    private final ClaimService claimService = new ClaimService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = requireCustomer(req, resp);
        if (user == null) {
            return;
        }
        showForm(req, resp, user, null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        User user = requireCustomer(req, resp);
        if (user == null) {
            return;
        }

        int policyId;
        try {
            policyId = Integer.parseInt(req.getParameter("policyId"));
        } catch (NumberFormatException e) {
            showForm(req, resp, user, "Please choose a policy.");
            return;
        }

        try {
            String claimNumber = claimService.submitClaim(user, policyId,
                    req.getParameter("incidentDate"),
                    req.getParameter("description"),
                    req.getParameter("amount"));
            resp.sendRedirect(req.getContextPath() + "/dashboard?submitted=" + claimNumber);
        } catch (IllegalArgumentException e) {
            showForm(req, resp, user, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            showForm(req, resp, user, "Something went wrong. Please try again.");
        }
    }

    // Only logged-in customers may use this page
    private User requireCustomer(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        HttpSession session = req.getSession(false);
        User user = (session == null) ? null : (User) session.getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return null;
        }
        if (!"CUSTOMER".equals(user.getRole())) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return null;
        }
        return user;
    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp,
                          User user, String error) throws ServletException, IOException {
        try {
            req.setAttribute("policies", policyDAO.findByCustomer(user.getId()));
        } catch (SQLException e) {
            e.printStackTrace();
            error = "Could not load your policies.";
        }
        req.setAttribute("error", error);
        req.getRequestDispatcher("/claim-form.jsp").forward(req, resp);
    }
}