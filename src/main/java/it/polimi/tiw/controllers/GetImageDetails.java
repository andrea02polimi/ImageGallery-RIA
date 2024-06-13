package it.polimi.tiw.controllers;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import it.polimi.tiw.beans.Comment;
import it.polimi.tiw.beans.Image;
import it.polimi.tiw.dao.CommentDAO;
import it.polimi.tiw.dao.ImageDAO;
import it.polimi.tiw.utils.ConnectionHandler;
import it.polimi.tiw.utils.ImageDetails;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/GetImageDetails")
public class GetImageDetails extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private Connection connection;

    public GetImageDetails() {
        super();
    }

    @Override
    public void init() throws ServletException {
        connection = ConnectionHandler.getConnection(getServletContext());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        if (session.isNew() || session.getAttribute("user") == null || session.getAttribute("user").equals("")) {
            String loginpath = getServletContext().getContextPath() + "/index.html";
            response.sendRedirect(loginpath);
            return;
        }
        ImageDAO imageDAO = new ImageDAO(connection);
        CommentDAO commentDAO = new CommentDAO(connection);
        List<Comment> comments = null;
        Image image = null;
        String idImageParam = request.getParameter("idImage");

        try {
            int idImage = Integer.parseInt(idImageParam);
            image = imageDAO.getImage(idImage);
            comments = commentDAO.getCommentsByImage(idImage);
        } catch (NumberFormatException e1){
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("Wrong idImage parameter!");
            return;
        } catch (SQLException e2) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("Unable to get image's information, please try later");
            return;
        }

        Gson gson = new GsonBuilder().create();
        String json = gson.toJson(new ImageDetails(image, comments));
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(json);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doGet(request, response);
    }

}
