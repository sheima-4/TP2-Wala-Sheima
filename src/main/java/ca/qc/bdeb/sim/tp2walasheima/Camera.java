package ca.qc.bdeb.sim.tp2walasheima;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;

public class Camera {
    private Point2D positionCamera;

    public Camera() {
        this.positionCamera = new Point2D(0,0);
    }

    public Point2D coordoEcran(Point2D positionMonde){
        return positionMonde.subtract(positionCamera);
    }

    public Point2D getPositionCamera() {
        return positionCamera;
    }

    public void setPositionCamera(Point2D positionCamera) {
        this.positionCamera = positionCamera;
    }

    public void update(PoissonGentil gontrand){

        double largeurEcran = JeuPoisson.WIDTH;
        double positionGontrand = gontrand.getPosition().getX();
        double limiteGontrandMonde = largeurEcran /5.0;
        double largeurNiveau = largeurEcran * 8;
        double positionMaxCamera =largeurNiveau - largeurEcran; //Des notes de cours:  ⃗xcamera= ⃗xobjet-xecran

        if(positionGontrand > positionCamera.getX() + limiteGontrandMonde){

            //camera avance
            double positionXCam = positionGontrand - limiteGontrandMonde;

            //empeche la caméra de dépassser le niveau
            positionXCam = Math.min(positionXCam, positionMaxCamera);// prend la plus grande valeur

            //empeche la caméra de reculer
            positionXCam = Math.max(positionCamera.getX(), positionXCam);// prend la plus grande valeur

            positionCamera = new Point2D(positionXCam,0);

        }
    }

    public void reinitialiserCam(){//pour chaque début de niveau
        positionCamera = new Point2D(0,0);
    }

    public void draw(GraphicsContext context, Camera camera){

        /*context.setFill(color);

        context.fillRect(coordoEcran.getX(), coordoEcran().getY(),taille.getX(), taille.getY());
    */
    }

}
