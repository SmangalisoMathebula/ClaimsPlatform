package com.smangaliso.claims.servlet;

import com.smangaliso.claims.dao.ClaimDAO;
import com.smangaliso.claims.dao.UserDAO;
import com.smangaliso.claims.model.User;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/admin/claims")
public class AdminClaimsServlet extends HttpServlet {

    private final ClaimDAO claimDAO = new ClaimDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (requireAdmin(req, resp) == null) {
            return;
        }
        showPage(req, resp, null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User admin = requireAdmin(req, resp);
        if (admin == null) {
            return;
        }

        int claimId;
        int assessorId;
        try {
            claimId = Integer.parseInt(req.getParameter("claimId"));
            assessorId = Integer.parseInt(req.getParameter("assessorId"));
        } catch (NumberFormatException e) {
            showPage(req, resp, "Please choose an assessor.");
            return;
        }

        try {
            // The chosen person must really be an assessor
            User chosen = null;
            for (User a : userDAO.findByRole("ASSESSOR")) {
                if (a.getId() == assessorId) {
                    chosen = a;
                }
            }
            if (chosen == null) {
                showPage(req, resp, "Please choose a valid assessor.");
                return;
            }

            claimDAO.assign(claimId, assessorId, admin.getId(),
                    "Assigned to " + chosen.getFullName());
            resp.sendRedirect(req.getContextPath() + "/admin/claims?assigned=1");

        } catch (IllegalStateException e) {
            showPage(req, resp, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            showPage(req, resp, "Something went wrong. Please try again.");
        }
    }

    // Only logged-in admins may use this page
    private User requireAdmin(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        HttpSession session = req.getSession(false);
        User user = (session == null) ? null : (User) session.getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return null;
        }
        if (!"ADMIN".equals(user.getRole())) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return null;
        }
        return user;
    }

    private void showPage(HttpServletRequest req, HttpServletResponse resp, String error)
            throws ServletException, IOException {
        try {
            List<?> claims = claimDAO.findUnassigned();
            req.setAttribute("claims", claims);
            req.setAttribute("assessors", userDAO.findByRole("ASSESSOR"));
        } catch (SQLException e) {
            e.printStackTrace();
            error = "Could not load the claims queue.";
        }
        req.setAttribute("error", error);
        req.getRequestDispatcher("/admin-claims.jsp").forward(req, resp);
    }
}