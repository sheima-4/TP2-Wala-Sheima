package ca.qc.bdeb.sim.tp2walasheima;

import javafx.geometry.*;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.*;
import javafx.scene.paint.Color;

import java.util.*;

//quand poisson tape baril il change de projectile
public class Baril extends ElementsJeu{
    private ImageView barilI = new ImageView("baril.png");
    private final double WIDTH = 70;
    private final double HEIGHT = 83;

    private Random rPositionX = new Random();

    private double positionY;
    private double positionX;
    private double temps;
    private final double periode = 3;

    private boolean barilOuvert = false;

    public boolean ouvert(){
        return barilOuvert;
    }

    public void barilO(){
        barilOuvert = true;
        barilI =  new ImageView("baril-ouvert.png");
    }

    public boolean enCollisionAvec(PoissonGentil gontrand){
        return getDroite() > gontrand.getGauche()
                && getGauche() < gontrand.getDroite()
                && getHaut() < gontrand.getBas()
                && getBas() > gontrand.getHaut();
    }

    public Baril(Point2D position){
        super(position);
        taille = new Point2D(WIDTH,HEIGHT);
        positionX = position.getX();
    }

    @Override
    public void draw(GraphicsContext context, Camera camera) {
        Point2D positionEcran = camera.coordoEcran(position);
        context.drawImage(barilI.getImage(),positionEcran.getX(), positionEcran.getY(), WIDTH, HEIGHT);
    }

    public void update(double tempsNiveau){

        positionY = ((JeuPoisson.HEIGHT - HEIGHT)/2)*Math.sin((2*Math.PI*tempsNiveau)/periode)+
                ((JeuPoisson.HEIGHT - HEIGHT)/2);

        position = new Point2D(positionX ,positionY);

    }

    public void debogageBaril(GraphicsContext context, Camera camera) {
        Point2D positionEcran = camera.coordoEcran(position);

        context.setStroke(Color.YELLOW);
        context.strokeRect(positionEcran.getX(), positionEcran.getY(), WIDTH, HEIGHT);
    }
}
