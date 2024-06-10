package it.polimi.tiw.controllers;

import it.polimi.tiw.dao.CellDAO;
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

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        ImageDAO imageDAO = new ImageDAO(connection);
        CellDAO cellDAO = new CellDAO(connection);

        String imageId = null;
        //String albumId = null;


        imageId = request.getParameter("idImage");
        //albumId = request.getParameter("idAlbum");

        try {

            List<Integer> albums = cellDAO.getIdAlbumsByImage(Integer.parseInt(imageId));//???? una lista? ah devo eliminare quella immagine da tutte le liste degli album in cui c'è

            for(int album : albums) {
                int imgPos = cellDAO.getPosition(Integer.parseInt(imageId), album);
                cellDAO.alignPositions(imgPos, album);
            }

            //devo ritornare all'album, per farlo mi serve l'id dell'album a cui apparteneva prima l'immagine
            imageDAO.deleteImage(Integer.parseInt(imageId));

        } catch (NumberFormatException | SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        response.setStatus(HttpServletResponse.SC_OK);
    }
}
