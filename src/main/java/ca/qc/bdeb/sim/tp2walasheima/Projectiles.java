package ca.qc.bdeb.sim.tp2walasheima;

import javafx.geometry.*;
import javafx.scene.canvas.GraphicsContext;

//étoiles de mer, boite de sardine, trio hippocampes
public abstract class Projectiles extends ElementsJeu{

    public Projectiles(Point2D position){
        super(position);
        //lors de la création d'un objet de la classe, mettre position comme étant gontrand.getCentre();
    }

    @Override
    public abstract void draw(GraphicsContext context, Camera camera);
}
