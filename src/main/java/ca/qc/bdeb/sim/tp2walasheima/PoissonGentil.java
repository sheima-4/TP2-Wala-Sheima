package ca.qc.bdeb.sim.tp2walasheima;

import javafx.animation.AnimationTimer;
import javafx.geometry.Point2D;
import javafx.scene.Scene;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;

import java.security.Key;

public class PoissonGentil extends ElementsJeu {
    private ImageView gontrandI;
    private double clignoteSeconde;
    private boolean clignote = false;
    private boolean transparentToucher = false;
    private double tempsImpact;
    private final int vieGontrand = 4;
    private int vieGRestant = vieGontrand;

    public PoissonGentil(Point2D position) {
        super(position);
        gontrandI = new ImageView("gontrand.png");
        gontrandI.isPreserveRatio();
        WIDTH = 102;
        HEIGHT = 90;
        taille = new Point2D(WIDTH, HEIGHT);
        velocite = VELOCITE_INITIALE;
        acceleration = ACCELERATION_INITIALE;
    }

    public Point2D getPosition() {
        return position;
    }

    public Point2D getTaille() {
        return taille;
    }

    public int getVieGRestant() {
        return vieGRestant;
    }

    public void viePerdue(){
        if(vieGRestant >0){
            vieGRestant--;
        }
    }

    public void reinitialiserVie(){
        vieGRestant = vieGontrand;
    }

    public void dessinBarrevie(GraphicsContext context) {
        double largeur = 150;
        double hauteur = 30;

        double largeurVie = (largeur * vieGRestant) / vieGontrand;

        double positionBarreX = 20;
        double positionBarreY = 10;

        context.setFill(Color.WHITE);
        context.fillRect(positionBarreX,positionBarreY,largeurVie,hauteur);

        //Coté du rectangle
        context.setStroke(Color.WHITE);
        context.strokeRect(positionBarreX,positionBarreY,largeur,hauteur);
    }

    public void draw(GraphicsContext context, Camera camera) {
        Point2D positionEcran = camera.coordoEcran(position);

        context.setGlobalAlpha(gontrandI.getOpacity());// Pour la transparence, vu dans le site suivant: https://zetcode.com/gui/javafx/canvas/
        context.drawImage(gontrandI.getImage(), positionEcran.getX(), positionEcran.getY(), WIDTH, HEIGHT);

        context.setGlobalAlpha(1);
    }

    public void update(double deltaTemps, Camera camera) {
        boolean haut = Input.isKeyPressed(KeyCode.UP);
        boolean bas = Input.isKeyPressed(KeyCode.DOWN);
        boolean droite = Input.isKeyPressed(KeyCode.RIGHT);
        boolean gauche = Input.isKeyPressed(KeyCode.LEFT);

        //peux pas aller plus vite de +-300 m/s
        velocite = new Point2D(Math.clamp(velocite.getX(), -300, 300),
                Math.clamp(velocite.getY(), -300, 300));

        if (haut)
            acceleration = new Point2D(acceleration.getX(), -1000);
        else if (bas)
            acceleration = new Point2D(acceleration.getX(), 1000);
        else if (droite)
            acceleration = new Point2D(1000, acceleration.getY());
        else if (gauche)
            acceleration = new Point2D(-1000, acceleration.getY());
        else if (Math.abs(velocite.getX()) > 0 || Math.abs(velocite.getY()) > 0) {
            // ralentir si la vitesse est un minimum élevée
            int signeX = velocite.getX() > 0 ? -1 : +1;
            int signeY = velocite.getY() > 0 ? -1 : +1;
            acceleration = new Point2D(signeX * 500, signeY * 500);
        } else {
            velocite = new Point2D(0, 0);
            acceleration = new Point2D(0, 0);
        }

        updatePhysique(deltaTemps);

        //Permet a Gontrand de reculer mais pas la caméra
        if (getGauche() < camera.getPositionCamera().getX()) {
            //Gontrand atteint la limite de gauche, il a la meme position en X que la caméra
            position = new Point2D(camera.getPositionCamera().getX(), position.getY());

            //0 permet d'empecher gontrand de sortir de la partie visisble avec la caméra
            velocite = new Point2D(Math.max(0, velocite.getX()), velocite.getY());
        }

        gontrandSort();

        if (!clignote) {
            if (Math.abs(velocite.magnitude()) != 0) {
                gontrandI = new ImageView("gontrand-avant.png");
            } else {
                gontrandI = new ImageView("gontrand.png");
            }
        }
        if (clignote){
            clignote(deltaTemps);
        }
    }

    //pour éviter que Gontrand sort de l'écran
    public boolean gontrandSort() {
        boolean sort = false;
        if (getBas() >= JeuPoisson.HEIGHT) {
            sort = true;
            velocite = new Point2D(30, -30);
        } else if (getHaut() <= 0) {
            sort = true;
            velocite = new Point2D(30, +30);
        } else if (getDroite() >= JeuPoisson.WIDTH * 8) {// multiplié par huit, car c'est la largeur totale du niveau cela permet à Gontran d'accéder au prochain niveau
            sort = true;
            velocite = new Point2D(-30, 30);
        } else if (getGauche() <= 0) {
            sort = true;
            velocite = new Point2D(+30, 30);
        }

        return sort;
    }

    public boolean enCollisionAvec(Antagonistes anta) {
        return getDroite() > anta.getGauche()
                && getGauche() < anta.getDroite()
                && getHaut() < anta.getBas()
                && getBas() > anta.getHaut();
    }

    public void reinitialiserGontrand() {
        position = new Point2D(0, (JeuPoisson.HEIGHT - HEIGHT) / 2);
        velocite = VELOCITE_INITIALE;
        acceleration = ACCELERATION_INITIALE;

        gontrandI = new ImageView("gontrand.png");
    }

    public boolean enClignote() {
        return clignote;
    }

    public void clignotage() {//Gontrand commence a clignoter quand toucher
        clignote = true;
        clignoteSeconde = 0;
        tempsImpact = 0;
        transparentToucher = false;
        gontrandI = new ImageView("gontrand-outch.png");
    }

    public void clignote(double deltaTemps) {
        clignoteSeconde += deltaTemps;
        tempsImpact += deltaTemps;

        if (clignoteSeconde >= 2) {
            clignote = false;
            clignoteSeconde = 0;
            tempsImpact = 0;
            gontrandI = new ImageView("gontrand.png");
            gontrandI.setOpacity(1);

        } else if (tempsImpact >= 0.2) {//apres chauqe 0.2 gontrand devient transparent, apres chaque 0.2 il redient opaque (2/10)
            transparentToucher = !transparentToucher;
            tempsImpact = 0;

            if (transparentToucher) {
                gontrandI.setOpacity(0.25);
            } else {
                gontrandI.setOpacity(1);
            }
        }

    }
    public void debogageGontrand (GraphicsContext context, Camera camera){
        Point2D positionEcran = camera.coordoEcran(position);

        context.setStroke(Color.YELLOW);
        context.strokeRect(positionEcran.getX(), positionEcran.getY(), WIDTH, HEIGHT);
    }
}
