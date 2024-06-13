package it.polimi.tiw.controllers;

import com.google.gson.Gson;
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

@WebServlet("/UpdateImagesOrder")
@MultipartConfig
public class UpdateImagesOrder extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private Connection connection;

    public UpdateImagesOrder() {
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
        String username = ((User)request.getSession().getAttribute("user")).getUsername();
        CellDAO cellDAO = new CellDAO(connection);
        AlbumDAO albumDAO = new AlbumDAO(connection);

        int[] imagesId;
        int idAlbum = -1;

        String imagesOrderParam = request.getParameter("imageOrder");
        String idAlbumParam = request.getParameter("idAlbum");

        try{
            idAlbum = Integer.parseInt(idAlbumParam);
        } catch (NumberFormatException e){
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Wrong parameters");
            return;
        }

        try {
            if(!albumDAO.getUserOfAlbum(idAlbum).equals(username)){
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().println("It's not your album, you can't order it!");
                return;
            }
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("Cannot update order, please try later");
            return;
        }

        System.out.println(imagesOrderParam);
        if(imagesOrderParam.equals("returnDefault")){
            try {
                if(albumDAO.isDefaultOrder(idAlbum)){
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    response.getWriter().println("Already default order");
                    return;
                }
            } catch (SQLException e) {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().println("Cannot update order, please try later");
                return;
            }
            try {
                albumDAO.updateOrder(idAlbum, true);
                return;
            } catch (SQLException e) {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().println("Cannot update order, please try later");
                return;
            }
        }

        Gson gson = new Gson();
        String[] imagesOrder = gson.fromJson(imagesOrderParam, String[].class);
        if(imagesOrder.length==0){
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("The order list cannot be empty");
            return;
        }

        if(isNullOrEmpty(imagesOrderParam)){
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("The order list cannot be empty");
            return;
        }


        try{
            imagesId = parse(imagesOrderParam);
            idAlbum = Integer.parseInt(idAlbumParam);
        } catch (NumberFormatException e){
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Wrong parameters");
            return;
        }

        try {
            albumDAO.updateOrder(idAlbum,false);
            cellDAO.updateImagesOrder(imagesId,idAlbum);
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("Cannot update order, please try later");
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

    private int[] parse(String json) throws NumberFormatException {
        Gson gson = new Gson();
        String[] imagesOrder = gson.fromJson(json, String[].class);
        int[] imagesIdOrder = new int[imagesOrder.length];
        for(int i = 0; i < imagesIdOrder.length; i++){
            imagesIdOrder[i] = Integer.parseInt(imagesOrder[i]);
        }
        return imagesIdOrder;
    }
}
