package view;

import controller.CustomerController;
import java.util.Scanner;


public class CustomerView {
    private Scanner input;
    private CustomerController customerController;

    public CustomerView(Scanner input, CustomerController customerController) {
        this.input = input;
        this.customerController = customerController;
    }

    public void showCustomerMenu() {
        while (true) {
            System.out.println("\n=== CUSTOMER MENU ===");
            System.out.println("1. Add Customer");
            System.out.println("2. Remove Customer");
            System.out.println("3. Update Customer");
            System.out.println("4. Search Customer");
            System.out.println("5. View All Customers");
            System.out.println("6. Back to Main Menu");
            System.out.print("Enter your choice: ");
            int choice = -1;
            while (true) {
                try {
                    choice = input.nextInt();
                    input.nextLine(); // Consume newline
                    if (choice >= 1 && choice <= 6) break;
                    System.out.println("Invalid choice. Please enter a number between 1 and 6.");
                } catch (java.util.InputMismatchException e) {
                    System.out.println("Invalid input. Please enter a numeric choice:");
                    input.next(); // Consume the invalid input
                }
            }

            switch (choice) {
                case 1:
                    customerController.addCustomer(input);
                    break;
                case 2:
                    customerController.removeCustomer(input);
                    break;
                case 3:
                    customerController.modifyCustomer(input);
                    break;
                case 4:
                    customerController.searchCustomer(input);
                    break;
                case 5:
                    customerController.displayCustomers(); // Using original method name
                    break;
                case 6:
                    return; // Go back to Main Menu
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        }
    }
}
