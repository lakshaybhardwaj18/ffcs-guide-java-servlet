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
import javax.servlet.http.HttpSession;

public class LoginServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
        throws ServletException, IOException {

        String uname = request.getParameter("uname");
        String pass = request.getParameter("pass");

        // Prevent caching
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Expires", "0");

        try (Connection conn = DbConnection.getConnection()) {
            String sql = "SELECT * FROM student WHERE email = ? AND password = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, uname);
            ps.setString(2, pass);
            
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                // Login successful - Get redirect destination from CURRENT session first
                HttpSession currentSession = request.getSession(false);
                String redirectTo = null;
                
                if (currentSession != null) {
                    redirectTo = (String) currentSession.getAttribute("redirectAfterLogin");
                    System.out.println("Found redirect in session: " + redirectTo);
                }
                
                // Invalidate any existing session
                if (currentSession != null) {
                    currentSession.invalidate();
                    System.out.println("Invalidated old session");
                }
                
                // Create NEW session
                HttpSession newSession = request.getSession(true);
                
                // Set session attributes
                newSession.setAttribute("user", rs.getString("name"));
                newSession.setAttribute("user_id", rs.getInt("student_id"));
                newSession.setAttribute("role", rs.getString("role"));
                newSession.setAttribute("email", rs.getString("email"));
                
                // Clear the redirect attribute after using it
                newSession.removeAttribute("redirectAfterLogin");
                
                // Set session timeout
                newSession.setMaxInactiveInterval(30 * 60); // 30 minutes
                
                // Debug: Print login information
                System.out.println("=== LOGIN SUCCESS ===");
                System.out.println("User: " + rs.getString("name"));
                System.out.println("Role: " + rs.getString("role"));
                System.out.println("Redirect destination: " + redirectTo);
                System.out.println("New Session ID: " + newSession.getId());
                
                // Determine where to redirect
                String finalRedirect;
                if (redirectTo != null && !redirectTo.trim().isEmpty()) {
                    finalRedirect = redirectTo;
                    System.out.println("Using stored redirect: " + finalRedirect);
                } else if ("admin".equals(rs.getString("role"))) {
                    finalRedirect = "AdminServlet";
                    System.out.println("Using admin default redirect: " + finalRedirect);
                } else {
                    finalRedirect = "UserDashboardServlet";
                    System.out.println("Using user default redirect: " + finalRedirect);
                }
                
                System.out.println("Final redirect: " + finalRedirect);
                response.sendRedirect(finalRedirect);
                
            } else {
                // Login failed
                System.out.println("=== LOGIN FAILED ===");
                System.out.println("Email attempted: " + uname);
                response.sendRedirect("login.jsp?error=Invalid+Credentials");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("=== DATABASE ERROR ===");
            System.out.println("Error: " + e.getMessage());
            response.sendRedirect("login.jsp?error=Database+Error");
        }
    }
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
        throws ServletException, IOException {
        // Prevent caching
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Expires", "0");
        
        response.sendRedirect("login.jsp");
    }
}