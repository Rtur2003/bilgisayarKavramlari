import validation.Validators;

public class Flower {
    private String color;
    private String name;
    private double unitPrice;

    public Flower(String color, String name, double unitPrice){
        this.color = Validators.requireNonEmpty(color, "color");
        this.name = Validators.requireNonEmpty(name, "name");
        this.unitPrice = Validators.requirePositive(
            Validators.requireFinite(unitPrice, "unitPrice"),
            "unitPrice"
        );


    }
    public String getColor(){
        return color;


    }
    public String getName(){
        return name;


    }
    public double getUnitPrice(){
        return unitPrice;


    }
    public void setColor(String color){
        this.color = Validators.requireNonEmpty(color, "color");
    }
    public void setName(String name){
        this.name = Validators.requireNonEmpty(name, "name");
    }
    public void setUnitPrice(double unitPrice){
        this.unitPrice = Validators.requirePositive(
            Validators.requireFinite(unitPrice, "unitPrice"),
            "unitPrice"
        );
    }
    
    @Override
    public String toString() {
        return String.format("Flower [Name: %s, Color: %s, Price: $%.2f]",
            name, color, unitPrice);
    }


}
