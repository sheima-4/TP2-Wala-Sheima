package ca.qc.bdeb.sim.tp2walasheima;

import javafx.geometry.*;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

//étoiles de mer, boite de sardine, trio hippocampes
public abstract class Projectiles extends ElementsJeu{
    public Projectiles(Point2D position){
        super(position);
    }

    public abstract void draw(GraphicsContext context, Camera camera);

    public void update(double deltaTemps){
        super.updatePhysique(deltaTemps);
    }

    public abstract boolean enCollisionAvec(Antagonistes anta);

    public void debogageProjectiles(GraphicsContext context, Camera camera){
        Point2D positionEcran = camera.coordoEcran(position);

        context.setStroke(Color.YELLOW);
        context.strokeRect(positionEcran.getX(), positionEcran.getY(), taille.getX(), taille.getY());
    }

    public boolean projectileSortEcran(Camera camera){
        return getDroite() < camera.getPositionCamera().getX()
                || getGauche() > camera.getPositionCamera().getX() + JeuPoisson.WIDTH;
    }
}
