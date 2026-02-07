package com.ffcs.servlet;

import com.ffcs.db.DbConnection;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class AddReviewServlet extends HttpServlet {
    
    // Display the review form
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        java.io.PrintWriter out = response.getWriter();
        
        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head><title>Add Review</title>");
        out.println("<style>");
        out.println("form { max-width: 500px; margin: 20px; padding: 20px; border: 1px solid #ddd; }");
        out.println("label { display: block; margin: 10px 0 5px; }");
        out.println("select, textarea, input { width: 100%; padding: 8px; margin-bottom: 10px; }");
        out.println(".btn { background-color: #4CAF50; color: white; padding: 10px 15px; border: none; border-radius: 4px; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<h1>➕ Add Course Review</h1>");
        
        try (Connection conn = DbConnection.getConnection()) {
            // Get available courses
            String courseSql = "SELECT c.course_id, c.code, c.name, p.name as professor " +
                             "FROM course c JOIN professor p ON c.prof_id = p.prof_id " +
                             "ORDER BY c.code";
            PreparedStatement coursePs = conn.prepareStatement(courseSql);
            var courseRs = coursePs.executeQuery();
            
            out.println("<form action='AddReviewServlet' method='post'>");
            out.println("<label for='course'>Select Course:</label>");
            out.println("<select name='course_id' id='course' required>");
            out.println("<option value=''>-- Choose a Course --</option>");
            
            while (courseRs.next()) {
                out.println("<option value='" + courseRs.getInt("course_id") + "'>");
                out.println(courseRs.getString("code") + " - " + courseRs.getString("name"));
                out.println(" (Prof. " + courseRs.getString("professor") + ")");
                out.println("</option>");
            }
            out.println("</select>");
            
            out.println("<label for='rating'>Rating (1-5 stars):</label>");
            out.println("<select name='rating' id='rating' required>");
            out.println("<option value=''>-- Select Rating --</option>");
            out.println("<option value='5'>★★★★★ - Excellent</option>");
            out.println("<option value='4'>★★★★☆ - Very Good</option>");
            out.println("<option value='3'>★★★☆☆ - Good</option>");
            out.println("<option value='2'>★★☆☆☆ - Fair</option>");
            out.println("<option value='1'>★☆☆☆☆ - Poor</option>");
            out.println("</select>");
            
            out.println("<label for='workload'>Workload:</label>");
            out.println("<select name='workload' id='workload' required>");
            out.println("<option value=''>-- Select Workload --</option>");
            out.println("<option value='Low'>Low</option>");
            out.println("<option value='Medium'>Medium</option>");
            out.println("<option value='High'>High</option>");
            out.println("</select>");
            
            out.println("<label for='comment'>Your Review (Anonymous):</label>");
            out.println("<textarea name='comment' id='comment' rows='4' placeholder='Share your experience with this course...' required></textarea>");
            
            out.println("<input type='submit' value='Submit Review' class='btn'>");
            out.println("</form>");
            
        } catch (Exception e) {
            out.println("<p style='color:red'>Error loading courses: " + e.getMessage() + "</p>");
        }
        
        out.println("<br><a href='ReviewServlet'>← Back to Reviews</a>");
        out.println("</body>");
        out.println("</html>");
    }
    
    // Process the review form submission
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        
        HttpSession session = request.getSession();
        Integer studentId = (Integer) session.getAttribute("user_id");
        
        if (studentId == null) {
            response.sendRedirect("login.jsp?error=Please+login+to+submit+review");
            return;
        }
        int courseId = Integer.parseInt(request.getParameter("course_id"));
        int rating = Integer.parseInt(request.getParameter("rating"));
        String workload = request.getParameter("workload");
        String comment = request.getParameter("comment");
        
        try (Connection conn = DbConnection.getConnection()) {
            String sql = "INSERT INTO review (student_id, course_id, rating, workload, comment, created_at) " +
                        "VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ps.setInt(3, rating);
            ps.setString(4, workload);
            ps.setString(5, comment);
            
            ps.executeUpdate();
            response.sendRedirect("ReviewServlet?success=Review+submitted+successfully");
            
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("AddReviewServlet?error=Error+submitting+review");
        }
    }
}