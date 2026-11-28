package ca.qc.bdeb.sim.tp2walasheima;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;

public class Camera {
    private Point2D positionCamera;
    Point2D velociteCamera;

    public Camera(Point2D positionCamera) {
        this.positionCamera = new Point2D(0,0);
    }

    public Point2D coordoEcran(Point2D positionMonde){
        return positionMonde.subtract(positionCamera);
    }

    //au besoin
    public Point2D getPositionCamera() {
        return positionCamera;
    }

    //au besoin
    public void setPositionCamera(Point2D positionCamera) {
        this.positionCamera = positionCamera;
    }

    public void update(double deltaTemps, PoissonGentil gontrand){

        double largeurEcran = JeuPoisson.WIDTH;
        double positionGontrand = gontrand.getPosition().getX();
        double limiteGontrandMonde = largeurEcran * 1/5;
        double largeurNiveau = largeurEcran * 8;
        //double positionMaxCamera = <largeur ecran; LA CLEFFF  xecran = ⃗xobjet − ⃗xcamera

        if(positionGontrand > positionCamera.getX()){
            //camera avance
            //mais aussi depasse pas fin niveau
            //cam ne recule pas
        }


        positionCamera = positionCamera.add(velociteCamera.multiply(deltaTemps));
    }
    public void draw(GraphicsContext context, Camera camera){

        /*context.setFill(color);

        context.fillRect(coordoEcran.getX(), coordoEcran().getY(),taille.getX(), taille.getY());
    */
    }

}
