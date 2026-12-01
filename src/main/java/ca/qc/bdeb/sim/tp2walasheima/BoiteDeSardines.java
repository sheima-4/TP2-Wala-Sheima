package ca.qc.bdeb.sim.tp2walasheima;

import javafx.geometry.*;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.ImageView;

import java.awt.*;
import java.util.ArrayList;

class BoiteDeSardines extends Projectiles{
    private final ImageView boiteDeSardineI = new ImageView("sardines.png");
    public static final double WIDTH = 35;
    public static final double HEIGHT = 29;

    private double rayonX = WIDTH/2;
    private double rayonY = HEIGHT/2;

    public final static double qSardines = 900;
    public double champE;
    Point2D champ;
    public Point2D forceElectrique = new Point2D(0,0);

    public BoiteDeSardines(Point2D position){
        super(position);
        taille = new Point2D(WIDTH, HEIGHT);
        velocite = new Point2D(0 ,0 );
        acceleration = new Point2D(0, 0);
        champE = 0;
        champ = new Point2D(0, 0);
    }

    public void draw(GraphicsContext context, Camera camera){
        Point2D positionEcran = camera.coordoEcran(position);

        context.drawImage(boiteDeSardineI.getImage(), positionEcran.getX(), positionEcran.getY(), WIDTH, HEIGHT);
    }

    public void update(double deltaTemps, ArrayList<Antagonistes> antagonistes) {
        //pour que le projectile rebondi sur le haut ou le bas de l'écran
        if(position.getY() - rayonY < 0 || position.getY() + rayonY > JeuPoisson.HEIGHT){
            velocite = new Point2D(velocite.getX(), -velocite.getY());
        }

        position = new Point2D(
                position.getX(),
                Math.clamp(position.getY(), rayonY, JeuPoisson.HEIGHT - rayonY)
        );

        velocite = new Point2D(Math.clamp(velocite.getX(), -400, 400),
                Math.clamp(velocite.getY(), -400, 400));

        Point2D champ = champElectrique(antagonistes, position);

        forceElectrique = champ.multiply(qSardines);
        acceleration = new Point2D(forceElectrique.getX(), forceElectrique.getY());

        updatePhysique(deltaTemps);
    }

    //champElectrique sur sardine par un antagoniste
    public static Point2D champElectrique(ArrayList<Antagonistes> antagoniste, Point2D position){
        Point2D champTotal = Point2D.ZERO;
        for(Antagonistes anta : antagoniste) {
            //calcule champElectrique généré par un antagoniste
            double champElectrique = 0;
            double distance = position.distance(anta.position);
            if (distance == 0) {
                //SEULEMENT *9 pcq constante de coulomb en réalité est très grande (pcq les électrons sont très petits)
                // donc ça beug
                champElectrique += (anta.qAntagoniste*9)/(1);
            } else {
                champElectrique += (anta.qAntagoniste*9)/(distance*distance);
            }

            Point2D direction = position.subtract(anta.position).normalize();
            champTotal = champTotal.add(direction.multiply(champElectrique));
        }

        return champTotal;
    }

    @Override
    public boolean enCollisionAvec(Antagonistes anta) {
        return getDroite() > anta.getGauche()
                && getGauche() < anta.getDroite()
                && getHaut() < anta.getBas()
                && getBas() > anta.getHaut();
    }

    public void debogageSardineAcceleration(GraphicsContext context, Camera camera) {
        Point2D positionCentre = position.add(rayonX,rayonY);
        Point2D positionEcran = camera.coordoEcran(positionCentre);

        UtilitairesDessins.dessinerVecteurForce(positionEcran, forceElectrique, context);
    }
}
