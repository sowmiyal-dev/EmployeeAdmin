<%@ page contentType="text/html;charset=UTF-8" import="java.util.*" %>
<%!
  String esc(String s) {
      return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
  }
%>
<%
  List<String[]> list = (List<String[]>) request.getAttribute("employees");
  if (list == null) { response.sendRedirect("employees"); return; }
  String editId = request.getParameter("edit");
  String[] f = {"", "", "", "", ""};
  for (String[] e : list) if (e[0].equals(editId)) f = e;
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Employee register</title>
<link rel="stylesheet" href="style.css">
</head>
<body>
<h1>Employee register</h1>
<p><a href="register.jsp">Add user</a> | <a href="logout">Log out</a></p>
<p class="msg"><%= "duplicate".equals(request.getParameter("msg")) ? "That email is already used." : "invalid".equals(request.getParameter("msg")) ? "Check the details and try again." : "" %></p>
<form action="employees" method="post">
  <input type="hidden" name="token" value="<%= session.getAttribute("token") %>">
  <input type="hidden" name="id" value="<%= f[0] %>">
  <input name="name" placeholder="Name" value="<%= esc(f[1]) %>" required>
  <input name="email" type="email" placeholder="Email" value="<%= esc(f[2]) %>" required>
  <input name="department" placeholder="Department" value="<%= esc(f[3]) %>" required>
  <input name="salary" type="number" step="0.01" min="0" placeholder="Salary" value="<%= f[4] %>" required>
  <button><%= f[0].isEmpty() ? "Add employee" : "Update employee" %></button>
</form>
<p><input id="search" type="search" placeholder="Search employees"> <b id="count"><%= list.size() %></b> employees</p>
<div class="wrap">
<table>
  <thead>
  <tr><th>ID</th><th>Name</th><th>Email</th><th>Department</th><th>Salary</th><th>Actions</th></tr>
  </thead>
  <tbody id="rows">
  <% for (String[] e : list) { %>
  <tr>
    <td><%= e[0] %></td><td><%= esc(e[1]) %></td><td><%= esc(e[2]) %></td><td><%= esc(e[3]) %></td><td><%= e[4] %></td>
    <td>
      <a href="employees?edit=<%= e[0] %>">Edit</a>
      <form action="employees" method="post" onsubmit="return confirm('Delete this employee?')">
        <input type="hidden" name="token" value="<%= session.getAttribute("token") %>">
        <input type="hidden" name="action" value="delete">
        <input type="hidden" name="id" value="<%= e[0] %>">
        <button>Delete</button>
      </form>
    </td>
  </tr>
  <% } %>
  </tbody>
</table>
</div>
<script>
const search = document.getElementById('search');
let lastActive = Date.now();
['click','keydown','mousemove','touchstart'].forEach(t => addEventListener(t, () => lastActive = Date.now()));
function filter() {
  const q = search.value.toLowerCase();
  document.querySelectorAll('#rows tr').forEach(r => r.hidden = !r.textContent.toLowerCase().includes(q));
}
search.addEventListener('input', filter);
setInterval(async () => {
  if (Date.now() - lastActive > 15 * 60 * 1000) { location = 'logout'; return; }
  try {
    const res = await fetch('employees');
    if (res.url.includes('login.jsp')) { location = res.url; return; }
    if (!res.ok) return;
    const doc = new DOMParser().parseFromString(await res.text(), 'text/html');
    for (const id of ['rows', 'count']) document.getElementById(id).innerHTML = doc.getElementById(id).innerHTML;
    filter();
  } catch (e) { /* server unreachable: try again next time */ }
}, 5000);
</script>
</body>
</html>
