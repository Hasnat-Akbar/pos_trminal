/*
package view;

import controller.CustomerController;
import controller.ItemController;

import java.util.Scanner;

public class Test {
    public  static void  main(String[] args){

        CustomerController controller=new CustomerController();
        ItemController itemController=new ItemController();
        Scanner input =new Scanner(System.in);

            while (true){
                System.out.println("test");
                System.out.println("1 to add ");
                System.out.println("2 remove");
                System.out.println("3 to search");
                System.out.println("4 to add item");
                System.out.println("5 to search item");
                System.out.println("6 to remove  item");
                System.out.println("7 to remove  item");
                System.out.println("8to remove  item");

                System.out.println("enter choice");
                int choice = input.nextInt();
                input.nextLine();
                if (choice==1){
                    controller.addCustomer(input);

                }
                else if (choice==2){
                    controller.removeCustomer(input);
                }
                else if(choice==3){
                    controller.searchCustomer(input);
                }
                else if (choice==4){
                    itemController.addItem(input);
                }
                else if (choice==5){
                    itemController.findItem(input);
                }
                else if (choice==6){
                    itemController.removeItem(input);
                }
                else if (choice==7){
                    itemController.modifyItem(input);
                }
                else if (choice==8){
                    controller.modifyCustomer(input);
                }
        }
    }
}
*/
