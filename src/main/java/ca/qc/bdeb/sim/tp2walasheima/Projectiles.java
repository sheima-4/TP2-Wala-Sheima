package ca.qc.bdeb.sim.tp2walasheima;

import javafx.geometry.*;
import javafx.scene.canvas.GraphicsContext;

//étoiles de mer, boite de sardine, trio hippocampes
public abstract class Projectiles extends ElementsJeu{
    protected static double HEIGHT;
    protected static double WIDTH;
    protected Point2D velocite;

    public Projectiles(Point2D position){
        super(position);
    }

    @Override
    public abstract void draw(GraphicsContext context, Camera camera);

    public void lancerProjectiles(ElementsJeu eJ, double deltaTemps){
        etoileDeMer(eJ, deltaTemps);
    }

    //création d'un objet EtoilesDeMer au centre d'un élément du jeu quelconque. Dans ce cas ce serait Gontrand
    public void etoileDeMer(ElementsJeu eJ, double deltaTemps){
        var eDm = new EtoilesDeMer(eJ.getCentre()); //enft le centre de eDm doit être le même que le centre de Gontrand
        eDm.mouvement(deltaTemps);
    }
}
