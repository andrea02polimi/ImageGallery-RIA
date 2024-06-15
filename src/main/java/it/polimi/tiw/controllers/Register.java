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
import java.util.regex.Pattern;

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

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        usrn = StringEscapeUtils.escapeJava(request.getParameter("username"));
        email = StringEscapeUtils.escapeJava(request.getParameter("email"));
        pwd = StringEscapeUtils.escapeJava(request.getParameter("pwd"));
        rpwd = StringEscapeUtils.escapeJava(request.getParameter("rpwd"));

        if(usrn != null){
            usrn = usrn.trim();
        }
        if(email != null){
            email = email.trim();
        }
        if(pwd != null){
            pwd = pwd.trim();
        }
        if(rpwd != null){
            rpwd = rpwd.trim();
        }

        if (usrn == null || email == null || pwd == null || rpwd == null || usrn.isEmpty() || email.isEmpty() || pwd.isEmpty() || rpwd.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("All fields must be filled in.");
            return;
        }
        
        if(usrn.contains(" ") || usrn.contains("+") || usrn.contains("%") || usrn.contains("/") || 
        		usrn.contains("\\") || usrn.contains(",") || usrn.contains(".") || usrn.contains("<")
        		|| usrn.contains(">") || usrn.contains(":") || usrn.contains("\"") || usrn.contains("|") || 
        		usrn.contains("?") || usrn.contains("*") || usrn.contains("=")){
        	response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Invalid Username");
            return;
        }

        if (!(email == null || email.isEmpty()) && !checkEmailFormat(email)) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Invalid email");
            return;
        }
        if(!rpwd.equals(pwd)) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Second password is different from first.");
            return;
        }

        UserDAO userDAO = new UserDAO(connection);

        try {
            userDAO.registerUser(usrn, email, Security.hashPassword(pwd));
        }catch(java.sql.SQLIntegrityConstraintViolationException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("Nickname already exists, please choose another one");
            return;
        } catch(SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("Registration failed. Please try pater");
            return;
        }
        User user = new User();
        user.setEmail(email);
        user.setUsername(usrn);
        user.setPassword(Security.hashPassword(pwd));

        request.getSession().setAttribute("user", user);
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().println(user.getUsername());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doPost(request, response);
    }

    private boolean checkEmailFormat(String email){
        return Pattern.compile("^(?=.{1,64}@)[A-Za-z0-9_-]+(\\.[A-Za-z0-9_-]+)*@"
                        + "[^-][A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*(\\.[A-Za-z]{2,})$")
                .matcher(email).matches();
    }
}