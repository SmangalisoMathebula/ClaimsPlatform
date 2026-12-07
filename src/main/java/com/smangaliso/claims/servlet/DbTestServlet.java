package com.smangaliso.claims.servlet;

import com.smangaliso.claims.util.DBUtil;
import java.io.IOException;
import java.sql.Connection;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/dbtest")
public class DbTestServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("text/plain");
        try (Connection c = DBUtil.getConnection()) {
            resp.getWriter().println("Connected to: " + c.getCatalog());
        } catch (Exception e) {
            resp.getWriter().println("Connection failed: " + e.getMessage());
        }
    }
}