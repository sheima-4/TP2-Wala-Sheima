package ca.qc.bdeb.sim.tp2walasheima;

import javafx.geometry.*;
import javafx.scene.canvas.GraphicsContext;

//étoiles de mer, boite de sardine, trio hippocampes
public abstract class Projectiles extends ElementsJeu{
    public Projectiles(Point2D position){
        super(position);
    }

    public abstract void draw(GraphicsContext context, Camera camera);
    public abstract void update(double deltaTemps);
    public abstract boolean enCollisionAvec(Antagonistes anta);

}
