package ca.qc.bdeb.sim.tp2walasheima;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import java.util.Random;

public class Decor {
    private Image image;
    private Point2D position;
    Random r = new Random();

    //Taille algues
    static final double WIDTH = 80;
    static final double HEIGHT = 119;

    public Decor(Point2D position){
        this.position = position;

        int numeroImage = r.nextInt(1,7);
        image = new Image("decor" + numeroImage + ".png");
    }

    public void draw(GraphicsContext context, Camera camera){
        Point2D positionEcran = camera.coordoEcran(position);

        context.drawImage(image, positionEcran.getX(), positionEcran.getY(), WIDTH, HEIGHT);
    }
}
