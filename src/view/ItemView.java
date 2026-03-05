// File: view/ItemView.java
        package view;

import controller.ItemController;
import java.util.Scanner;


public class ItemView {
    private Scanner input;
    private ItemController itemController;


    public ItemView(Scanner input, ItemController itemController) {
        this.input = input;
        this.itemController = itemController;
    }

    public void showItemMenu() {
        while (true) {
            System.out.println("\n=== ITEM MANAGEMENT ===");
            System.out.println("1. Add new Item");
            System.out.println("2. Update Item details");
            System.out.println("3. Find Items");
            System.out.println("4. Remove Existing Item");
            System.out.println("5. View All Items");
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
                    itemController.addItem(input);
                    break;
                case 2:
                    itemController.modifyItem(input);
                    break;
                case 3:
                    itemController.findItem(input);
                    break;
                case 4:
                    itemController.removeItem(input);
                    break;
                case 5:
                    itemController.displayItems();
                    break;
                case 6:
                    return; // Go back to Main Menu
                default:
                    // This case should ideally not be reached due to validation above.
                    System.out.println("Invalid choice! Please try again (1-6).");
            }
        }
    }
}
