/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package classwork1;

/**
 *
 * @author ikennaduruoha
 */
public class Classwork1 {

        // 🔹 Class variable (static)
    static String platform = "Choppr";

    // 🔹 Instance variables
    String name;
    int age;

    // Constructor
    Classwork1(String name, int age) {
        this.name = name;
        this.age = age;
    }

    void displayUser() {

        // 🔹 Local variable
        String message = "User details:";

        System.out.println(message);
        System.out.println("Platform: " + platform); // class variable
        System.out.println("Name: " + name);         // instance variable
        System.out.println("Age: " + age);           // instance variable
    }
    /**
     * @param args the command line arguments
     */
public static void main(String[] args) {

    // Creating objects
    Classwork1 user1 = new Classwork1("Ikenna", 20);
    Classwork1 user2 = new Classwork1("Dice", 22);

    user1.displayUser();
    user2.displayUser();

    // Accessing class variable
    System.out.println("Platform (shared): " + Classwork1.platform);
}
    
}
