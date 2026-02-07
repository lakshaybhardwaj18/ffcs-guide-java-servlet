package com.ffcs.servlet;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class UserDashboardServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        
        // Prevent caching
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Expires", "0");
        
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login.jsp?error=Please+login+first");
            return;
        }
        
        String userName = (String) session.getAttribute("user");
        String userRole = (String) session.getAttribute("role");
        
        response.setContentType("text/html;charset=UTF-8");
        java.io.PrintWriter out = response.getWriter();
        
        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head><title>Student Dashboard - FFCS Guide</title>");
        out.println("<style>");
        out.println("body { font-family: Arial, sans-serif; margin: 20px; background: #f5f5f5; }");
        out.println(".header { background: #2c3e50; color: white; padding: 15px; border-radius: 5px; }");
        out.println(".container { background: white; padding: 20px; border-radius: 5px; margin: 20px 0; }");
        out.println(".nav a { margin-right: 15px; text-decoration: none; color: #3498db; }");
        out.println(".logout { float: right; color: #e74c3c; }");
        out.println(".feature { background: #ecf0f1; padding: 15px; margin: 10px 0; border-radius: 5px; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        
        out.println("<div class='header'>");
        out.println("<h1>FFCS Guide</h1>");
        out.println("<p>Welcome, <strong>" + userName + "</strong> | Role: " + userRole + " | ");
        out.println("<a href='LogoutServlet' class='logout'>Logout</a></p>");
        out.println("</div>");
        
        out.println("<div class='container'>");
        out.println("<h2> Dashboard</h2>");
        out.println("<p>Welcome, <strong>" + userName + "</strong>!</p>");
        
        out.println("<div class='feature'>");
        out.println("<h3> Courses</h3>");
        out.println("<p>Browse available courses and professors</p>");
        out.println("<a href='CourseServlet'>View All Courses</a>");
        out.println("</div>");
        
        out.println("<div class='feature'>");
        out.println("<h3>Reviews</h3>");
        out.println("<p>Read course reviews from other students</p>");
        out.println("<a href='ReviewServlet'>View All Reviews</a>");
        out.println("</div>");
        
//        out.println("<div class='feature'>");
//        out.println("<h3>⭐ Add Review</h3>");
//        out.println("<p>Share your experience with courses</p>");
//        out.println("<a href='AddReviewServlet'>Add New Review</a>");
//        out.println("</div>");
        
        out.println("</div>");
        out.println("</body>");
        out.println("</html>");
    }
}