
import repository.*;


import java.util.*;
public class Main {
    public static void main( String[] args){



System.out.println("---CAR RENTAL SYSTEM---");



FileManager.createFile("users.txt");
FileManager.createFile("cars.txt");
FileManager.createFile("rentals.txt");

Scanner input= new Scanner(System.in);


while (true){

System.out.println("1- Login " + "\n" + "2- Exit" + "\n" );
System.out.print("choose an option: ");
int choice = input.nextInt();

if (choice == 1){
    System.out.println(" Login selected! \n");
    break;
}

else if( choice == 2){
    System.out.println("Good bye!");
    break;

}else {
    System.out.print(" INVALID CHOICE! \n");

}

}

input.close();

    }
    
}
