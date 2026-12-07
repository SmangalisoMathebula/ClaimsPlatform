package com.smangaliso.claims.servlet;

import com.smangaliso.claims.dao.UserDAO;
import com.smangaliso.claims.model.User;
import java.io.IOException;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.mindrot.jbcrypt.BCrypt;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    // CHANGE 1: if someone types /register in the address bar, show the form
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.sendRedirect(req.getContextPath() + "/register.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        String fullName = req.getParameter("fullName");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String confirm = req.getParameter("confirm");

        if (fullName == null || fullName.trim().isEmpty()
                || email == null || email.trim().isEmpty()
                || password == null || confirm == null) {
            fail(req, resp, "Please fill in all fields.");
            return;
        }
        if (password.length() < 8) {
            fail(req, resp, "Password must be at least 8 characters.");
            return;
        }
        if (!password.equals(confirm)) {
            fail(req, resp, "Passwords do not match.");
            return;
        }

        User user = new User();
        user.setFullName(fullName.trim());
        user.setEmail(email.trim().toLowerCase());
        user.setPasswordHash(BCrypt.hashpw(password, BCrypt.gensalt()));
        user.setRole("CUSTOMER");

        try {
            userDAO.register(user);
            // CHANGE 2: after registering, go to the login page
            resp.sendRedirect(req.getContextPath() + "/login?registered=1");
        } catch (SQLIntegrityConstraintViolationException e) {
            fail(req, resp, "That email is already registered.");
        } catch (SQLException e) {
            e.printStackTrace();
            fail(req, resp, "Something went wrong. Please try again.");
        }
    }

    private void fail(HttpServletRequest req, HttpServletResponse resp, String message)
            throws ServletException, IOException {
        req.setAttribute("error", message);
        req.getRequestDispatcher("/register.jsp").forward(req, resp);
    }
}