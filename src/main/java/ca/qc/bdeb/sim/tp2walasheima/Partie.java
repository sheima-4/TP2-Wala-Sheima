package ca.qc.bdeb.sim.tp2walasheima;

import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.*;
import javafx.scene.paint.Color;

import java.util.*;

public class Partie {
    private PoissonGentil gontrand;
    ArrayList<Antagonistes> poissonsAntagonistes = new ArrayList<>();

    int numeroNiveau = 1;
    double nSeconde;
    double temps=0;// temps qui va s'écouler

    private Camera camera =  new Camera();

    Random r = new Random();//pour 1 a 5 poisson appararait au hasard

    private void AntagonistesHasard(){
        int nombreAntagonistes = r.nextInt(1,5);// ca va aller jusqu'a 4, sinon 5 peuvent s'alligner et faire comme un mur

        for(int i = 0; i < nombreAntagonistes; i++){
            double apparitionX = camera.getPositionCamera().getX() + JeuPoisson.WIDTH;//pour que les antagonistes sortent consatamment de la droite quand la caméra bouge

            poissonsAntagonistes.add(new Antagonistes(new Point2D(apparitionX,0),numeroNiveau));
        }
    }

    Partie(){
        gontrand = new PoissonGentil(new Point2D(100, 45));

        nSeconde = 0.75 + (1 / Math.sqrt(numeroNiveau));
    }

    public void update(double deltaTemps){
        gontrand.update(deltaTemps, camera);
        camera.update(gontrand);

        temps += deltaTemps;

        if(temps >= nSeconde){
            AntagonistesHasard();
            temps = 0;
        }

        //Supprime les antagonistes quand ils ne sont plus sur l'écran
        for (int i=0; i< poissonsAntagonistes.size(); i++){
            Antagonistes anta =  poissonsAntagonistes.get(i);

            anta.update(deltaTemps);

            if(anta.antagonisteSortEcran(camera)){
                poissonsAntagonistes.remove(i);
                i--; // nouvelle élément va être vérifier
            }

        }

        for(Antagonistes anta : poissonsAntagonistes){
            gontrand.testCollision(anta);
        }
    }

    public void draw(GraphicsContext context){
        context.clearRect(0,0, JeuPoisson.WIDTH, JeuPoisson.HEIGHT);
        gontrand.draw(context, camera);

        for (int i = 0; i< poissonsAntagonistes.size(); i++){
            poissonsAntagonistes.get(i).draw(context, camera);
        }

       // drawVies(context, camera);
    }

     /*
    public void drawVies(GraphicsContext context, Camera camera){
        Point2D positionEcran = camera.coordoEcran(new Point2D(15, 20));

        context.setFill(Color.WHITE);
        context.fillRect(positionEcran.getX(), positionEcran.getY(), 150, 15);
     }
      */

}
