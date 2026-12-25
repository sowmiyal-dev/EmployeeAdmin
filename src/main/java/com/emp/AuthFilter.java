package com.emp;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;

public class AuthFilter implements Filter {
    @Override
    public void doFilter(ServletRequest rq, ServletResponse rs, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) rq;
        HttpServletResponse res = (HttpServletResponse) rs;
        HttpSession s = req.getSession(false);
        if (s == null || s.getAttribute("user") == null) {
            res.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }
        if ("POST".equals(req.getMethod()) && !s.getAttribute("token").equals(req.getParameter("token"))) {
            res.sendError(403);
            return;
        }
        res.setHeader("Cache-Control", "no-store");
        chain.doFilter(rq, rs);
    }
}
