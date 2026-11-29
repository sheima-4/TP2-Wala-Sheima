package ca.qc.bdeb.sim.tp2walasheima;

import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.Random;
import static ca.qc.bdeb.sim.tp2walasheima.JeuPoisson.HEIGHT;
import static ca.qc.bdeb.sim.tp2walasheima.JeuPoisson.WIDTH;

public class Partie {
    private PoissonGentil gontrand;
    ArrayList<Antagonistes> poissonsAntagonistes = new ArrayList<>();

    int numeroNiveau = 1;
    double nSeconde;
    double temps=0;// temps qui va s'écouler

    private Camera camera =  new Camera();

    private ArrayList<Decor> decors = new ArrayList<>();
    private Color fondCouleur;

    Random r = new Random();//pour 1 a 5 poisson appararait au hasard

    private void FondDecor(){
        fondCouleur = Color.hsb(r.nextDouble(190,271),0.84,1.0);
        decors.clear();

        double largeurNiveau = JeuPoisson.WIDTH * 8;

        //Encre les algues
        double positionX =0;
        double positionY = JeuPoisson.HEIGHT - Decor.HEIGHT + 10;
        while (positionX < largeurNiveau) {
            decors.add(new Decor(new Point2D(positionX,positionY)));

            //Espace entre les différentes algues
            positionX += Decor.WIDTH + r.nextInt(50,101);
        }
    }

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

        FondDecor();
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
        for (int i=0;i< poissonsAntagonistes.size(); i++){
            Antagonistes anta =  poissonsAntagonistes.get(i);

            anta.update(deltaTemps);

            if(anta.antagonisteSortEcran(camera)){
                poissonsAntagonistes.remove(i);
                i--;// nouvelle élément va être vérifier
            }

        }

        for(Antagonistes anta : poissonsAntagonistes){
            testCollision(gontrand, anta);
        }
    }

    public void draw(GraphicsContext context){
        context.setFill(fondCouleur);
        context.fillRect(0,0, JeuPoisson.WIDTH, JeuPoisson.HEIGHT);

        for(int i = 0; i< decors.size(); i++){
            decors.get(i).draw(context,camera);
        }

        gontrand.draw(context, camera);

        for (int i = 0; i< poissonsAntagonistes.size(); i++){
            poissonsAntagonistes.get(i).draw(context, camera);
        }
    }

    public void testCollision(PoissonGentil pG, Antagonistes anta){
        if(enCollision(pG, anta)){
           gontrand.gontrandMal();
        }
    }

    public boolean enCollision(ElementsJeu eJ1, ElementsJeu eJ2){
        var difference = eJ1.position.subtract(eJ2.position);

        double distanceCarre = difference.dotProduct(difference);
        double sommeRayons = eJ1.rayonX + eJ2.rayonX;

        return distanceCarre < sommeRayons * sommeRayons;
    }
}
