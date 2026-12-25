<%@ page contentType="text/html;charset=UTF-8" %>
<%
  String m = request.getParameter("msg");
  String text = "";
  if ("closed".equals(m)) text = "Ask the admin to log in and create your account.";
  if ("invalid".equals(m)) text = "Check the username and password (at least 6 characters).";
  if ("taken".equals(m)) text = "That username is taken. Choose another.";
  if ("registered".equals(m)) text = "Registered. Log in now.";
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Register</title>
<link rel="stylesheet" href="style.css">
</head>
<body class="auth">
<h1>Register</h1>
<p class="msg"><%= text %></p>
<form action="register" method="post">
  <input name="username" placeholder="Username" maxlength="50" required>
  <input name="password" type="password" placeholder="Password" minlength="6" required>
  <button>Register</button>
</form>
<a href="login.jsp">Already registered? Log in</a>
</body>
</html>
