import utilities.IDGenerator;
import validation.Validators;

public class Person {
    private final int id;
    private String name;
    private int age;


    public Person() {
        this.id = IDGenerator.nextPersonId();
        this.name = "Unknown";
        this.age = 0;
    }
    public Person(String name, int age){
        this.id = IDGenerator.nextPersonId();
        this.name = Validators.requireNonEmpty(name, "name");
        this.age = Validators.requireNonNegative(age, "age");

    }
    public int getId(){
        return id;

    }
    public String getName(){
        return name;
    }
    public int getAge(){
        return age;
    }
    public static int getIdCounter(){
        return IDGenerator.getPersonCount();

    }

    public void setName(String name){
        this.name = Validators.requireNonEmpty(name, "name");

    }
    public void setAge(int age){
        this.age = Validators.requireNonNegative(age, "age");

    }
    
    @Override
    public String toString() {
        return String.format("Person [ID: %d, Name: %s, Age: %d]", id, name, age);
    }
}
