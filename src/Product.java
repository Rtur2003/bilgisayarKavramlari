import utilities.IDGenerator;
import validation.Validators;

public class Product {

    private String name;
    private int quality;
    private double price;
    private final int productId;

    public Product(){
        this.name = "";
        this.quality = 0;
        this.price = 0.0;
        this.productId = IDGenerator.nextProductId();

    }
    public Product(String name, int quality, double price){
        // Defensive validation - fail fast on invalid input
        this.name = Validators.requireNonNull(name, "name");
        this.quality = Validators.requireNonNegative(quality, "quality");
        this.price = Validators.requireNonNegative(
            Validators.requireFinite(price, "price"), 
            "price"
        );
        this.productId = IDGenerator.nextProductId();

    }
    public String getName() {

        return name;
    }
    public int getQuality() {

        return quality;
    }
    public double getPrice() {

        return price;
    }
    public int getProductId() {

        return productId;
    }
    public static int getCounterId(){
        return IDGenerator.getProductCount();

    }
    public double getItemValue() {
        // Fixed: was returning productId, should return quality * price
        return quality * price;
    }
    public void setName(String name){
        this.name = Validators.requireNonNull(name, "name");
    }
    public void setQuality(int quality){
        this.quality = Validators.requireNonNegative(quality, "quality");

    }
    public void setPrice(double price){
        this.price = Validators.requireNonNegative(
            Validators.requireFinite(price, "price"),
            "price"
        );

    }
    public String toString() {
        return String.format(
            "Product [ID: %d, Name: %s, Quality: %d, Price: $%.2f, Value: $%.2f]",
            productId, name, quality, price, getItemValue()
        );
    }





}
