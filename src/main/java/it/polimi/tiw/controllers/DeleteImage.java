package it.polimi.tiw.controllers;

import it.polimi.tiw.beans.User;
import it.polimi.tiw.dao.CellDAO;
import it.polimi.tiw.dao.ImageDAO;
import it.polimi.tiw.utils.ConnectionHandler;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/DeleteImage")
@MultipartConfig
public class DeleteImage extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private Connection connection;

    public DeleteImage() {
        super();
    }

    @Override
    public void init() throws ServletException {
        connection = ConnectionHandler.getConnection(getServletContext());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        if (session.isNew() || session.getAttribute("user") == null || session.getAttribute("user").equals("")) {
            String loginpath = getServletContext().getContextPath() + "/index.html";
            response.sendRedirect(loginpath);
            return;
        }
        String username =  ((User) request.getSession().getAttribute("user")).getUsername();
        ImageDAO imageDAO = new ImageDAO(connection);
        CellDAO cellDAO = new CellDAO(connection);

        String idImageParam = null;
        //String albumId = null;


        idImageParam = request.getParameter("idImage");
        //albumId = request.getParameter("idAlbum");

        try {
            int idImage = Integer.parseInt(idImageParam);

            if(imageDAO.getUserOfImage(idImage)==null){
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().println("This idImage does not exist!");
                return;
            }

            if(!imageDAO.getUserOfImage(idImage).equals(username)){
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().println("It's not your image, you can't delete it!");
                return;
            }

            List<Integer> albums = cellDAO.getIdAlbumsByImage(idImage);//???? una lista? ah devo eliminare quella immagine da tutte le liste degli album in cui c'è

            for(int album : albums) {
                int imgPos = cellDAO.getPosition(idImage, album);
                cellDAO.alignPositions(imgPos, album);
            }

            //devo ritornare all'album, per farlo mi serve l'id dell'album a cui apparteneva prima l'immagine
            imageDAO.deleteImage(idImage);

        } catch (NumberFormatException e1) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Wrong parameter");
            return;
        } catch (SQLException e2) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("Unable to delete image, please try later");
            return;
        }

        response.setStatus(HttpServletResponse.SC_OK);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doPost(request, response);
    }
}
