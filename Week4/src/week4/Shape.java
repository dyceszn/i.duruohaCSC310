/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package week4;

/**
 *
 * @author ikennaduruoha
 */
abstract class Shape {
    String color;
    
    abstract double area();
    public abstract String toString();
    
    public  Shape(String color){
        System.out.println();
        this.color = color;
    }
    
    public String getColor(){
        return color;
    }    
    
    
}

class Trapezium extends Shape {

    int base1;
    int base2;
    int height;

    public Trapezium(String color, int base1, int base2, int height) {
        this.base1 = base1;
        this.base2 = base2;
        this.height = height;
    }

    @Override 
       double area() {
        return (base1 + base2) * height;
    }

    public double getPerimeter(int side1, int side2, int side3, int side4) {
        return side1 + side2 + side3 + side4;
    }

    @Override
    public String toString() {
        return "Trapezium color: " + color + ", Area: " + area();
    }
}


class Parallelogram extends Shape {

    int base1;
    int base2;


    public Parallelogram(String color, int base1, int base2) {
        this.base1 = base1;
        this.base2 = base2;
    }

    @Override 
       double area() {
        return 0.5 * (base1 * base2);
    }

    public double getPerimeter(int side1, int side2, int side3, int side4) {
        return side1 + side2 + side3 + side4;
    }

    @Override
    public String toString() {
        return "Parallelogram color: " + color + ", Area: " + area();
    }
}