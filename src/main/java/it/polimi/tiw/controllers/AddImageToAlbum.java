package it.polimi.tiw.controllers;

import it.polimi.tiw.beans.User;
import it.polimi.tiw.dao.AlbumDAO;
import it.polimi.tiw.dao.CellDAO;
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

@WebServlet("/AddImageToAlbum")
@MultipartConfig
public class AddImageToAlbum extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private Connection connection;

    public AddImageToAlbum() {
        super();
    }

    @Override
    public void init() throws ServletException {
        connection = ConnectionHandler.getConnection(getServletContext());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        System.out.println("SONO IN ADDIMAGE");
        String idImageParam;
        String idAlbumParam;
        String username =  ((User) request.getSession().getAttribute("user")).getUsername();
        idImageParam = request.getParameter("idImage");
        idAlbumParam = request.getParameter("idAlbum");
        int idImage = 0, idAlbum = 0;
        AlbumDAO albumDAO = new AlbumDAO(connection);
        CellDAO cellDAO = new CellDAO(connection);
        try{
            idImage = Integer.parseInt(idImageParam);
            idAlbum = Integer.parseInt(idAlbumParam);
        } catch(NumberFormatException | NullPointerException e){
            e.printStackTrace();
            return;
        }
        try {
            if(!albumDAO.getUserOfAlbum(idAlbum).equals(username)){
                return;
            }
            //cellDAO.addImageIntoAlbum(idImage,idAlbum);//se ordine personalizzato aggiungere in coda, no, in ogni caso aggiungo in coda
            int position = cellDAO.getLastPosition(idAlbum);
            cellDAO.addImageInAlbum(idAlbum,idImage,position+1);
        } catch (SQLException e) {
            e.printStackTrace();
            return;
        }
        System.out.println("Aggiunto " + idImage + " all'album "+idAlbum+"!!!!");
        response.setStatus(HttpServletResponse.SC_OK);
    }
}
