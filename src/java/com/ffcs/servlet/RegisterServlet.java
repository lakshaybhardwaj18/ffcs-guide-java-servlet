package com.ffcs.servlet;

import com.ffcs.db.DbConnection;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class RegisterServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
        throws ServletException, IOException {

        // Prevent caching
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Expires", "0");

        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String department = request.getParameter("department");

        // Basic validation
        if (!password.equals(confirmPassword)) {
            response.sendRedirect("register.jsp?error=password_mismatch");
            return;
        }

        if (password.length() < 4) {
            response.sendRedirect("register.jsp?error=password_too_short");
            return;
        }

        try (Connection conn = DbConnection.getConnection()) {
            // Check if email already exists
            String checkSql = "SELECT * FROM student WHERE email = ?";
            PreparedStatement checkPs = conn.prepareStatement(checkSql);
            checkPs.setString(1, email);
            ResultSet rs = checkPs.executeQuery();

            if (rs.next()) {
                // Email already exists
                response.sendRedirect("register.jsp?error=email_exists");
                return;
            }

            // Insert new user - role defaults to 'student' based on your existing data
            String insertSql = "INSERT INTO student (name, email, password, department) VALUES (?, ?, ?, ?)";
            PreparedStatement insertPs = conn.prepareStatement(insertSql);
            insertPs.setString(1, name);
            insertPs.setString(2, email);
            insertPs.setString(3, password);
            insertPs.setString(4, department);

            int rowsAffected = insertPs.executeUpdate();

            if (rowsAffected > 0) {
                // Registration successful
                System.out.println("New user registered: " + email + " - " + name);
                response.sendRedirect("register.jsp?success=true");
            } else {
                response.sendRedirect("register.jsp?error=database_error");
            }

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Registration error: " + e.getMessage());
            response.sendRedirect("register.jsp?error=database_error");
        }
    }
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
        throws ServletException, IOException {
        response.sendRedirect("register.jsp");
    }
}