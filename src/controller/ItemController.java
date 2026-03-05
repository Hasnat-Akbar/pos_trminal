// File: controller/ItemController.java
package controller;

import model.Item;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Scanner;


public class ItemController {

    private ArrayList<Item> itemsList;
    private static final String FILE_PATH = "src/resources/item.txt";
    private static final String HEADER = "ItemID          Description     Price           Quantity        CreationDate";
    private static final String SEPARATOR = "----------------------------------------------------------------------------------------------------";


    public ItemController(ArrayList<Item> itemList) {
        this.itemsList = itemList;

    }

    public void loadItems() {
        itemsList.clear(); // Clear existing data to prevent duplicates on reload
        itemsList.addAll(readItemFormFile()); // Add all items read from file
    }


    public void addItem(Scanner input) {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        String creationDate = now.format(dateFormat);
        int itemId = getNextItemId();
        System.out.println("🆔 Generated Item ID: " + itemId);

        System.out.print("Enter Item Description: ");
        String description = input.nextLine();

        System.out.print("Enter Price: ");
        double price = -1;
        while (price < 0) {
            try {
                price = input.nextDouble();
                if (price < 0) {
                    System.out.println("Price cannot be negative. Please enter a non-negative value:");
                }
            } catch (java.util.InputMismatchException e) {
                System.out.println("Invalid input. Please enter a numeric value for price:");
                input.next(); // Consume the invalid input
            } finally {
                input.nextLine();
            }
        }

        System.out.print("Enter Quantity: ");
        int quantity = -1;
        while (quantity < 0) {
            try {
                quantity = input.nextInt();
                if (quantity < 0) {
                    System.out.println("Quantity cannot be negative. Please enter a non-negative value:");
                }
            } catch (java.util.InputMismatchException e) {
                System.out.println("Invalid input. Please enter an integer value for quantity:");
                input.next(); // Consume the invalid input
            } finally {
                input.nextLine(); // Consume newline
            }
        }

        System.out.println("\n📋 Confirm the entered info:");
        System.out.println("ID: " + itemId);
        System.out.println("Description: " + description);
        System.out.println("Price: " + String.format("%.2f", price));
        System.out.println("Quantity: " + quantity);
        System.out.println("Creation Date: " + creationDate);

        System.out.print("Are you sure you want to save this info (yes/no)? ");
        String confirm = input.nextLine().trim();
        if (confirm.equalsIgnoreCase("yes")) {
            Item newItem = new Item(itemId, description, price, quantity, creationDate);
            itemsList.add(newItem);
            saveItemToFile();
            System.out.println("✅ Item added successfully");
        } else {
            System.out.println("❌ Operation cancelled.");
        }
    }


    public void findItem(Scanner input) {
        if (itemsList.isEmpty()) {
            System.out.println("⚠ The item list is empty. No items to search.");
            return;
        }
        System.out.print("🔍 Enter Item ID to search: ");
        int itemId = -1;
        while (true) {
            try {
                itemId = input.nextInt();
                input.nextLine(); // Consume newline
                break;
            } catch (java.util.InputMismatchException e) {
                System.out.println("Invalid input. Please enter a numeric Item ID:");
                input.next(); // Consume the invalid input
            }
        }

        Item foundItem = null;
        for (Item item : itemsList) {
            if (item.getItemId() == itemId) {
                foundItem = item;
                break;
            }
        }
        if (foundItem != null) {
            System.out.println("✅ Item found:");
            printItemDetail(foundItem);
        } else {
            System.out.println("❌ Item with ID " + itemId + " not found.");
        }
    }


    public void removeItem(Scanner input) {
        if (itemsList.isEmpty()) {
            System.out.println("⚠ Item List is Empty. Nothing to remove.");
            return;
        }
        System.out.print("Enter ID of the item you want to remove: ");
        int itemId = -1;
        while (true) {
            try {
                itemId = input.nextInt();
                input.nextLine(); // Consume newline
                break;
            } catch (java.util.InputMismatchException e) {
                System.out.println("Invalid input. Please enter a numeric Item ID:");
                input.next(); // Consume the invalid input
            }
        }

        Item itemToRemove = null;
        for (Item item : itemsList) {
            if (item.getItemId() == itemId) {
                itemToRemove = item;
                break;
            }
        }

        if (itemToRemove != null) {
            itemsList.remove(itemToRemove);
            saveItemToFile();
            System.out.println("✅ Item with ID " + itemId + " removed successfully");
        } else {
            System.out.println("❌ Item with ID " + itemId + " does not exist");
        }
    }


