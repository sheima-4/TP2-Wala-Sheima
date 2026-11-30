package ca.qc.bdeb.sim.tp2walasheima;

import javafx.geometry.*;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;

public class EtoilesDeMer extends Projectiles{
     private final ImageView etoileDeMerI = new ImageView("etoile.png");
     public static final double WIDTH = 30;
     public static final double HEIGHT = 35;


     public EtoilesDeMer(Point2D position){
         super(position);
         velocite = new Point2D(800, 0);
         acceleration = new Point2D(0, 0);
         taille = new Point2D(WIDTH, HEIGHT);
     }

     public Point2D getPosition(){
         return position;
     }

     public void draw(GraphicsContext context, Camera camera){
        Point2D positionEcran = camera.coordoEcran(position);

        context.drawImage(etoileDeMerI.getImage(), positionEcran.getX(), positionEcran.getY(), WIDTH, HEIGHT);
     }

     public void update(double deltaTemps){
         updatePhysique(deltaTemps);
     }

    public boolean enCollisionAvec(Antagonistes anta){
        return getDroite() > anta.getGauche() &&
                getGauche() < anta.getDroite()
                && getHaut() < anta.getBas()
                && getBas() > anta.getHaut();
    }


}
