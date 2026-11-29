package ca.qc.bdeb.sim.tp2walasheima;

import javafx.geometry.*;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.*;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.*;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

import java.util.*;

public class Partie {
    private PoissonGentil gontrand;
    ArrayList<Antagonistes> poissonsAntagonistes = new ArrayList<>();
    ArrayList<Projectiles> projectiles = new ArrayList<>();

    int numeroNiveau = 1;
    double nSeconde;
    double temps=0; //temps qui va s'écouler

    private Camera camera =  new Camera();

    private ArrayList<Decor> decors = new ArrayList<>();
    private Color fondCouleur;

    private static final double largeurNiveau = JeuPoisson.WIDTH * 8;
    private double tempsNiveau =0;
    private boolean niveau = true;

    //pour 1 a 5 poisson appararait au hasard
    Random r = new Random();
    private boolean niveauTermine(){//si le coté droit de gontrand atteint la fin du niveau
        return gontrand.getDroite() >= largeurNiveau;
    }

    private void prochainNiveau(){//réinitatialise pratiquement tous
        numeroNiveau++;

        gontrand.reinitialiserGontrand();
        camera.reinitialiserCam();

        poissonsAntagonistes.clear();
        nSeconde = 0.75 + (1 / Math.sqrt(numeroNiveau));

        temps=0;
        FondDecor();
        tempsNiveau = 0;
        niveau =  true;
    }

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
        // ca va aller jusqu'a 4, sinon 5 peuvent s'alligner et faire comme un mur
        int nombreAntagonistes = r.nextInt(1,5);

        for(int i = 0; i < nombreAntagonistes; i++){
            //pour que les antagonistes sortent constamment de la droite quand la caméra bouge
            double apparitionX = camera.getPositionCamera().getX() + JeuPoisson.WIDTH;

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
        if (niveauTermine()) {
            prochainNiveau();
        } else {
            if(temps >= nSeconde) {
                AntagonistesHasard();
                temps = 0;
            }

            if (niveau) {
                tempsNiveau += deltaTemps;

                if(tempsNiveau>=4){
                    niveau = false;
                }
            }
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
            gontrand.testCollision(anta);
        }

        /*
        if (Input.isKeyPressed(KeyCode.SPACE) == true) {
            projectiles.lancerProjectiles(gontrand, deltaTemps);
        }
         */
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

        for (int i = 0; i < projectiles.size(); i++){
            projectiles.get(i).draw(context, camera);
        }

        if(niveau){
            context.setFill(Color.WHITE);
            context.setFont(new Font("Arial", 35));

            Text niveauText = new Text("NIVEAU " + numeroNiveau);
            context.setTextAlign(TextAlignment.CENTER);

            context.fillText(niveauText.getText(),JeuPoisson.WIDTH/2.0,JeuPoisson.HEIGHT/2.0);
        }
    }
}
