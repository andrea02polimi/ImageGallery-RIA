package it.polimi.tiw.controllers;

import it.polimi.tiw.beans.User;
import it.polimi.tiw.dao.UserDAO;
import it.polimi.tiw.utils.ConnectionHandler;
import it.polimi.tiw.utils.Security;
import org.apache.commons.lang.StringEscapeUtils;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

@WebServlet("/Register")
@MultipartConfig
public class Register extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private Connection connection = null;

    public Register() {
        super();
    }
    @Override
    public void init() throws ServletException {
        connection = ConnectionHandler.getConnection(getServletContext());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {

        String email;
        String usrn;
        String pwd;
        String rpwd;

        usrn = StringEscapeUtils.escapeJava(request.getParameter("username"));
        email = StringEscapeUtils.escapeJava(request.getParameter("email"));
        pwd = StringEscapeUtils.escapeJava(request.getParameter("pwd"));
        rpwd = StringEscapeUtils.escapeJava(request.getParameter("rpwd"));

        UserDAO userDAO = new UserDAO(connection);

        try {
            userDAO.registerUser(usrn, email, Security.hashPassword(pwd));
        }catch(SQLException e) {
            return;
        }
        User user = new User();
        user.setEmail(email);
        user.setUsername(usrn);
        user.setPassword(Security.hashPassword(pwd));
        //response.setStatus(HttpServletResponse.SC_OK);
        request.getSession().setAttribute("user", user);
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().println(user.getUsername());
    }
}