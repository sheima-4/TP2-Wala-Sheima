package ca.qc.bdeb.sim.tp2walasheima;

import javafx.geometry.*;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;

public class EtoilesDeMer extends Projectiles{
    private ImageView etoileDeMerI;

    public EtoilesDeMer(Point2D position){
        super(position);
        etoileDeMerI = new ImageView("etoile.png");
        HEIGHT = 35;
        WIDTH = 36;
        velocite = new Point2D(800, 0);
    }

    @Override
    public void draw(GraphicsContext context, Camera camera) {
        Point2D positionEcran = camera.coordoEcran(position);

        context.drawImage(etoileDeMerI.getImage(), positionEcran.getX(), positionEcran.getY(), WIDTH, HEIGHT);
    }

    public void mouvement(double deltaTemps){
        position = position.add(velocite.multiply(deltaTemps));
    }
}
