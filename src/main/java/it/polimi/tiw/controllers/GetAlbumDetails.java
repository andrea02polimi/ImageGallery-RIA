package it.polimi.tiw.controllers;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import it.polimi.tiw.beans.Album;
import it.polimi.tiw.beans.Comment;
import it.polimi.tiw.beans.Image;
import it.polimi.tiw.beans.User;
import it.polimi.tiw.dao.AlbumDAO;
import it.polimi.tiw.dao.CellDAO;
import it.polimi.tiw.dao.CommentDAO;
import it.polimi.tiw.dao.ImageDAO;
import it.polimi.tiw.utils.AlbumDetails;
import it.polimi.tiw.utils.ConnectionHandler;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/GetAlbumDetails")
public class GetAlbumDetails extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private Connection connection;

    public GetAlbumDetails() {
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
        User user = (User) request.getSession().getAttribute("user");
        AlbumDAO albumDAO = new AlbumDAO(connection);
        ImageDAO imageDAO = new ImageDAO(connection);
        CellDAO cellDAO = new CellDAO(connection);
        CommentDAO commentDAO = new CommentDAO(connection);

        List<Image> albumImages = new ArrayList<>();
        List<Image> images = new ArrayList<>();
        List<Integer> imagesId;
        List<List<Comment>> comments = new ArrayList<>();
        Album album = null;
        String idAlbumParameter = request.getParameter("idAlbum");
        int idAlbum;

        boolean defaultOrder = true;


        try {
            idAlbum = Integer.parseInt(idAlbumParameter);
            defaultOrder = albumDAO.isDefaultOrder(idAlbum);
            images = imageDAO.getImagesByUsername(user.getUsername());
            album = albumDAO.getAlbumByID(idAlbum);
            if(defaultOrder){
                albumImages = imageDAO.getSortedImagesList(idAlbum);
            }else{
                albumImages = imageDAO.getPersonalizedImagesList(idAlbum);
            }

            for(Image i: albumImages){
                List<Comment> commentsOfOneImage = commentDAO.getCommentsByImage(i.getIdImage());
                comments.add(commentsOfOneImage);
            }

            //se è il mio album ci posso caricare le mie immagini
            if(albumDAO.getUserOfAlbum(idAlbum).equals(user.getUsername())) {
                imagesId = cellDAO.getIdImagesByAlbum(idAlbum);
                for(int i=0; i<imagesId.size(); i++) {
                    for(int j=0; j<images.size(); j++) {
                        if(imagesId.get(i)==images.get(j).getIdImage()) {
                            images.remove(j);
                        }
                    }
                }
            } else {
                images = new ArrayList<>();
                Image image = new Image();
                image.setIdImage(-1);
                images.add(image);
            }
        }catch (NumberFormatException e1){
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("Wrong idAlbum parameter!");
            return;
        }catch (SQLException e2){
        	e2.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("Error: this idAlbum does not exist!");
            return;
        }

        Gson gson = new GsonBuilder().create();
        String json = gson.toJson(new AlbumDetails(album, albumImages, images, comments));
        System.out.println(json);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(json);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doGet(request, response);
    }
}
