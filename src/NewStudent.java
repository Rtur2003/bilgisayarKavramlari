import utilities.IDGenerator;
import validation.Validators;

public class NewStudent {
    private String name;
    private String address;
    private String[] courses;
    private int[] grades;
    private int numCourses;
    private static final int MAX_COURSES = 30;

    private final int stuId;

    public NewStudent(){
        this("Unknown", "Unknown");

    }
    public NewStudent(String name, String address){
        this.name = Validators.requireNonNull(name, "name");
        this.address = Validators.requireNonNull(address, "address");
        this.courses = new String[MAX_COURSES];
        this.grades = new int[MAX_COURSES];
        this.numCourses = 0;

        this.stuId = IDGenerator.nextStudentId();
    }
   public String getName(){
        return name;

   }
   public String getAddress(){
       return address;
   }
   public void setAddress(String address){
        this.address = Validators.requireNonNull(address, "address");
   }
   public String toString(){
       return String.format("Student [ID: %d, Name: %s, Address: %s, Courses: %d]",
           stuId, name, address, numCourses);
   }

   /**
    * Adds a course and grade. Includes defensive bounds checking.
    * @param courseName the name of the course
    * @param grade the grade (0-100)
    * @return true if added successfully, false if array is full
    */
   public boolean addCourseGrade(String courseName, int grade) {
       Validators.requireNonEmpty(courseName, "courseName");
       Validators.requireInRange(grade, 0, 100, "grade");
       
       if (numCourses >= MAX_COURSES) {
           System.err.println("Cannot add course: maximum capacity (" + MAX_COURSES + ") reached");
           return false;
       }
       
       courses[numCourses] = courseName;
       grades[numCourses] = grade;
       numCourses++;
       return true;
   }

   public void printGrades(){
        if (numCourses == 0) {
            System.out.println("No courses enrolled");
            return;
        }
        System.out.println("Grades for " + name + ":");
        for (int i = 0; i < numCourses; i++){
            System.out.printf("  %s: %d%n", courses[i], grades[i]);
        }
   }

   public double getAverageGrade(){
        if (numCourses == 0) return 0.0;

        long sum = 0; // Use long to prevent overflow
        for (int i = 0; i < numCourses; i++) {
            sum += grades[i];

        }
        return (double) sum / numCourses;

   }
   
   public int getNumCourses() {
       return numCourses;
   }
   
   public static int getStudentCount() {
       return IDGenerator.getStudentCount();
   }




}
