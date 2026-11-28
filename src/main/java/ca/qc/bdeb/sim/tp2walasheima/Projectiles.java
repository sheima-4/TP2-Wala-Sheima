package ca.qc.bdeb.sim.tp2walasheima;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;

//étoiles de mer, boite de sardine, trio hippocampes
public class Projectiles extends ElementsJeu{

    public Projectiles(Point2D position){
        super(position);
    }

    @Override
    public void draw(GraphicsContext context, Camera camera) {
    }
}
