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
import javax.servlet.http.HttpSession;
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
        HttpSession session = request.getSession();
        if (session.isNew() || session.getAttribute("user") == null || session.getAttribute("user").equals("")) {
            String loginpath = getServletContext().getContextPath() + "/index.html";
            response.sendRedirect(loginpath);
            return;
        }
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
        } catch(NumberFormatException e){
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Wrong parameters");
            return;
        }
        try {
            if(albumDAO.getUserOfAlbum(idAlbum)==null){
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().println("This idAlbum does not exist!");
                return;
            }

            if(!albumDAO.getUserOfAlbum(idAlbum).equals(username)){
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().println("It's not your album, tou can't add image to this album!");
                return;
            }

            int position = cellDAO.getLastPosition(idAlbum);
            cellDAO.addImageInAlbum(idAlbum,idImage,position+1);
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("Unable to add to album, please try later");
            return;
        }
        System.out.println("Aggiunto " + idImage + " all'album "+idAlbum+"!!!!");
        response.setStatus(HttpServletResponse.SC_OK);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doPost(request, response);
    }
}
