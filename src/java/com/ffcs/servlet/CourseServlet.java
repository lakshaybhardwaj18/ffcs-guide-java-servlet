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

public class CourseServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Check session first - before any output
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login.jsp?error=Please+login+first");
            return;
        }
        
        String userName = (String) session.getAttribute("user");
        String userRole = (String) session.getAttribute("role");
        
        // Prevent caching of protected pages
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Expires", "0");
        
        response.setContentType("text/html;charset=UTF-8");
        java.io.PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head><title>Courses & Professors - FFCS Mentor System</title>");
        out.println("<style>");
        out.println("body { font-family: Arial, sans-serif; margin: 0; padding: 20px; background: #f5f5f5; }");
        out.println(".header { background: #2c3e50; color: white; padding: 15px; border-radius: 5px; margin-bottom: 20px; }");
        out.println(".container { background: white; padding: 20px; border-radius: 5px; box-shadow: 0 2px 5px rgba(0,0,0,0.1); }");
        out.println("table { border-collapse: collapse; width: 100%; margin: 15px 0; }");
        out.println("th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }");
        out.println("th { background-color: #34495e; color: white; }");
        out.println("tr:nth-child(even) { background-color: #f8f9fa; }");
        out.println(".nav { margin: 20px 0; }");
        out.println(".nav a { margin-right: 15px; text-decoration: none; color: #3498db; padding: 8px 15px; border: 1px solid #3498db; border-radius: 4px; }");
        out.println(".nav a:hover { background: #3498db; color: white; }");
        out.println(".logout { float: right; color: #e74c3c; text-decoration: none; }");
        out.println(".logout:hover { color: #c0392b; }");
        out.println("h1 { color: #2c3e50; border-bottom: 2px solid #3498db; padding-bottom: 10px; }");
        out.println("h2 { color: #34495e; margin-top: 25px; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        
        // Header with user info and logout
        out.println("<div class='header'>");
        out.println("<h1>FFCS Mentor System</h1>");
        out.println("<p>Welcome, <strong>" + userName + "</strong> | Role: " + userRole + " | ");
        out.println("<a href='LogoutServlet' class='logout'>Logout</a></p>");
        out.println("</div>");
        
        // Navigation
        out.println("<div class='nav'>");
        if ("admin".equals(userRole)) {
            out.println("<a href='AdminServlet'>📊 Dashboard</a>");
        } else {
            out.println("<a href='UserDashboardServlet'>📊 Dashboard</a>");
        }
        out.println("<a href='CourseServlet'>📚 View Courses</a>");
        out.println("<a href='ReviewServlet'>📝 View Reviews</a>");
        if ("admin".equals(userRole)) {
            out.println("<a href='CandidateServlet'>👥 Manage Users</a>");
        }
        out.println("</div>");
        
        out.println("<div class='container'>");
        out.println("<h1>📚 Available Courses</h1>");

        try (Connection conn = DbConnection.getConnection()) {

            // Display Courses
            String courseSql = "SELECT c.*, p.name as professor_name "
                    + "FROM course c "
                    + "JOIN professor p ON c.prof_id = p.prof_id "
                    + "ORDER BY c.course_id";
            PreparedStatement coursePs = conn.prepareStatement(courseSql);
            ResultSet courseRs = coursePs.executeQuery();

            out.println("<table>");
            out.println("<tr><th>Course ID</th><th>Code</th><th>Course Name</th><th>Credits</th><th>Slot</th><th>Seats</th><th>Professor</th>");
            if (!"admin".equals(userRole)) {
                out.println("<th>Action</th>");
            }
            out.println("</tr>");
            while (courseRs.next()) {
                out.println("<tr>");
                out.println("<td>" + courseRs.getInt("course_id") + "</td>");
                out.println("<td>" + courseRs.getString("code") + "</td>");
                out.println("<td>" + courseRs.getString("name") + "</td>");
                out.println("<td>" + courseRs.getInt("credits") + "</td>");
                out.println("<td>" + courseRs.getString("slot") + "</td>");
                out.println("<td>" + courseRs.getInt("seats") + "</td>");
                out.println("<td>" + courseRs.getString("professor_name") + "</td>");
                if (!"admin".equals(userRole)) {
                    out.println("<td><a href='AddReviewServlet?course_id=" + courseRs.getInt("course_id") + "'>Add Review</a></td>");
                }
                out.println("</tr>");
            }
            out.println("</table>");

            // Display Professors
            out.println("<h2>👨‍🏫 Professors</h2>");
            String profSql = "SELECT * FROM professor ORDER BY prof_id";
            PreparedStatement profPs = conn.prepareStatement(profSql);
            ResultSet profRs = profPs.executeQuery();

            out.println("<table>");
            out.println("<tr><th>Professor ID</th><th>Name</th><th>Department</th></tr>");

            while (profRs.next()) {
                out.println("<tr>");
                out.println("<td>" + profRs.getInt("prof_id") + "</td>");
                out.println("<td>" + profRs.getString("name") + "</td>");
                out.println("<td>" + profRs.getString("department") + "</td>");
                out.println("</tr>");
            }
            out.println("</table>");

        } catch (Exception e) {
            out.println("<p style='color:red; padding: 10px; background: #ffeaea; border-radius: 4px;'>Error loading data: " + e.getMessage() + "</p>");
            e.printStackTrace();
        }

        out.println("<br>");
        out.println("<div style='margin-top: 20px; padding-top: 15px; border-top: 1px solid #ddd;'>");
        out.println("<a href='index.html'>← Back to Home</a>");
        out.println("</div>");
        out.println("</div>");
        out.println("</body>");
        out.println("</html>");
    }
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}