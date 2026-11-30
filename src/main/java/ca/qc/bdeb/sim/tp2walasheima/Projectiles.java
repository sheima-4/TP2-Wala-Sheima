package ca.qc.bdeb.sim.tp2walasheima;

import javafx.geometry.*;
import javafx.scene.canvas.GraphicsContext;

//étoiles de mer, boite de sardine, trio hippocampes
public abstract class Projectiles extends ElementsJeu{
    protected static double WIDTH;
    protected static double HEIGHT;

    protected Point2D taille = new Point2D(WIDTH, HEIGHT);
    protected Point2D position;

    public Projectiles(Point2D position, PoissonGentil gontrand){
        super(position);
        this.position = setPosition(gontrand);
    }

    public Point2D setPosition(PoissonGentil gontrand){
        Point2D positionCentre = new Point2D(gontrand.getCentre().getX(), gontrand.getCentre().getY());
        position  = positionCentre.subtract(taille.multiply(1/2.0));
        return position;
    }

    public abstract void draw(GraphicsContext context, Camera camera);

}
