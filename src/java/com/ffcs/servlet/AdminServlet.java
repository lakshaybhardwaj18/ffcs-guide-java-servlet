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

public class AdminServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        
        // Check if user is logged in
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login.jsp?error=Please+login+first");
            return;
        }
        
        String userRole = (String) session.getAttribute("role");
        String userName = (String) session.getAttribute("user");
        
        // Check if user is admin
        if (!"admin".equals(userRole)) {
            response.sendRedirect("login.jsp?error=Access+Denied");
            return;
        }
        
        response.setContentType("text/html;charset=UTF-8");
        
        // Prevent caching of admin pages
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Expires", "0");
        
        java.io.PrintWriter out = response.getWriter();
        
        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head><title>Admin Dashboard</title>");
        out.println("<style>");
        out.println("body { font-family: Arial, sans-serif; margin: 20px; }");
        out.println(".header { background: #2c3e50; color: white; padding: 15px; border-radius: 5px; }");
        out.println(".nav { margin: 20px 0; }");
        out.println(".nav a { margin-right: 15px; text-decoration: none; color: #3498db; }");
        out.println(".nav a:hover { color: #2980b9; }");
        out.println("table { border-collapse: collapse; width: 100%; margin: 10px 0; }");
        out.println("th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }");
        out.println("th { background-color: #34495e; color: white; }");
        out.println(".logout { float: right; color: #e74c3c; }");
        out.println(".stats { background: #f8f9fa; padding: 15px; border-radius: 5px; margin: 10px 0; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        
        // Header with user info and logout
        out.println("<div class='header'>");
        out.println("<h1>FFCS Mentor System - Admin Dashboard</h1>");
        out.println("<p>Welcome, <strong>" + userName + "</strong> | Role: " + userRole + " | ");
        out.println("<a href='logout.jsp' class='logout'>Logout</a></p>");
        out.println("</div>");
        
        // Navigation
        out.println("<div class='nav'>");
        //out.println("<a href='AdminServlet'>📊 Dashboard</a>");
        out.println("<a href='CandidateServlet'> Manage Users</a>");
        out.println("<a href='CourseServlet'>Manage Courses</a>");
        out.println("<a href='ReviewServlet'>View All Reviews</a>");
       // out.println("<a href='MentorServlet'>👨‍🏫 Manage Professors</a>");
        out.println("</div>");
        
        out.println("<div class='stats'>");
        
        // User Statistics
        try (Connection conn = DbConnection.getConnection()) {
            // Total users count
            String userCountSql = "SELECT COUNT(*) as total_users, " +
                                "SUM(CASE WHEN role = 'admin' THEN 1 ELSE 0 END) as admins, " +
                                "SUM(CASE WHEN role != 'admin' THEN 1 ELSE 0 END) as students " +
                                "FROM student";
            PreparedStatement userCountPs = conn.prepareStatement(userCountSql);
            ResultSet userCountRs = userCountPs.executeQuery();
            
            if (userCountRs.next()) {
                out.println("<h2>📈 User Statistics</h2>");
                out.println("<table>");
                out.println("<tr><th>Total Users</th><th>Admins</th><th>Students</th></tr>");
                out.println("<tr>");
                out.println("<td>" + userCountRs.getInt("total_users") + "</td>");
                out.println("<td>" + userCountRs.getInt("admins") + "</td>");
                out.println("<td>" + userCountRs.getInt("students") + "</td>");
                out.println("</tr>");
                out.println("</table>");
            }
            
            // Course statistics
            String courseSql = "SELECT COUNT(*) as total_courses FROM course";
            PreparedStatement coursePs = conn.prepareStatement(courseSql);
            ResultSet courseRs = coursePs.executeQuery();
            
            String reviewSql = "SELECT COUNT(*) as total_reviews, AVG(rating) as avg_rating FROM review";
            PreparedStatement reviewPs = conn.prepareStatement(reviewSql);
            ResultSet reviewRs = reviewPs.executeQuery();
            
            out.println("<h2>📊 System Overview</h2>");
            out.println("<table>");
            out.println("<tr><th>Total Courses</th><th>Total Reviews</th><th>Average Rating</th></tr>");
            out.println("<tr>");
            
            if (courseRs.next()) {
                out.println("<td>" + courseRs.getInt("total_courses") + "</td>");
            }
            
            if (reviewRs.next()) {
                out.println("<td>" + reviewRs.getInt("total_reviews") + "</td>");
                double avgRating = reviewRs.getDouble("avg_rating");
                out.println("<td>" + (reviewRs.wasNull() ? "N/A" : String.format("%.1f/5", avgRating)) + "</td>");
            }
            
            out.println("</tr>");
            out.println("</table>");
            
            // Recent reviews
            out.println("<h2>📋 Recent Reviews</h2>");
            String recentReviewsSql = "SELECT r.*, s.name as student_name, s.email, " +
                                    "c.code, c.name as course_name " +
                                    "FROM review r " +
                                    "JOIN student s ON r.student_id = s.student_id " +
                                    "JOIN course c ON r.course_id = c.course_id " +
                                    "ORDER BY r.created_at DESC LIMIT 5";
            PreparedStatement recentReviewsPs = conn.prepareStatement(recentReviewsSql);
            ResultSet recentReviewsRs = recentReviewsPs.executeQuery();
            
            if (recentReviewsRs.isBeforeFirst()) {
                out.println("<table>");
                out.println("<tr><th>Student</th><th>Email</th><th>Course</th><th>Rating</th><th>Comment</th><th>Date</th></tr>");
                
                while (recentReviewsRs.next()) {
                    out.println("<tr>");
                    out.println("<td>" + recentReviewsRs.getString("student_name") + "</td>");
                    out.println("<td>" + recentReviewsRs.getString("email") + "</td>");
                    out.println("<td>" + recentReviewsRs.getString("code") + " - " + recentReviewsRs.getString("course_name") + "</td>");
                    out.println("<td>" + recentReviewsRs.getInt("rating") + "/5</td>");
                    
                    String comment = recentReviewsRs.getString("comment");
                    out.println("<td>" + (comment != null && comment.length() > 50 ? 
                                       comment.substring(0, 50) + "..." : comment) + "</td>");
                    
                    out.println("<td>" + recentReviewsRs.getTimestamp("created_at") + "</td>");
                    out.println("</tr>");
                }
                out.println("</table>");
            } else {
                out.println("<p>No reviews found.</p>");
            }
            
        } catch (Exception e) {
            out.println("<p style='color:red'>Error accessing database: " + e.getMessage() + "</p>");
            e.printStackTrace();
        }
        
        out.println("</div>");
        out.println("</body>");
        out.println("</html>");
    }
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        doGet(request, response);
    }
}