package it.polimi.tiw.controllers;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import it.polimi.tiw.beans.Album;
import it.polimi.tiw.beans.Image;
import it.polimi.tiw.beans.User;
import it.polimi.tiw.dao.AlbumDAO;
import it.polimi.tiw.dao.CellDAO;
import it.polimi.tiw.dao.ImageDAO;
import it.polimi.tiw.utils.AlbumDetails;
import it.polimi.tiw.utils.ConnectionHandler;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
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
        User user = (User) request.getSession().getAttribute("user");
        AlbumDAO albumDAO = new AlbumDAO(connection);
        ImageDAO imageDAO = new ImageDAO(connection);
        CellDAO cellDAO = new CellDAO(connection);

        List<Image> albumImages = new ArrayList<>();
        List<Image> images = new ArrayList<>();





        Boolean defaultOrder = true;
        int id = Integer.parseInt(request.getParameter("idAlbum"));
        try {
            defaultOrder = albumDAO.isDefaultOrder(id);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }





        try {
            images = imageDAO.getImagesByUsername(user.getUsername());
        } catch (SQLException e) {
            System.out.println(e);
        }
        List<Integer> imagesId;
        Album album = null;
        String idAlbumParameter = request.getParameter("idAlbum");
        int idAlbum;
        try {
            idAlbum = Integer.parseInt(idAlbumParameter);
            album = albumDAO.getAlbumByID(idAlbum);



            if(defaultOrder){
                albumImages = imageDAO.getSortedImagesList(idAlbum);
            }else{
                albumImages = imageDAO.getPersonalizedImagesList(idAlbum);
            }



            //se è il mio album ci posso caricare le mie immagini
            if(albumDAO.getUserOfAlbum(idAlbum).equals(user.getUsername())) {
                try {
                    imagesId = cellDAO.getIdImagesByAlbum(idAlbum);
                    for(int i=0; i<imagesId.size(); i++) {
                        for(int j=0; j<images.size(); j++) {
                            if(imagesId.get(i)==images.get(j).getIdImage()) {
                                images.remove(j);
                            }
                        }
                    }

                } catch (NumberFormatException | SQLException e1) {
                    // TODO Auto-generated catch block
                    e1.printStackTrace();
                }
            } else {
                images = new ArrayList<>();
            }
        } catch (SQLException | NumberFormatException | NullPointerException ex){
            ex.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("Error");
        }
        Gson gson = new GsonBuilder().setDateFormat("yyyy MMM dd").create();
        String json = gson.toJson(new AlbumDetails(album, albumImages, images));
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(json);
        System.out.println("json ALBUM DETAILS: "+json);
    }
}
