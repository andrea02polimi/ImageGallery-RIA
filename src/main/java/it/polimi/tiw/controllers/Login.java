package it.polimi.tiw.controllers;

import java.io.IOException;

import java.sql.Connection;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


import it.polimi.tiw.beans.User;
import it.polimi.tiw.dao.UserDAO;
import it.polimi.tiw.utils.ConnectionHandler;
import it.polimi.tiw.utils.Security;


@WebServlet("/Login")
@MultipartConfig
public class Login extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private Connection connection;

	public Login() {
		super();
	}

	@Override
	public void init() throws ServletException {
		connection = ConnectionHandler.getConnection(getServletContext());
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		req.setCharacterEncoding("UTF-8");
		resp.setContentType("text/html;charset=UTF-8");

		String usrn = req.getParameter("username");
		String pwd = req.getParameter("pwd");

		if(usrn != null) {
			usrn = usrn.trim();
		}
		if(pwd != null) {
			pwd = pwd.trim();
		}

		if (usrn == null || pwd == null || usrn.isEmpty() || pwd.isEmpty() ) {
			resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			resp.getWriter().println("All fields must be filled in");
			return;
		}

		UserDAO userDAO = new UserDAO(connection);

		User user;
		try {
			// Checking validity of credentials
			user = userDAO.checkCredentials(usrn, Security.hashPassword(pwd));
		} catch (SQLException e) {
			resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			resp.getWriter().println("Internal server error, retry later");
			return;
		}

		if(user == null){
			resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			resp.getWriter().println("Incorrect credentials");
		}else{
			req.getSession().setAttribute("user", user);
			resp.setStatus(HttpServletResponse.SC_OK);
			resp.setContentType("application/json");
			resp.setCharacterEncoding("UTF-8");
			resp.getWriter().println(usrn);
		}
	}

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
		doPost(request,response);
	}

	@Override
	public void destroy() {
		try{
			ConnectionHandler.closeConnection(connection);
		}catch(SQLException e){
			e.printStackTrace();
		}
	}
}
