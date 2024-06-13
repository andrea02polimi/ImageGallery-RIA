package it.polimi.tiw.utils;

import it.polimi.tiw.beans.Album;
import it.polimi.tiw.beans.Comment;
import it.polimi.tiw.beans.Image;

import java.util.List;

public class AlbumDetails {
    private final Album album;
    private final List<Image> albumImages; //immagini caricati
    private final List<Image> images; //immagini che possono essere caricati
    private final List<List<Comment>> comments; // lista dei commenti delle immagini in album


    public AlbumDetails(Album album, List<Image> albumImages, List<Image> images, List<List<Comment>> comments) {
        this.album = album;
        this.albumImages = albumImages;
        this.images = images;
        this.comments = comments;
    }

    public Album getAlbum() {
        return album;
    }

    public List<Image> getAlbumImages() {
        return albumImages;
    }

    public List<Image> getImages() {
        return images;
    }

    public List<List<Comment>> getComments() {return comments;}
}
