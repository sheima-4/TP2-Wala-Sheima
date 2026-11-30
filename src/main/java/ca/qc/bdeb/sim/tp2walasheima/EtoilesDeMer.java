package ca.qc.bdeb.sim.tp2walasheima;

import javafx.geometry.*;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;

public class EtoilesDeMer extends Projectiles{
     private ImageView etoileDeMerI;
     public EtoilesDeMer(Point2D position, PoissonGentil gontrand){
         super(position, gontrand);
         WIDTH = 30;
         HEIGHT = 35;
         etoileDeMerI = new ImageView("etoile.png");
     }

     public void draw(GraphicsContext context, Camera camera){
        Point2D positionEcran = camera.coordoEcran(position);

        context.drawImage(etoileDeMerI.getImage(), positionEcran.getX(), positionEcran.getY(), WIDTH, HEIGHT);
     }
}