    public void modifyItem(Scanner input) {
        if (itemsList.isEmpty()) {
            System.out.println("⚠ The item list is empty. No items to modify.");
            return;
        }
        System.out.print("🔍 Enter item ID to modify: ");
        int itemId = -1;
        while (true) {
            try {
                itemId = input.nextInt();
                input.nextLine(); // Consume newline
                break;
            } catch (java.util.InputMismatchException e) {
                System.out.println("Invalid input. Please enter a numeric Item ID:");
                input.next(); // Consume the invalid input
            }
        }

        Item itemToModify = null;
        for (Item item : itemsList) {
            if (item.getItemId() == itemId) {
                itemToModify = item;
                // --- Keeping original user logic: prompts and returns inside loop ---
                System.out.println("\nCurrent Item Details:");
                printItemDetail(itemToModify);

                System.out.println("\nEnter new details (press Enter to keep current value):");

                System.out.print("New Description (" + itemToModify.getDescription() + "): ");
                String newDesc = input.nextLine();
                if (!newDesc.isEmpty()) {
                    itemToModify.setDescription(newDesc);
                }

                System.out.print("New Price (" + String.format("%.2f", itemToModify.getPrice()) + "): ");
                String newPriceStr = input.nextLine();
                if (!newPriceStr.isEmpty()) {
                    try {
                        double newPrice = Double.parseDouble(newPriceStr);
                        if (newPrice >= 0) {
                            itemToModify.setPrice(newPrice);
                        } else {
                            System.out.println("Price cannot be negative. Keeping current.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid price format. Keeping current.");
                    }
                }

                System.out.print("New Quantity (" + itemToModify.getQuantity() + "): ");
                String newQuantityStr = input.nextLine();
                if (!newQuantityStr.isEmpty()) {
                    try {
                        int newQuantity = Integer.parseInt(newQuantityStr);
                        if (newQuantity >= 0) {
                            itemToModify.setQuantity(newQuantity);
                        } else {
                            System.out.println("Quantity cannot be negative. Keeping current.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid quantity format. Keeping current.");
                    }
                }

                saveItemToFile();
                System.out.println("✅ Item updated successfully");
                return; // Return after modifying the found item as per user's original logic
            }
        }
        System.out.println("❌ Item with ID " + itemId + " not found.");
    }

    public void displayItems() { // Original name kept
        if (itemsList.isEmpty()) {
            System.out.println("📭 Item list is empty. Add some items first.");
            return;
        }
        System.out.println("\n📋 Item List:");
        System.out.println(HEADER);
        System.out.println(SEPARATOR);
        for (Item item : itemsList) {
            // Ensure widths match HEADER for proper alignment.
            // ItemID(16), Description(16), Price(16), Quantity(16), CreationDate(20)
            String formatted = String.format("%-16d%-16s%-16.2f%-16d%-20s",
                    item.getItemId(),
                    item.getDescription(),
                    item.getPrice(),
                    item.getQuantity(),
                    item.getCreationDate());
            System.out.println(formatted);
        }
        System.out.println(SEPARATOR);
    }

    public void printItemDetail(Item item) {
        System.out.println("ID: " + item.getItemId());
        System.out.println("Description: " + item.getDescription());
        System.out.println("Price: " + String.format("%.2f", item.getPrice()));
        System.out.println("Quantity: " + item.getQuantity());
        System.out.println("Creation Date: " + item.getCreationDate());
        System.out.println("------------------------------------");
    }

    private int getNextItemId() {
        int maxId = 0;
        for (Item item : itemsList) { // Retaining for-each loop as requested
            if (item.getItemId() > maxId) {
                maxId = item.getItemId();
            }
        }
        return maxId + 1;
    }

    public void saveItemToFile() { // Original name kept
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_PATH))) {
            out.println(HEADER);
            out.println(SEPARATOR);
            for (Item item : itemsList) { // Retaining for-each loop as requested
                // Ensure widths match HEADER for proper alignment.
                // ItemID(16), Description(16), Price(16), Quantity(16), CreationDate(20)
                String formatted = String.format("%-16d%-16s%-16.2f%-16d%-20s",
                        item.getItemId(),
                        item.getDescription(),
                        item.getPrice(),
                        item.getQuantity(),
                        item.getCreationDate());
                out.println(formatted);
            }
        } catch (IOException e) {
            System.err.println("❌ Error writing to item file: " + e.getMessage());
        }
    }

    private ArrayList<Item> readItemFormFile() { // Original name kept
        ArrayList<Item> items = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            // Skip header and separator lines
            reader.readLine(); // HEADER
            reader.readLine(); // SEPARATOR

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty() || line.trim().startsWith(SEPARATOR.substring(0, 5))) {
                    continue;
                }
                try {
                    // Adjust substring indices based on the savItemToFile() format:
                    // ItemID(16), Description(16), Price(16), Quantity(16), CreationDate(20)
                    int itemId = Integer.parseInt(line.substring(0, 16).trim());
                    String description = line.substring(16, 32).trim();
                    double price = Double.parseDouble(line.substring(32, 48).trim());
                    int quantity = Integer.parseInt(line.substring(48, 64).trim());
                    String creationDate = line.substring(64, 84).trim(); // Read 20 characters for date/time

                    items.add(new Item(itemId, description, price, quantity, creationDate));
                } catch (NumberFormatException | StringIndexOutOfBoundsException e) {
                    System.err.println("⚠️ Skipping malformed item line: '" + line + "' - Error: " + e.getMessage());
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Item file not found. A new one will be created upon saving.");
        } catch (IOException e) {
            System.err.println("❌ Error reading item file: " + e.getMessage());
        }
        return items;
    }
}
