package com.smangaliso.claims.servlet;

import com.smangaliso.claims.dao.UserDAO;
import com.smangaliso.claims.model.User;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.mindrot.jbcrypt.BCrypt;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String email = req.getParameter("email");
        String password = req.getParameter("password");

        if (email == null || password == null) {
            fail(req, resp, "Please enter your email and password.");
            return;
        }

        try {
            User user = userDAO.findByEmail(email.trim().toLowerCase());

            // Same message for "no such user" and "wrong password"
            if (user == null || !BCrypt.checkpw(password, user.getPasswordHash())) {
                fail(req, resp, "Invalid email or password.");
                return;
            }

            // Start a fresh session on login (protects against session fixation)
            HttpSession old = req.getSession(false);
            if (old != null) {
                old.invalidate();
            }
            HttpSession session = req.getSession(true);

            user.setPasswordHash(null);          // never keep the hash in the session
            session.setAttribute("user", user);
            session.setMaxInactiveInterval(30 * 60);   // 30 minutes

            resp.sendRedirect(req.getContextPath() + "/dashboard");

        } catch (SQLException e) {
            e.printStackTrace();
            fail(req, resp, "Something went wrong. Please try again.");
        }
    }

    private void fail(HttpServletRequest req, HttpServletResponse resp, String message)
            throws ServletException, IOException {
        req.setAttribute("error", message);
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }
}