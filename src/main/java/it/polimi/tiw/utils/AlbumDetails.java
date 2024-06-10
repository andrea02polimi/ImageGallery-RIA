package it.polimi.tiw.utils;

import it.polimi.tiw.beans.Album;
import it.polimi.tiw.beans.Image;

import java.util.List;

public class AlbumDetails {
    private final Album album;
    private final List<Image> albumImages; //immagini caricati
    private final List<Image> images; //immagini che possono essere caricati


    public AlbumDetails(Album album, List<Image> albumImages, List<Image> images) {
        this.album = album;
        this.albumImages = albumImages;
        this.images = images;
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
}
