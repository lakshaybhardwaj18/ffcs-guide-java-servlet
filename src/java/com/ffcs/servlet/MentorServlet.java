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

public class MentorServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {

        try (Connection conn = DbConnection.getConnection()) {
            String sql = "SELECT mentor_id, name, expertise FROM mentor";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            request.setAttribute("mentors", rs);
            request.getRequestDispatcher("mentors.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
