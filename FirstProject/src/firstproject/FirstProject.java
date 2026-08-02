/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package firstproject;

/**
 *
 * @author ikennaduruoha
 */
public class FirstProject {

    String name;
    int age;
    
    public FirstProject(String name, int age){
        this.name = name;
        this.age = age;
        
    }
    
    void displayProject(){
        System.out.println("firstproject.FirstProject.DisplayProject()");
    }
    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        FirstProject project1 = new FirstProject("John", 18);
        // TODO code application logic here
        project1.displayProject();
    }
    
}
