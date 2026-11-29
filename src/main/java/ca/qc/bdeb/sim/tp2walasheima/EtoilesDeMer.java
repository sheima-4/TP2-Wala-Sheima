package ca.qc.bdeb.sim.tp2walasheima;

import javafx.geometry.*;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.ImageView;

public class EtoilesDeMer extends Projectiles{
    private ImageView etoileDeMerI;

    public EtoilesDeMer(Point2D position){
        super(position);

        etoileDeMerI = new ImageView("etoile.png");
    }
    @Override
    public void draw(GraphicsContext context, Camera camera) {
        Point2D positionEcran = camera.coordoEcran(position);

        context.drawImage(etoileDeMerI.getImage(), positionEcran.getX(), positionEcran.getY(), position.getX(), position.getY());
    }
}
