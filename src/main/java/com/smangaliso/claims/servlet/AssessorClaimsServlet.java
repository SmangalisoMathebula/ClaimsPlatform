package com.smangaliso.claims.servlet;

import com.smangaliso.claims.dao.AssessorClaimDAO;
import com.smangaliso.claims.model.Claim;
import com.smangaliso.claims.model.User;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/assessor/claims")
public class AssessorClaimsServlet extends HttpServlet {

    private final AssessorClaimDAO dao = new AssessorClaimDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User assessor = requireAssessor(req, resp);
        if (assessor == null) {
            return;
        }
        showPage(req, resp, assessor, null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        User assessor = requireAssessor(req, resp);
        if (assessor == null) {
            return;
        }

        int claimId;
        try {
            claimId = Integer.parseInt(req.getParameter("claimId"));
        } catch (NumberFormatException e) {
            showPage(req, resp, assessor, "Invalid claim.");
            return;
        }

        String action = req.getParameter("action");
        String note = req.getParameter("note");
        note = (note == null) ? "" : note.trim();
        if (note.length() > 500) {
            showPage(req, resp, assessor, "The note is too long (500 characters at most).");
            return;
        }

        try {
            // The claim must be one of THIS assessor's pending claims
            Claim claim = null;
            for (Claim c : dao.findAssignedTo(assessor.getId())) {
                if (c.getId() == claimId) {
                    claim = c;
                }
            }
            if (claim == null) {
                showPage(req, resp, assessor,
                    "That claim is not assigned to you, or it has already been decided.");
                return;
            }

            if ("approve".equals(action)) {
                String amountText = req.getParameter("approvedAmount");
                if (amountText == null || amountText.trim().isEmpty()) {
                    showPage(req, resp, assessor, "Please enter the approved amount.");
                    return;
                }
                BigDecimal amount;
                try {
                    amount = new BigDecimal(amountText.trim());
                } catch (NumberFormatException e) {
                    showPage(req, resp, assessor, "Please enter a valid approved amount.");
                    return;
                }
                if (amount.signum() <= 0) {
                    showPage(req, resp, assessor, "The approved amount must be greater than zero.");
                    return;
                }
                if (amount.compareTo(claim.getAmountClaimed()) > 0) {
                    showPage(req, resp, assessor,
                        "The approved amount cannot be more than the amount claimed (R"
                        + claim.getAmountClaimed() + ").");
                    return;
                }
                amount = amount.setScale(2, RoundingMode.HALF_UP);
                dao.decide(claimId, assessor.getId(), true, amount,
                        note.isEmpty() ? "Approved" : note);

            } else if ("reject".equals(action)) {
                if (note.length() < 5) {
                    showPage(req, resp, assessor,
                        "Please give a reason for rejecting (at least 5 characters).");
                    return;
                }
                dao.decide(claimId, assessor.getId(), false, null, note);

            } else {
                showPage(req, resp, assessor, "Please choose Approve or Reject.");
                return;
            }

            resp.sendRedirect(req.getContextPath() + "/assessor/claims?done=1");

        } catch (IllegalStateException e) {
            showPage(req, resp, assessor, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            showPage(req, resp, assessor, "Something went wrong. Please try again.");
        }
    }

    // Only logged-in assessors may use this page
    private User requireAssessor(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        HttpSession session = req.getSession(false);
        User user = (session == null) ? null : (User) session.getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return null;
        }
        if (!"ASSESSOR".equals(user.getRole())) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return null;
        }
        return user;
    }

    private void showPage(HttpServletRequest req, HttpServletResponse resp,
                          User assessor, String error) throws ServletException, IOException {
        try {
            req.setAttribute("claims", dao.findAssignedTo(assessor.getId()));
        } catch (SQLException e) {
            e.printStackTrace();
            error = "Could not load your claims.";
        }
        req.setAttribute("error", error);
        req.getRequestDispatcher("/assessor-claims.jsp").forward(req, resp);
    }
}