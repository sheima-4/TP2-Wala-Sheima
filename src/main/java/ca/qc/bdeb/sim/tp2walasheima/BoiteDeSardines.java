package ca.qc.bdeb.sim.tp2walasheima;

import javafx.geometry.*;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.ImageView;

import java.util.ArrayList;

class BoiteDeSardines extends Projectiles{
    private final ImageView boiteDeSardineI = new ImageView("sardines.png");
    public static final double WIDTH = 35;
    public static final double HEIGHT = 29;

    private double rayonX = WIDTH/2;
    private double rayonY = HEIGHT/2;

    public final static double qSardines = 900;
    public double champE = 0;
    Point2D champ = new Point2D(0, 0);

    public BoiteDeSardines(Point2D position){
        super(position);
        taille = new Point2D(WIDTH, HEIGHT);
        velocite = new Point2D(0 ,0 );
        acceleration = new Point2D(0, 0);
    }

    public void draw(GraphicsContext context, Camera camera){
        Point2D positionEcran = camera.coordoEcran(position);

        context.drawImage(boiteDeSardineI.getImage(), positionEcran.getX(), positionEcran.getY(), WIDTH, HEIGHT);
    }

    @Override
    public void update(double deltaTemps) {

        //pour que le projectile rebondi sur le haut ou le bas de l'écran
        position = position.add(velocite.multiply(deltaTemps));

        if(position.getY() - rayonY < 0 || position.getY() + rayonY > JeuPoisson.HEIGHT){
            velocite = new Point2D(velocite.getX(), -velocite.getY());
        }

        position = new Point2D(
                position.getX(),
                Math.clamp(position.getY(), rayonY, JeuPoisson.HEIGHT - rayonY)
        );

        velocite = new Point2D(Math.clamp(velocite.getX(), -400, 400),
                Math.clamp(velocite.getY(), -400, 400));


        //acceleration = ;

        updatePhysique(deltaTemps);
    }

    //champElectrique sur sardine par un antagoniste
    public Point2D champElectrique(ArrayList<Antagonistes> antagoniste, Point2D position){
        for(Antagonistes anta : antagoniste) {
            //calcule champElectrique généré par un antagoniste
            double distance = position.distance(anta.position);
            champE += (anta.qAntagoniste*(9*Math.pow(10, -9)))/distance;

            //vecteur unitaire qui donne la direction
            double module = ((this.position).subtract(anta.position)).magnitude();
            Point2D direction = ((this.position).subtract(anta.position)).multiply(Math.pow(module, -1));
            direction = direction.normalize();

            champ = champ.add(direction.multiply(champE));
        }

        return champ;
    }

    @Override
    public boolean enCollisionAvec(Antagonistes anta) {
        return getDroite() > anta.getGauche()
                && getGauche() < anta.getDroite()
                && getHaut() < anta.getBas()
                && getBas() > anta.getHaut();
    }
}
