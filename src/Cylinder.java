
import validation.Validators;

public class Cylinder {
    private double r;
    private double h;
    private static int noOfCylinder;

    public Cylinder(){
        this(0,0);
        noOfCylinder++;


    }

    public Cylinder(double r, double h) {
        this.r = Validators.requireNonNegative(Validators.requireFinite(r, "radius"), "radius");
        this.h = Validators.requireNonNegative(Validators.requireFinite(h, "height"), "height");
        noOfCylinder++;

    }
    
    public double getRadius() {
        return r;
    }
    
    public double getHeight() {
        return h;
    }
    
    public void setRadius(double r) {
        this.r = Validators.requireNonNegative(Validators.requireFinite(r, "radius"), "radius");
    }
    
    public void setHeight(double h) {
        this.h = Validators.requireNonNegative(Validators.requireFinite(h, "height"), "height");
    }
    
    public static int getNoOfCylinder(){
        return noOfCylinder;

    }
    public double calculateBaseArea(){
        return Math.PI * r * r;


    }
    public double calculateSurfaceArea() {
        return 2 * Math.PI * r *(r+h);


    }
    public double calculateVolume() {
        return Math.PI * r * r * h;

    }
    public double calculateMass(double density){
        Validators.requireNonNegative(Validators.requireFinite(density, "density"), "density");
        return calculateVolume() * density;


    }
    
    @Override
    public String toString() {
        return String.format(
            "Cylinder [Radius: %.2f, Height: %.2f, Volume: %.2f, Surface Area: %.2f]",
            r, h, calculateVolume(), calculateSurfaceArea()
        );
    }










}
