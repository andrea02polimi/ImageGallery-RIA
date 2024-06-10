package it.polimi.tiw.utils;

import it.polimi.tiw.beans.Comment;
import it.polimi.tiw.beans.Image;

import java.util.List;

public class ImageDetails {
    private final Image image;
    private final List<Comment> comments;


    public ImageDetails(Image image, List<Comment> comments) {
        this.image = image;
        this.comments = comments;
    }

    public Image getImage() {
        return image;
    }

    public List<Comment> getComments() {
        return comments;
    }
}
