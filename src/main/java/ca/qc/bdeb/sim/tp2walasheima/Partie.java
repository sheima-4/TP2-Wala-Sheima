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
    private Baril baril;
    ArrayList<Antagonistes> poissonsAntagonistes = new ArrayList<>();
    ArrayList<Projectiles> projectiles = new ArrayList<>();

    int numeroNiveau = 1;
    double nSeconde;
    double cSeconde; //temps gontrand clignote
    double temps=0; //temps qui va s'écouler pour un niveau

    private Camera camera =  new Camera();

    private ArrayList<Decor> decors = new ArrayList<>();
    private Color fondCouleur;

    public static final double largeurNiveau = JeuPoisson.WIDTH * 8;
    private double tempsNiveau =0;
    private boolean niveau = true;

    private boolean pause = false;
    private boolean lancer = false;

    private boolean partieFini = false;
    private double tempsAffichageFinpartie =0;

    private int choisiProjectile = 1;//va commencer avec étoile de mer


    private boolean debug =  false;
    private boolean debugChampElectrique =  false;

    //délai entre chaque tir
    private static final double DELAI = 0.5;
    private double tempsAuTir = 0;

    //pour 1 a 5 poisson appararait au hasard
    Random r = new Random();

    public void enPause(){
        pause = true;
    }

    public void dePause(){
        pause = false;
    }

    public boolean niveauTermine(){//si le coté droit de gontrand atteint la fin du niveau
        return gontrand.getDroite() >= largeurNiveau;
    }

    public void prochainNiveau(){//réinitatialise pratiquement tous
        numeroNiveau++;

        gontrand.reinitialiserGontrand();
        camera.reinitialiserCam();

        poissonsAntagonistes.clear();
        projectiles.clear();

        nSeconde = 0.75 + (1 / Math.sqrt(numeroNiveau));

        temps=0;
        FondDecor();
        tempsNiveau = 0;
        niveau =  true;

        creeBaril();
    }

    public void FondDecor(){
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

    public void AntagonistesHasard(){
        // ca va aller jusqu'a 4, sinon 5 peuvent s'alligner et faire comme un mur
        int nombreAntagonistes = r.nextInt(1,5);

        for(int i = 0; i < nombreAntagonistes; i++){
            //pour que les antagonistes sortent constamment de la droite quand la caméra bouge
            double apparitionX = camera.getPositionCamera().getX() + JeuPoisson.WIDTH;

            poissonsAntagonistes.add(new Antagonistes(new Point2D(apparitionX,0),numeroNiveau));
        }
    }

    public void changerProjectile(){//pour baril
        int nouveauProjectile = r.nextInt(1,4);
        while(nouveauProjectile == choisiProjectile){// Gontrand ne va pas avoir le projectile qu'il a déjà
            nouveauProjectile = r.nextInt(1,4);
        }
        choisiProjectile = nouveauProjectile;
    }

    Partie(){
        gontrand = new PoissonGentil(new Point2D(100, 45));

        nSeconde = 0.75 + (1 / Math.sqrt(numeroNiveau));
        cSeconde = 2;

        FondDecor();
        creeBaril();
    }

    public void update(double deltaTemps){
        if(partieFini){
            tempsAffichageFinpartie += deltaTemps;

        } else if (!pause) {
            gontrand.update(deltaTemps, camera);
            camera.update(gontrand);

            temps += deltaTemps;

            if (temps >= nSeconde) {
                AntagonistesHasard();
                temps = 0;
            }
            if (niveauTermine()) {
                prochainNiveau();
            } else {
                if (temps >= nSeconde) {
                    AntagonistesHasard();
                    temps = 0;
                }
                tempsNiveau += deltaTemps;
                if (niveau) {
                    if (tempsNiveau >= 4) {
                        niveau = false;
                    }
                }
                baril.update(tempsNiveau);
                if(baril.enCollisionAvec(gontrand) && !baril.ouvert()){
                    baril.barilO();
                    changerProjectile();
                }
            }

            if(lancer){
                creeProjectile(gontrand);
            }

            for (int i = 0; i < projectiles.size(); i++){
                Projectiles p = projectiles.get(i);
                if ( p instanceof BoiteDeSardines sardine){ //pour vérifier le type du Projectile. https://www.geeksforgeeks.org/java/instanceof-keyword-in-java/
                    sardine.update(deltaTemps, poissonsAntagonistes);
                } else{
                    p.update(deltaTemps);
                }

                if(p.projectileSortEcran(camera)) {
                    projectiles.remove(i);
                    i--;
                }
            }

            //Supprime les antagonistes quand ils ne sont plus sur l'écran
            for (int i = 0; i < poissonsAntagonistes.size(); i++) {
                Antagonistes anta = poissonsAntagonistes.get(i);

                anta.update(deltaTemps);

                if (anta.antagonisteSortEcran(camera)) {
                    poissonsAntagonistes.remove(i);
                    i--;// nouvelle élément va être vérifier
                }

            }

            for (int i = 0; i < poissonsAntagonistes.size(); i++) {
                Antagonistes anta = poissonsAntagonistes.get(i);

                if(gontrand.enCollisionAvec(anta) && !gontrand.enClignote()){
                    gontrand.viePerdue();
                    gontrand.clignotage();

                    if (gontrand.getVieGRestant() == 0){
                        partieFini = true;
                    }
                }

                boolean collisionProjectile = false;

                for (Projectiles p : projectiles){
                    if (p.enCollisionAvec(anta)){
                        collisionProjectile = true;
                    }
                }
                if(collisionProjectile){
                    poissonsAntagonistes.remove(i);
                    i--;//nouvelle élément
                }
            }
        }

        if (!partieFini){

            if(Input.toucheAppuyer(KeyCode.P)){
                if (pause){
                    dePause(); //reprend le jeu
                } else {
                    enPause();
                }
            }

            if (Input.toucheAppuyer(KeyCode.R)){
                gontrand.reinitialiserVie();
            }

            if(Input.toucheAppuyer(KeyCode.D)){
                debug = !debug;
            }

            //pour pas spam les projectiles, il faut que le compte à rebours soit à 0. Si c'est true donc on peut lancer un projectile.
            if(Input.toucheAppuyer(KeyCode.SPACE)){
                if (tempsAuTir <= 0){
                    lancer = true;
                    tempsAuTir = DELAI;
                }
            } else {
                lancer = false;
            }

            // compte à rebours
            if (tempsAuTir > 0){
                tempsAuTir -= deltaTemps;
            }

            if (Input.toucheAppuyer(KeyCode.T)){
                prochainNiveau();
            }

            if (Input.toucheAppuyer(KeyCode.Q)){
                choisiProjectile = 1;
            }
            if (Input.toucheAppuyer(KeyCode.W)){
                choisiProjectile = 2;
            }
            if (Input.toucheAppuyer(KeyCode.E)){
                choisiProjectile = 3;
            }
            if (Input.toucheAppuyer(KeyCode.F)){
                debugChampElectrique = !debugChampElectrique;
            }
        }
    }

    public void draw(GraphicsContext context){
        context.setFill(fondCouleur);
        context.fillRect(0,0, JeuPoisson.WIDTH, JeuPoisson.HEIGHT);

        for(int i = 0; i< decors.size(); i++){
            decors.get(i).draw(context,camera);
        }

        gontrand.draw(context, camera);
        baril.draw(context, camera);

        if(debug){
            gontrand.debogageGontrand(context, camera);
            baril.debogageBaril(context, camera);
        }

        for (int i = 0; i< poissonsAntagonistes.size(); i++){
            poissonsAntagonistes.get(i).draw(context, camera);

            if(debug){
                poissonsAntagonistes.get(i).debogageAnta(context, camera);
            }

        }

        if(niveau){
            context.setFill(Color.WHITE);
            context.setFont(new Font("Arial", 35));

            Text niveauText = new Text("NIVEAU " + numeroNiveau);
            context.setTextAlign(TextAlignment.CENTER);

            context.fillText(niveauText.getText(),JeuPoisson.WIDTH/2.0,JeuPoisson.HEIGHT/2.0);
        }


        for (Projectiles p : projectiles){
            p.draw(context, camera);
            if(debug){
                p.debogageProjectiles(context, camera);
            }
            if(debugChampElectrique && p instanceof BoiteDeSardines sardines ){// vérifie si projectile est une boite de sardines
                sardines.debogageSardineAcceleration(context,camera);
            }
        }

        gontrand.dessinBarrevie(context);

        if(debug){
            double positionLigneDebug = JeuPoisson.WIDTH/5.0;

            context.setStroke(Color.RED);
            context.strokeLine(positionLigneDebug,0,positionLigneDebug,JeuPoisson.HEIGHT);

            int infoNbAnta = poissonsAntagonistes.size();
            int infoNbProjectiles = projectiles.size();

            double pourcentagePositionGNiveau = (gontrand.getPosition().getX()/largeurNiveau)*100;

            context.setFill(Color.WHITE);
            context.setFont(new Font("Arial", 20));
            context.setTextAlign(TextAlignment.LEFT);

            context.fillText("NB Antagonistes: " + infoNbAnta,20,60);
            context.fillText("NB Projectiles: " + infoNbProjectiles,20,80);
            context.fillText("Position Gontrand: " + pourcentagePositionGNiveau + " %",20,100);

        }

        if (pause){
            context.setFill(Color.rgb(0,0,0,0.5));// trouver sur le site Oracle Help Center: https://docs.oracle.com/javase/8/javafx/api/javafx/scene/paint/Color.html
            context.fillRect(0,0, JeuPoisson.WIDTH, JeuPoisson.HEIGHT);

            context.setFill(Color.WHITE);
            context.setFont(new Font("Arial", 45));

            Text pauseText = new Text("PAUSE");
            context.setTextAlign(TextAlignment.CENTER);

            context.fillText(pauseText.getText(),JeuPoisson.WIDTH/2.0,JeuPoisson.HEIGHT/2.0);
        }

        if(partieFini){
            context.setFill(Color.rgb(255,0,0,0.3));
            context.fillRect(0,0, JeuPoisson.WIDTH, JeuPoisson.HEIGHT);

            context.setFill(Color.DARKRED);
            context.setFont(new Font("Arial", 45));

            Text partieFiniText = new Text("FIN DE PARTIE ");
            context.setTextAlign(TextAlignment.CENTER);
            context.fillText(partieFiniText.getText(),JeuPoisson.WIDTH/2.0,JeuPoisson.HEIGHT/2.0);
        }

        if (debugChampElectrique){
            for(double x = 0; x< largeurNiveau; x+= 50){
                for(double y = 0; y< JeuPoisson.HEIGHT; y+= 50){

                    Point2D positionMonde = new Point2D(x, y);
                    Point2D positionEcran = camera.coordoEcran(positionMonde);

                    if(positionEcran.getX()>= 0 && positionEcran.getX() < JeuPoisson.WIDTH){
                        //Calcul champ électrique
                        Point2D force = BoiteDeSardines.champElectrique(poissonsAntagonistes, positionMonde);//huhhhh

                        //dessin vecteur force
                        UtilitairesDessins.dessinerVecteurForce(positionEcran, force, context);
                    }
                }
            }
        }
    }

    public boolean partieTerminerTemps(){
        return partieFini && tempsAffichageFinpartie >= 3;
    }

    public void creeProjectile(PoissonGentil g){
        //positions centre de gontrand
        double positionCentreXg = g.getPosition().getX() + g.getRayonX();
        double positionCentreYg = g.getPosition().getY() + g.getRayonY();

        if(choisiProjectile == 1){
            //mettre position etoile de mer au centre de gontrand
            double positionXe = positionCentreXg - EtoilesDeMer.WIDTH/2;
            double positionYe = positionCentreYg - EtoilesDeMer.HEIGHT/2;

            var etoileDeMer = new EtoilesDeMer(new Point2D(positionXe, positionYe));

            projectiles.add(etoileDeMer);

        } else if(choisiProjectile == 2){
            //mettre position hippocampes au centre de gontrand
            double positionXh = positionCentreXg - Hippocampes.WIDTH/2;
            double positionYh = positionCentreYg - Hippocampes.HEIGHT/2;

            Hippocampes hippocampes[] = new Hippocampes[3];
            for(Hippocampes h : hippocampes){
                h = new Hippocampes(new Point2D(positionXh, positionYh));
                projectiles.add(h);
            }
        } else if (choisiProjectile == 3) {
            //mettre position sardines au contre de gontrand
            double positionXs = positionCentreXg - BoiteDeSardines.WIDTH/2;
            double positionYs = positionCentreYg - BoiteDeSardines.HEIGHT/2;

            Point2D positionSardines = new Point2D(positionXs, positionYs);
            BoiteDeSardines sardines = new BoiteDeSardines(positionSardines);

            projectiles.add(sardines);
        }
    }

    public void creeBaril(){
        double positionBarilX = largeurNiveau * r.nextDouble(0.2,0.8);
        baril = new Baril(new Point2D(positionBarilX,0));

    }
}
