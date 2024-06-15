package it.polimi.tiw.filter;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

public class LoginChecker implements Filter {
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        // If the user is not logged in (not present in session) redirect to the login
        System.out.print("Login checker filter executing ...\n");

        HttpServletRequest req = (HttpServletRequest) servletRequest;
        HttpServletResponse res = (HttpServletResponse) servletResponse;
        String loginpath = req.getServletContext().getContextPath() + "/index.html";

        HttpSession session = req.getSession();
        if (session.isNew() || session.getAttribute("user") == null || session.getAttribute("user").equals("")) {
            res.setStatus(403);
            res.setHeader("Location", loginpath);
            System.out.print("Login checker FAILED...\n");
            return;
        }

        filterChain.doFilter(req, res);
    }

    @Override
    public void destroy() {
    }
}