// File: view/MainView.java
package view;

import controller.CustomerController;
import controller.ItemController;
import controller.SaleController;

import model.Customer;
import model.Item;

import java.util.ArrayList;
import java.util.Scanner;


public class MainView {
    private Scanner input;
    private CustomerView customerView;
    private ItemView itemView;
    private SaleController saleController;
    private CustomerController customerController;
    private ItemController itemController;


    private ArrayList<Customer> customersList;
    private ArrayList<Item> itemList;


    public MainView (Scanner input){
        this.input = input;

        // Ensure resource directory exists before file operations
     //   createResourceDirectory();

        // Initialize shared data lists
        this.customersList = new ArrayList<>();
        this.itemList = new ArrayList<>();

        // Instantiate controllers, passing the shared lists.
        // This ensures all controllers operate on the same data instances.
        this.customerController = new CustomerController(customersList);
        this.itemController = new ItemController(itemList);
        this.saleController = new SaleController(customersList, itemList);

        // Load initial data for customers and items. SaleController loads in its constructor.
        customerController.loadCustomers();
        itemController.loadItems();

        // Pass controllers to their respective views for interaction
        customerView = new CustomerView(input, customerController);
        itemView = new ItemView(input, itemController);
    }

    /**
     * Creates the 'src/resources' directory if it does not already exist.
     * This is where data files will be stored.
     */
   /* private void createResourceDirectory() {
        File resourcesDir = new File("src/resources");
        if (!resourcesDir.exists()) {
            resourcesDir.mkdirs(); // Creates the directory including any necessary but nonexistent parent directories.
            System.out.println("Created directory: " + resourcesDir.getAbsolutePath());
        }
    }*/

    /**
     * Displays the main menu and handles navigation between different management modules.
     */
    public void showMainView( ){
        while (true) {
            System.out.println("\n=== MAIN MENU ===");
            System.out.println("1. Manage Items");
            System.out.println("2. Manage Customers");
            System.out.println("3. Make New Sale");
            System.out.println("4. Make Payment");
            System.out.println("5. Print Reports");
            System.out.println("6. Exit");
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
                    itemView.showItemMenu();
                    // After returning from Item menu, ensure any changes made to items are saved
                    itemController.saveItemToFile();
                    break;
                case 2:
                    customerView.showCustomerMenu();
                    // After returning from Customer menu, ensure any changes made to customers are saved
                    customerController.saveCustomersToFile();
                    break;
                case 3:
                    saleController.makeNewSale(input);
                    // After making a sale, ensure all related data changes are saved:
                    // - Customer's amount payable (updated in SaleController but needs CustomerController to save)
                    // - Item quantities (updated in SaleController but needs ItemController to save)
                    // - Sale and SaleLineItems themselves
                    customerController.saveCustomersToFile();
                    itemController.saveItemToFile();
                    saleController.saveSalesToFile();
                    saleController.saveSaleLineItemsToFile();
                    break;
                case 4:
                    saleController.makePayment(input);
                    // After making a payment, ensure relevant data changes are saved:
                    // - Customer's amount payable
                    // - Sale status
                    customerController.saveCustomersToFile();
                    saleController.saveSalesToFile();
                    break;
                case 5:
                    showReportsMenu();
                    break;
                case 6:
                    System.out.println("Exiting system... Goodbye!");
                    // Ensure all data is saved consistently before application exits
                    customerController.saveCustomersToFile();
                    itemController.saveItemToFile();
                    saleController.saveSalesToFile();
                    saleController.saveSaleLineItemsToFile();
                    input.close(); // Close the global scanner
                    System.exit(0);
                default:
                    // This case should ideally not be reached due to input validation above.
                    System.out.println("Invalid choice! Please try again (1-6).");
            }
        }
    }

    private void showReportsMenu() {
        while (true) {
            System.out.println("\n=== REPORTS MENU ===");
            System.out.println("1. View All Sales");
            System.out.println("2. View Active Sales");
            System.out.println("3. View Sale Details (by Sale ID)");
            System.out.println("4. View All Customers"); // Added report option
            System.out.println("5. View All Items"); // Added report option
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
                    saleController.viewAllSales();
                    break;
                case 2:
                    saleController.viewActiveSales();
                    break;
                case 3:
                    saleController.viewSaleDetails(input);
                    break;
                case 4:
                    customerController.displayCustomers(); // Using original method name
                    break;
                case 5:
                    itemController.displayItems(); // Using original method name
                    break;
                case 6:
                    return; // Go back to Main Menu
                default:
                    // This case should ideally not be reached due to validation above.
                    System.out.println("Invalid choice! Please try again.");
            }
        }
    }


    public static void main(String[] args){
        Scanner mainScanner = new Scanner(System.in);
        MainView mainView = new MainView(mainScanner);
        mainView.showMainView();
        mainScanner.close(); // Close the scanner when the application finishes
    }
}