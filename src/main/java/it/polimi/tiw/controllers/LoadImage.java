package it.polimi.tiw.controllers;

import it.polimi.tiw.beans.User;
import it.polimi.tiw.dao.ImageDAO;
import it.polimi.tiw.utils.ConnectionHandler;

import org.apache.commons.io.FilenameUtils;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;

@WebServlet("/LoadImage")
@MultipartConfig()
public class LoadImage extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private Connection connection;
    private String folderPath = "";

    public LoadImage() {
        super();
    }

    @Override
    public void init() throws ServletException {
        folderPath = getServletContext().getInitParameter("uploadPath");
        connection = ConnectionHandler.getConnection(getServletContext());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String username = null;
        String title = null;
        String description = null;
        String imagePath = null;

        ImageDAO imageDAO = new ImageDAO(connection);

        User user = (User) request.getSession().getAttribute("user");
        username = user.getUsername();
        title = request.getParameter("imageTitle");
        description = request.getParameter("imageDescription");

        if(title != null) {
            title = title.trim();
        }

        if(description != null) {
            description = description.trim();
        }

        Part filePart = request.getPart("imageFile");

        // We first check the parameter needed is present
        if(title == null || title.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Title cannot be empty");
            return;
        }
        else if(title.contains(" ") || title.contains("+") || title.contains("%") || title.contains("/") || 
	        		title.contains("\\") || title.contains(",") || title.contains(".") || title.contains("<")
	        		|| title.contains(">") || title.contains(":") || title.contains("\"") || title.contains("|") || 
	        		title.contains("?") || title.contains("*") || title.contains("=")) {
        	response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Image Title not valid");
            return;
				}
        try {
            if(imageDAO.titleUsed(username,title)){
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().println("Title already used, please choose another one!");
                return;
            }
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("Error in Image (DAO), please try later");
            return;
        }

        if(description == null || description.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Description cannot be empty");
            return;
        }
        if (filePart == null || filePart.getSize() <= 0) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Missing Image File.");
            return;
        } else{
            String contentType = filePart.getContentType();
            if (!contentType.startsWith("image")) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().println("File format not permitted.");
                return;
            } else {
                String fileName = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();

                imagePath = folderPath + fileName;

                File file = new File(imagePath);

                String newPath = null;

                InputStream fileContent = filePart.getInputStream();

                try {
                    Files.copy(fileContent, file.toPath());
                    String newname = title + "_" + username;
                    newPath = folderPath + newname + "." + FilenameUtils.getExtension(fileName);
                    File destination = new File(newPath);
                    file.renameTo(destination);

                    imageDAO.uploadImage(username, title, description, newPath);
                    response.setStatus(HttpServletResponse.SC_OK);
                }
                catch (java.nio.file.FileAlreadyExistsException e) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    response.getWriter().println("File name not permitted.");
                    return;
                }
                catch (SQLException e) {
                    response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    response.getWriter().println("Error in upload Image (DAO)");
                    return;
                }
            }
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doPost(request, response);
    }

}
