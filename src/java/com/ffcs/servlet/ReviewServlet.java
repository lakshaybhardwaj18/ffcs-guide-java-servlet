package com.ffcs.servlet;
import com.ffcs.db.DbConnection;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class ReviewServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        java.io.PrintWriter out = response.getWriter();
        // Add this at the beginning of doGet method in each servlet
HttpSession session = request.getSession();
String userName = (String) session.getAttribute("user");
String userRole = (String) session.getAttribute("role");

if (userName == null) {
    response.sendRedirect("login.jsp");
    return;
}

// Then in the HTML output, add this header:
out.println("<div style='background: #34495e; color: white; padding: 10px; border-radius: 5px; margin-bottom: 20px;'>");
out.println("<h2>FFCS Guide</h2>");
out.println("<p>Welcome, <strong>" + userName + "</strong> | Role: " + userRole + " | ");
out.println("<a href='logout.jsp' style='color: #e74c3c;'>Logout</a></p>");
out.println("</div>");
        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head><title>Course Reviews</title>");
        out.println("<style>");
        out.println("table { border-collapse: collapse; width: 98%; margin: 10px; }");
        out.println("th, td { border: 1px solid #ddd; padding: 10px; text-align: left; }");
        out.println("th { background-color: #2196F3; color: white; }");
        out.println(".rating { color: #FF9800; font-weight: bold; }");
        out.println(".high-workload { color: #F44336; }");
        out.println(".medium-workload { color: #FF9800; }");
        out.println(".low-workload { color: #4CAF50; }");
        out.println(".btn { background-color: #4CAF50; color: white; padding: 10px 15px; text-decoration: none; border-radius: 4px; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<h1>📚 Course Reviews & Ratings</h1>");
        out.println("<p><a href='AddReviewServlet' class='btn'>➕ Add New Review</a></p>");
        
        try (Connection conn = DbConnection.getConnection()) {
            
            // Course Reviews (Anonymous)
            String courseReviewSql = "SELECT r.*, " +
                                   "c.name as course_name, c.code as course_code, " +
                                   "p.name as professor_name " +
                                   "FROM review r " +
                                   "JOIN course c ON r.course_id = c.course_id " +
                                   "JOIN professor p ON c.prof_id = p.prof_id " +
                                   "ORDER BY r.created_at DESC";
            
            PreparedStatement courseReviewPs = conn.prepareStatement(courseReviewSql);
            ResultSet courseReviewRs = courseReviewPs.executeQuery();
            
            out.println("<h2>📖 Course Reviews</h2>");
            out.println("<table>");
            out.println("<tr>");
            out.println("<th>Course</th>");
            out.println("<th>Professor</th>");
            out.println("<th>Rating</th>");
            out.println("<th>Workload</th>");
            out.println("<th>Comment</th>");
            out.println("<th>Date</th>");
            out.println("</tr>");
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy");
            
            while (courseReviewRs.next()) {
                String workload = courseReviewRs.getString("workload");
                String workloadClass = "medium-workload";
                
                if ("High".equalsIgnoreCase(workload)) {
                    workloadClass = "high-workload";
                } else if ("Low".equalsIgnoreCase(workload)) {
                    workloadClass = "low-workload";
                }
                
                out.println("<tr>");
                out.println("<td><strong>" + courseReviewRs.getString("course_code") + "</strong><br>" + 
                           courseReviewRs.getString("course_name") + "</td>");
                out.println("<td>" + courseReviewRs.getString("professor_name") + "</td>");
                out.println("<td class='rating'>" + getStarRating(courseReviewRs.getInt("rating")) + "</td>");
                out.println("<td class='" + workloadClass + "'><strong>" + workload + "</strong></td>");
                out.println("<td>" + courseReviewRs.getString("comment") + "</td>");
                out.println("<td>" + dateFormat.format(courseReviewRs.getTimestamp("created_at")) + "</td>");
                out.println("</tr>");
            }
            out.println("</table>");
            
            // Professor Rating Summary
            out.println("<h2>👨‍🏫 Professor Ratings</h2>");
            String profStatsSql = "SELECT p.prof_id, p.name as professor_name, p.department, " +
                                "AVG(r.rating) as avg_rating, " +
                                "COUNT(r.review_id) as review_count " +
                                "FROM professor p " +
                                "LEFT JOIN course c ON p.prof_id = c.prof_id " +
                                "LEFT JOIN review r ON c.course_id = r.course_id " +
                                "GROUP BY p.prof_id, p.name, p.department " +
                                "HAVING COUNT(r.review_id) > 0 " +
                                "ORDER BY avg_rating DESC";
            
            PreparedStatement profStatsPs = conn.prepareStatement(profStatsSql);
            ResultSet profStatsRs = profStatsPs.executeQuery();
            
            out.println("<table>");
            out.println("<tr><th>Professor</th><th>Department</th><th>Average Rating</th><th>Reviews</th></tr>");
            
            while (profStatsRs.next()) {
                double avgRating = profStatsRs.getDouble("avg_rating");
                out.println("<tr>");
                out.println("<td><strong>" + profStatsRs.getString("professor_name") + "</strong></td>");
                out.println("<td>" + profStatsRs.getString("department") + "</td>");
                out.println("<td class='rating'>" + String.format("%.1f", avgRating) + "/5 " + 
                           getStarRating((int) Math.round(avgRating)) + "</td>");
                out.println("<td>" + profStatsRs.getInt("review_count") + "</td>");
                out.println("</tr>");
            }
            out.println("</table>");
            
        } catch (Exception e) {
            out.println("<p style='color:red'>Error: " + e.getMessage() + "</p>");
            e.printStackTrace();
        }
        
        out.println("<br><a href='AdminServlet'>🏠 Back to Home</a>");
        out.println("</body>");
        out.println("</html>");
    }
    
    private String getStarRating(int rating) {
        StringBuilder stars = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            if (i < rating) {
                stars.append("★");
            } else {
                stars.append("☆");
            }
        }
        return stars.toString();
    }
}