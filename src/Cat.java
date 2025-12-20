
import validation.Validators;

public class Cat {

        // --- Attributes ---
        private int x;
        private double direction;
        private String name;

        // --- Constructors ---
        public Cat() {
            this.x = 0;
            this.direction = 0.0;
            this.name = "Unnamed";
        }

        public Cat(int x, double direction, String name) {
            this.x = x;
            this.direction = Validators.requireFinite(direction, "direction");
            this.name = Validators.requireNonEmpty(name, "name");
        }
        
        // --- Getters ---
        public int getX() {
            return x;
        }
        
        public double getDirection() {
            return direction;
        }
        
        public String getName() {
            return name;
        }
        
        // --- Setters ---
        public void setName(String name) {
            this.name = Validators.requireNonEmpty(name, "name");
        }

        // --- Methods ---
        public void move() {
            // default hareket: x değerini 1 arttır
            x += 1;
        }

        public void move2(int a) {
            // x değerini a kadar arttır
            x += a;
        }

        public void turn(double angle) {
            // yönü değiştir
            this.direction += Validators.requireFinite(angle, "angle");
        }

        public void status() {
            System.out.println("Cat name: " + name);
            System.out.println("x: " + x);
            System.out.println("direction: " + direction);
        }
        
        @Override
        public String toString() {
            return String.format("Cat [Name: %s, Position: %d, Direction: %.2f]",
                name, x, direction);
        }
    }



