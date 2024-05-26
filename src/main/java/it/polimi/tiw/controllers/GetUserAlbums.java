package it.polimi.tiw.controllers;

import java.io.IOException;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import it.polimi.tiw.beans.Album;
import it.polimi.tiw.beans.User;
import it.polimi.tiw.dao.AlbumDAO;
import it.polimi.tiw.utils.ConnectionHandler;

@WebServlet("/HomeRedirect")
@MultipartConfig
public class GetUserAlbums extends HttpServlet{
	
	private static final long serialVersionUID = 1L;
	
	private Connection connection = null;

	public GetUserAlbums() {
		super();
	}

	public void init() throws ServletException {
		ServletContext servletContext = getServletContext();
	}

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		/*
		HttpSession session = request.getSession();
		User user = (User) session.getAttribute("user");
		MissionsDAO missionsDAO = new MissionsDAO(connection);
		List<Mission> missions = new ArrayList<Mission>();

		try {
			missions = missionsDAO.findMissionsByUser(user.getId());
		} catch (SQLException e) {
			e.printStackTrace();
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			response.getWriter().println("Not possible to recover missions");
			return;
		}

		// Redirect to the Home page and add missions to the parameters
		
		Gson gson = new GsonBuilder()
				   .setDateFormat("yyyy MMM dd").create();
		String json = gson.toJson(missions);
		
		
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");
		response.getWriter().write(json);
		*/
		
		HttpSession session = request.getSession();
		User user = (User) session.getAttribute("user");
		
		// If the user is not logged in (not present in session) redirect to the login
		
		//String errorMsg = (String) s.getAttribute("errorMsg");
		//String errorMsgImg = (String) s.getAttribute("errorMsgImg");
		//String successMsgImg = (String) s.getAttribute("successMsgImg");
		
		AlbumDAO albumDAO = new AlbumDAO(connection);
		List<Album> my_albums = null;
		//List<Album> other_albums = null;
		
		try {
			my_albums = albumDAO.getAlbumsByUser(user.getUsername(), false);
			//other_albums = albumDAO.getAlbumsByUser(user.getUsername(), true);
		}catch(SQLException e) {
			System.out.println(e);
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			response.getWriter().println("Not possible to recover missions");
			return;
		}
		Gson gson = new GsonBuilder().create();
		String my_albums_json = gson.toJson(my_albums);
		//String other_albums_json = gson.toJson(other_albums);
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");
		response.getWriter().write(my_albums_json);
		//response.getWriter().write(other_albums_json);
		
		//UserDAO uDao = new UserDAO(connection);
		//List<ProjectStats> projects = null;
		//try {
			//projects = wDao.findProjects();
		//} catch (SQLException e) {
			// throw new ServletException(e);
			//response.sendError(HttpServletResponse.SC_BAD_GATEWAY, "Failure in worker's project database extraction");
		//}
		//String path = "/WEB-INF/home.html";
		//ServletContext servletContext = getServletContext();
		/*final WebContext ctx = new WebContext(request, response, servletContext, request.getLocale());
		ctx.setVariable("my_albums", my_albums);
		ctx.setVariable("other_albums", other_albums);
		ctx.setVariable("boss", u.getUsername());
		if (!(errorMsg == null || errorMsg.isEmpty())) {
			ctx.setVariable("errorMsg", errorMsg);
			s.removeAttribute("errorMsg");
		}
		System.out.println(errorMsgImg);
		if (!(errorMsgImg == null || errorMsgImg.isEmpty())) {
			ctx.setVariable("errorMsgImg", errorMsgImg);
			s.removeAttribute("errorMsgImg");
		}
		if (!(successMsgImg == null || successMsgImg.isEmpty())) {
			ctx.setVariable("successMsgImg", successMsgImg);
			s.removeAttribute("successMsgImg");
		}
		templateEngine.process(path, ctx, response.getWriter());*/
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		doGet(request, response);
	}

	public void destroy() {
		try {
			ConnectionHandler.closeConnection(connection);
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
}
