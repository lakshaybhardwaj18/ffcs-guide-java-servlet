<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
// PREVENT CACHING - Add these headers first
response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
response.setHeader("Pragma", "no-cache");
response.setHeader("Expires", "0");

// Check if user is already logged in
HttpSession existingSession = request.getSession(false);
if (existingSession != null && existingSession.getAttribute("user") != null) {
    // User already logged in, redirect to appropriate page
    String role = (String) existingSession.getAttribute("role");
    if ("admin".equals(role)) {
        response.sendRedirect("AdminServlet");
    } else {
        response.sendRedirect("UserDashboardServlet");
    }
    return;
}

// Check for redirect action
String action = request.getParameter("action");
String redirectTo = "UserDashboardServlet"; // default

if ("view_courses".equals(action)) {
    redirectTo = "CourseServlet";
} else if ("view_reviews".equals(action)) {
    redirectTo = "ReviewServlet";
}

// Store in session for after login
HttpSession newSession = request.getSession();
newSession.setAttribute("redirectAfterLogin", redirectTo);

String error = request.getParameter("error");
String message = request.getParameter("message");

// DEBUG: Print what's being stored
System.out.println("DEBUG - Action: " + action);
System.out.println("DEBUG - RedirectTo: " + redirectTo);
System.out.println("DEBUG - Session ID: " + newSession.getId());
%>

<!DOCTYPE html>
<html>
<head>
    <title>Login - FFCS Guide</title>
    <meta http-equiv="Cache-Control" content="no-cache, no-store, must-revalidate">
    <meta http-equiv="Pragma" content="no-cache">
    <meta http-equiv="Expires" content="0">
    <style>
        body { 
            font-family: Arial, sans-serif; 
            margin: 0;
            padding: 0;
            background: #f5f5f5;
            display: flex;
            justify-content: center;
            align-items: center;
            min-height: 100vh;
        }
        .container { 
            max-width: 400px; 
            width: 100%;
            background: white; 
            padding: 40px; 
            border-radius: 8px; 
            box-shadow: 0 2px 10px rgba(0,0,0,0.1); 
        }
        .form-group { 
            margin: 20px 0; 
        }
        label { 
            display: block; 
            margin-bottom: 8px; 
            font-weight: bold; 
            color: #333; 
        }
        input[type="text"], input[type="password"] { 
            width: 100%; 
            padding: 12px; 
            border: 1px solid #ddd; 
            border-radius: 4px; 
            box-sizing: border-box;
            font-size: 16px;
        }
        input[type="text"]:focus, input[type="password"]:focus {
            border-color: #3498db;
            outline: none;
            box-shadow: 0 0 5px rgba(52, 152, 219, 0.3);
        }
        button { 
            width: 100%;
            background: #3498db; 
            color: white; 
            padding: 14px; 
            border: none; 
            border-radius: 4px; 
            cursor: pointer; 
            font-size: 16px;
            font-weight: bold;
            margin-top: 10px;
        }
        button:hover { 
            background: #2980b9; 
        }
        .error { 
            color: #e74c3c; 
            margin: 15px 0; 
            padding: 12px;
            background: #ffeaea;
            border-radius: 4px;
            border-left: 4px solid #e74c3c;
            font-size: 14px;
        }
        .success { 
            color: #27ae60; 
            margin: 15px 0; 
            padding: 12px;
            background: #e8f5e8;
            border-radius: 4px;
            border-left: 4px solid #27ae60;
            font-size: 14px;
        }
        .back-link { 
            display: block; 
            text-align: center; 
            margin-top: 25px; 
            color: #7f8c8d; 
            text-decoration: none;
            font-size: 14px;
        }
        .back-link:hover { 
            color: #34495e; 
        }
        h1 { 
            text-align: center; 
            color: #2c3e50; 
            margin-bottom: 30px; 
            font-size: 24px;
        }
        .login-options {
            text-align: center;
            margin: 20px 0;
            font-size: 14px;
            color: #7f8c8d;
        }
        .login-options a {
            color: #3498db;
            text-decoration: none;
            margin: 0 10px;
        }
        .login-options a:hover {
            text-decoration: underline;
        }
    </style>
</head>
<body>
    <div class="container">
        <h1>Login to FFCS Guide</h1>
        
        <% if (message != null && "logged_out".equals(message)) { %>
            <div class="success">
                ✅ You have been successfully logged out.
            </div>
        <% } %>
        
        <% if (error != null) { %>
            <div class="error">
                <% 
                if ("Invalid+Credentials".equals(error)) {
                    out.print("Invalid username or password. Please try again.");
                } else if ("Database+Error".equals(error)) {
                    out.print("System error occurred. Please contact administrator.");
                } else if ("Please+login+first".equals(error)) {
                    out.print("Please login to access this page.");
                } else {
                    out.print("Login failed. Please try again.");
                }
                %>
            </div>
        <% } %>
        
        <form action="LoginServlet" method="post" id="loginForm">
            <div class="form-group">
                <label for="uname">Email:</label>
                <input type="text" id="uname" name="uname" required placeholder="Enter your email" autocomplete="username">
            </div>
            
            <div class="form-group">
                <label for="pass">Password:</label>
                <input type="password" id="pass" name="pass" required placeholder="Enter your password" autocomplete="current-password">
            </div>
            
            <button type="submit" id="loginBtn">Login</button>
        </form>

        <div class="login-options">
            Quick Access: 
            <a href="login.jsp?action=view_courses">View Courses</a> | 
            <a href="login.jsp?action=view_reviews">View Reviews</a>
        </div>
        
        <a href="index.html" class="back-link">← Back to Home Page</a>
    </div>

    <script>
        // Prevent form resubmission on page refresh
        if (window.history.replaceState) {
            window.history.replaceState(null, null, window.location.href);
        }

        // Add loading state to login button
        document.getElementById('loginForm').addEventListener('submit', function() {
            var btn = document.getElementById('loginBtn');
            btn.innerHTML = 'Logging in...';
            btn.disabled = true;
        });

        // Clear any stored form data
        window.onload = function() {
            document.getElementById('loginForm').reset();
        };
    </script>
</body>
</html>