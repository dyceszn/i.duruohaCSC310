/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package controlstructures;

import java.util.Scanner;

/**
 *
 * @author ikennaduruoha
 */
public class ControlStructures {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        
        String name;
        Scanner input = new Scanner(System.in);
        System.out.println("Enter your name:");
        name = input.nextLine();

        System.out.println(name);
        
        input.close();
        
//        Exercise 1
//        int age = 18;
//        if (age >= 18){
//            System.out.println("You are eligible to vote");
//        }
//        else{
//            System.out.println("You are not eligible to vote");
//        }

//        Exercise 2
//        int day = 18;
//        if (day == 1) {
//            System.out.println("Sunday");
//        } else if (day == 2) {
//            System.out.println("Monday");
//        } else if (day == 3) {
//            System.out.println("Tuesday");
//        } else if (day == 4) {
//            System.out.println("Wednesday");
//        } else if (day == 5) {
//            System.out.println("Thursday");
//        } else if (day == 6) {
//            System.out.println("Friday");
//        } else if (day == 7) {
//            System.out.println("Saturday");
//        } else {
//            System.out.println("Not a valid day");
//        }
    
//        Exercise 3
//        int i = 1;
//        while (i <= 10) {
//            System.out.println(i);
//            i++;
//        }
//
//        while (i <= 10) {
//            System.out.println(i);
//            ++i;
//        }
        
//        Exercise 4j
//        int i = 1;
//        do {
//            System.out.println(i);
//            i++;
//        } while (i <= 10);
    }

}
