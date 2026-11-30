package ca.qc.bdeb.sim.tp2walasheima;

import javafx.geometry.*;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.ImageView;

import javax.swing.*;
import java.util.Random;

public class Hippocampes extends Projectiles{
    private final ImageView hippocampeI = new ImageView("hippocampe.png");
    public static final double WIDTH = 20;
    public static final double HEIGHT = 36;

    //mouvement verticale
    public double oscillationVerticale;

    //amplitude
    public double amplitude;
    public Random rAmpli;
    public Random rSigne;

    //temps
    public double temps;

    //periode
    public double periode;
    public Random rPeriode;

    public double yInitiale;

    public Hippocampes(Point2D position){
        super(position);
        velocite = new Point2D(500,0);
        acceleration = new Point2D(0,0);
        taille = new Point2D(WIDTH, HEIGHT);
    }

    public Point2D getPosition(){
        return position;
    }

    public void draw(GraphicsContext context, Camera camera){
        Point2D positionEcran = camera.coordoEcran(position);

        context.drawImage(hippocampeI.getImage(), positionEcran.getX(), positionEcran.getY(), WIDTH, HEIGHT);
    }

    @Override
    public void update(double deltaTemps) {
        velocite = new Point2D(500, setOscillationVerticale(deltaTemps));

        updatePhysique(deltaTemps);
    }

    public double setOscillationVerticale(double deltaTemps){
        rAmpli = new Random();
        amplitude = signe()*rAmpli.nextDouble(30, 60);

        temps += deltaTemps;

        rPeriode = new Random();
        periode = rPeriode.nextDouble(1.0, 3.0);

        yInitiale = position.getY();

        oscillationVerticale = (amplitude*Math.sin((2*Math.PI* temps)/periode)) + yInitiale;

        return oscillationVerticale;
    }

    @Override
    public boolean enCollisionAvec(Antagonistes anta) {
        return getDroite() > anta.getGauche()
                && getGauche() < anta.getDroite()
                && getHaut() < anta.getBas()
                && getBas() > anta.getHaut();
    }

    //pour choisir si hippocampe monte ou descend au hasard
    public int signe(){
        int signe;
        rSigne = new Random();
        int signeR = rSigne.nextInt(-1, 1);

        if (signeR != 0)
            signe = signeR;
        else
            signe = 1;

        return signe;
    }
}

