import validation.Validators;

public class Bouquet {
    private String theme;
    private Flower flower;
    private int numOfFlowers;

    public Bouquet(String theme, Flower flower, int numOfFlowers){
        this.theme = Validators.requireNonEmpty(theme, "theme");
        this.flower = Validators.requireNonNull(flower, "flower");
        this.numOfFlowers = Validators.requirePositive(numOfFlowers, "numOfFlowers");

    }

    public String getTheme(){
        return theme;
    }
    public Flower getFlower(){
        return flower;
    }
    public int getNumOfFlowers(){
        return numOfFlowers;
    }
    public void setTheme(String theme){
        this.theme = Validators.requireNonEmpty(theme, "theme");
    }
    public void setFlower(Flower flower){
        this.flower = Validators.requireNonNull(flower, "flower");
    }
    public void setNumOfFlowers(int numOfFlowers){
        this.numOfFlowers = Validators.requirePositive(numOfFlowers, "numOfFlowers");
    }
    public double getCost(){
        // Now safe from NPE due to constructor validation
        double unitPrice = flower.getUnitPrice();
        double cost = unitPrice * numOfFlowers;
        
        // Defensive check against overflow
        if (cost < unitPrice && numOfFlowers > 1) {
            throw new ArithmeticException("Cost calculation overflow");
        }
        
        return cost;

    }
    
    @Override
    public String toString() {
        return String.format(
            "Bouquet [Theme: %s, Flower: %s, Quantity: %d, Cost: $%.2f]",
            theme, flower.getName(), numOfFlowers, getCost()
        );
    }

}
