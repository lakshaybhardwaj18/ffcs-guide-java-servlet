<%
// Invalidate the session
HttpSession currentSession = request.getSession(false);
if (currentSession != null) {
    currentSession.invalidate();
}

// Prevent caching
response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
response.setHeader("Pragma", "no-cache"); 
response.setHeader("Expires", "0");
%>

<!DOCTYPE html>
<html>
<head>
    <title>Logout</title>
    <style>
        body { 
            font-family: Arial, sans-serif; 
            margin: 0; 
            padding: 0; 
            display: flex; 
            justify-content: center; 
            align-items: center; 
            height: 100vh; 
            background: #f5f5f5; 
        }
        .container { 
            text-align: center; 
            background: white; 
            padding: 40px; 
            border-radius: 8px; 
            box-shadow: 0 2px 10px rgba(0,0,0,0.1); 
        }
        .message { 
            color: #27ae60; 
            font-size: 18px; 
            margin-bottom: 20px; 
        }
        .redirect { 
            color: #7f8c8d; 
            margin-top: 20px; 
        }
    </style>
</head>
<body>
    <div class="container">
        <div class="message">? You have been logged out successfully!</div>
        <p>Redirecting to login page...</p>
        <div class="redirect">If not redirected, <a href="login.jsp">click here</a></div>
    </div>
    
    <script>
        setTimeout(function() {
            window.location.href = "login.jsp";
        }, 2000); // Redirect after 2 seconds
    </script>
</body>
</html>