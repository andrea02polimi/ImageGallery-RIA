package it.polimi.tiw.controllers;

import it.polimi.tiw.beans.User;
import it.polimi.tiw.dao.CommentDAO;
import it.polimi.tiw.dao.ImageDAO;
import it.polimi.tiw.utils.ConnectionHandler;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

@WebServlet("/AddComment")
@MultipartConfig
public class AddComment extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private Connection connection;

    public AddComment() {
        super();
    }

    @Override
    public void init() throws ServletException {
        connection = ConnectionHandler.getConnection(getServletContext());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        CommentDAO commentDAO = new CommentDAO(connection);
        String username = ((User)request.getSession().getAttribute("user")).getUsername();
        String comment;
        String idImageParam = null;
        comment = request.getParameter("comment");
        if(comment != null) {
            comment = comment.trim();
        }
        idImageParam = request.getParameter("idImage");
        int idImage;


        try {
            idImage = Integer.parseInt(idImageParam);
        } catch (NumberFormatException e){
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Wrong idImage parameter!");
            return;
        }

        if(isNullOrEmpty(comment)) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Comment can not be empty!");
            return;
        }

        try {
            ImageDAO imageDAO = new ImageDAO(connection);
            if(imageDAO.getImage(idImage) == null) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().println("This image does not exists!");
                return;
            }
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("Unable to add comment, please try later");
            return;
        }

        try {
            commentDAO.createComment(username, comment, idImage);
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("Unable to add comment, please try later");
            return;
        }

        response.setStatus(HttpServletResponse.SC_OK);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doPost(request, response);
    }

    private boolean isNullOrEmpty(String... strings){
        for(String string : strings)
            if(string == null || string.isEmpty()) return true;
        return false;
    }
}
