
import utilities.IDGenerator;
import validation.Validators;

public class GameCharacter {
    private final int characterId;
    private String name;
    private int level;
    private int health;

    public GameCharacter(String name, int level, int health){
        this.characterId = IDGenerator.nextCharacterId();
        this.name = Validators.requireNonEmpty(name, "name");
        this.level = Validators.requirePositive(level, "level");
        this.health = Validators.requireNonNegative(health, "health");

    }
    public int getCharacterId(){return characterId;}
    public String getName(){return name;}
    public int getLevel() {return level;}
    public int getHealth(){return health;}
    public static int getTotalCharacters(){return IDGenerator.getCharacterCount();}
    
    public void takeDamage(int damage){
        Validators.requireNonNegative(damage, "damage");
        health = Math.max(0, health - damage);
    }
    
    public void heal(int amount){
        Validators.requireNonNegative(amount, "heal amount");
        // Prevent integer overflow
        if (health > Integer.MAX_VALUE - amount) {
            health = Integer.MAX_VALUE;
        } else {
            health += amount;
        }
    }
    
    public String getInfo(){
        return String.format(
            "Character [ID: %d, Name: %s, Level: %d, Health: %d]",
            characterId, name, level, health
        );

    }
    
    @Override
    public String toString() {
        return getInfo();
    }
}


