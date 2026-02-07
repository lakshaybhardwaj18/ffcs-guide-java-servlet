package com.ffcs.servlet;
import com.ffcs.db.DbConnection;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class CandidateServlet extends HttpServlet {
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
out.println("<h2>FFCS Mentor System</h2>");
out.println("<p>Welcome, <strong>" + userName + "</strong> | Role: " + userRole + " | ");
out.println("<a href='index.html' style='color: #e74c3c;'>Logout</a></p>");
out.println("</div>");
        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<title>Student List</title>");
        out.println("<style>");
        out.println("table { border-collapse: collapse; width: 80%; margin: 20px; }");
        out.println("th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }");
        out.println("th { background-color: #4CAF50; color: white; }");
        out.println("tr:nth-child(even) { background-color: #f2f2f2; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<h1>Student List</h1>");
        
        try (Connection conn = DbConnection.getConnection()) {
            out.println("<p style='color:green'>✅ Database connected successfully!</p>");
            
            String sql = "SELECT * FROM student WHERE role != 'admin' ORDER BY student_id";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            out.println("<table>");
            out.println("<tr>");
            out.println("<th>Student ID</th>");
            out.println("<th>Name</th>");
            out.println("<th>Email</th>");
            out.println("<th>Role</th>");
            out.println("<th>Department</th>");
            out.println("</tr>");
            
            while (rs.next()) {
                out.println("<tr>");
                out.println("<td>" + rs.getInt("student_id") + "</td>");
                out.println("<td>" + rs.getString("name") + "</td>");
                out.println("<td>" + rs.getString("email") + "</td>");
                out.println("<td>" + rs.getString("role") + "</td>");
                out.println("<td>" + rs.getString("department") + "</td>");
                out.println("</tr>");
            }
            
            out.println("</table>");
            
            // Show enrolled courses
            out.println("<h2>Enrolled Courses</h2>");
            String enrollSql = "SELECT s.name as student_name, c.name as course_name, p.name as professor " +
                             "FROM student_course sc " +
                             "JOIN student s ON sc.student_id = s.student_id " +
                             "JOIN course c ON sc.course_id = c.course_id " +
                             "JOIN professor p ON c.prof_id = p.prof_id " +
                             "ORDER BY s.name";
            
            PreparedStatement enrollPs = conn.prepareStatement(enrollSql);
            ResultSet enrollRs = enrollPs.executeQuery();
            
            out.println("<table>");
            out.println("<tr><th>Student</th><th>Course</th><th>Professor</th></tr>");
            
            while (enrollRs.next()) {
                out.println("<tr>");
                out.println("<td>" + enrollRs.getString("student_name") + "</td>");
                out.println("<td>" + enrollRs.getString("course_name") + "</td>");
                out.println("<td>" + enrollRs.getString("professor") + "</td>");
                out.println("</tr>");
            }
            out.println("</table>");
            
        } catch (Exception e) {
            out.println("<p style='color:red'>❌ Error: " + e.getMessage() + "</p>");
            e.printStackTrace();
        }
        
        out.println("<br><a href='AdminServlet'>Back to Home</a>");
        out.println("</body>");
        out.println("</html>");
    }
}