<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
// Prevent caching
response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
response.setHeader("Pragma", "no-cache");
response.setHeader("Expires", "0");

String error = request.getParameter("error");
String success = request.getParameter("success");
%>

<!DOCTYPE html>
<html>
<head>
    <title>Register - FFCS Mentor System</title>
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
            max-width: 450px; 
            width: 100%;
            background: white; 
            padding: 40px; 
            border-radius: 8px; 
            box-shadow: 0 2px 10px rgba(0,0,0,0.1); 
        }
        .form-group { 
            margin: 15px 0; 
        }
        label { 
            display: block; 
            margin-bottom: 5px; 
            font-weight: bold; 
            color: #333; 
            font-size: 14px;
        }
        input[type="text"], input[type="email"], input[type="password"], select { 
            width: 100%; 
            padding: 10px; 
            border: 1px solid #ddd; 
            border-radius: 4px; 
            box-sizing: border-box;
            font-size: 14px;
        }
        input:focus, select:focus {
            border-color: #3498db;
            outline: none;
            box-shadow: 0 0 5px rgba(52, 152, 219, 0.3);
        }
        button { 
            width: 100%;
            background: #27ae60; 
            color: white; 
            padding: 12px; 
            border: none; 
            border-radius: 4px; 
            cursor: pointer; 
            font-size: 16px;
            font-weight: bold;
            margin-top: 10px;
        }
        button:hover { 
            background: #219653; 
        }
        .error { 
            color: #e74c3c; 
            margin: 15px 0; 
            padding: 10px;
            background: #ffeaea;
            border-radius: 4px;
            border-left: 4px solid #e74c3c;
            font-size: 14px;
        }
        .success { 
            color: #27ae60; 
            margin: 15px 0; 
            padding: 10px;
            background: #e8f5e8;
            border-radius: 4px;
            border-left: 4px solid #27ae60;
            font-size: 14px;
        }
        .back-link { 
            display: block; 
            text-align: center; 
            margin-top: 20px; 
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
            margin-bottom: 10px; 
            font-size: 24px;
        }
        .subtitle {
            text-align: center;
            color: #7f8c8d;
            margin-bottom: 30px;
            font-size: 14px;
        }
        .form-row {
            display: flex;
            gap: 15px;
        }
        .form-row .form-group {
            flex: 1;
        }
    </style>
</head>
<body>
    <div class="container">
        <h1>Create Account</h1>
        <p class="subtitle">Join FFCS Mentor System</p>
        
        <% if (success != null && "true".equals(success)) { %>
            <div class="success">
                ✅ Registration successful! You can now login with your credentials.
            </div>
        <% } %>
        
        <% if (error != null) { %>
            <div class="error">
                <% 
                if ("email_exists".equals(error)) {
                    out.print("Email already exists. Please use a different email.");
                } else if ("database_error".equals(error)) {
                    out.print("System error occurred. Please try again.");
                } else if ("password_mismatch".equals(error)) {
                    out.print("Passwords do not match. Please try again.");
                } else if ("password_too_short".equals(error)) {
                    out.print("Password must be at least 4 characters long.");
                } else {
                    out.print("Registration failed. Please try again.");
                }
                %>
            </div>
        <% } %>
        
        <form action="RegisterServlet" method="post" id="registerForm">
            <div class="form-group">
                <label for="name">Full Name:</label>
                <input type="text" id="name" name="name" required placeholder="Enter your full name">
            </div>
            
            <div class="form-group">
                <label for="email">Email:</label>
                <input type="email" id="email" name="email" required placeholder="Enter your email">
            </div>
            
            <div class="form-row">
                <div class="form-group">
                    <label for="password">Password:</label>
                    <input type="password" id="password" name="password" required placeholder="Create password" minlength="4">
                </div>
                
                <div class="form-group">
                    <label for="confirmPassword">Confirm Password:</label>
                    <input type="password" id="confirmPassword" name="confirmPassword" required placeholder="Confirm password">
                </div>
            </div>
            
            <div class="form-group">
                <label for="department">Department:</label>
                <select id="department" name="department" required>
                    <option value="">Select Department</option>
                    <option value="CSE">Computer Science (CSE)</option>
                    <option value="IT">Information Technology (IT)</option>
                    <option value="ECE">Electronics (ECE)</option>
                    <option value="ME">Mechanical Engineering</option>
                    <option value="CE">Civil Engineering</option>
                    <option value="EE">Electrical Engineering</option>
                    <option value="Other">Other</option>
                </select>
            </div>
            
            <button type="submit" id="registerBtn">Create Account</button>
        </form>
        
        <div style="text-align: center; margin: 20px 0; color: #7f8c8d;">
            Already have an account? <a href="login.jsp" style="color: #3498db;">Login here</a>
        </div>
        
        <a href="index.html" class="back-link">← Back to Home</a>
    </div>

    <script>
        // Password confirmation validation
        document.getElementById('registerForm').addEventListener('submit', function(e) {
            var password = document.getElementById('password').value;
            var confirmPassword = document.getElementById('confirmPassword').value;
            
            if (password !== confirmPassword) {
                e.preventDefault();
                alert('Passwords do not match. Please check and try again.');
                return false;
            }
            
            if (password.length < 4) {
                e.preventDefault();
                alert('Password must be at least 4 characters long.');
                return false;
            }
            
            // Show loading state
            var btn = document.getElementById('registerBtn');
            btn.innerHTML = 'Creating Account...';
            btn.disabled = true;
        });

        // Prevent form resubmission
        if (window.history.replaceState) {
            window.history.replaceState(null, null, window.location.href);
        }
    </script>
</body>
</html>