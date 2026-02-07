<%
// Add this at the VERY TOP of the file, before any HTML
response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
response.setHeader("Pragma", "no-cache");
response.setHeader("Expires", "0");

HttpSession session = request.getSession(false);
if (session == null || session.getAttribute("user") == null) {
    response.sendRedirect("login.jsp");
    return;
}

String currentUser = (String) session.getAttribute("user");
String currentRole = (String) session.getAttribute("role");
%>
<%@ page import="java.sql.*" %>
<html>
<head><title>Candidates</title></head>
<body>
<h2>Candidate List</h2>
<table border="1">
<tr><th>RNo</th><th>Name</th><th>Qualification</th></tr>
<%
ResultSet rs = (ResultSet)request.getAttribute("candidates");
while(rs != null && rs.next()) {
%>
<tr>
<td><%= rs.getInt("rno") %></td>
<td><%= rs.getString("name") %></td>
<td><%= rs.getString("high_qual") %></td>
</tr>
<% } %>
</table>
<br>
<a href="MentorServlet">View Mentors</a>
</body>
</html>
