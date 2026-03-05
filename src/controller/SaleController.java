package controller;

import model.Customer;
import model.Item;
import model.Sale;
import model.SaleLineItem;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Scanner;


public class SaleController {
    private ArrayList<Sale> salesList;
    private ArrayList<Item> itemList; // Shared list from MainView
    private ArrayList<Customer> customersList; // Shared list from MainView
    private ArrayList<SaleLineItem> saleLineItems;
    private static final String FILE_PATH_SALE = "src/resources/sale.txt";
    // Corrected HEADER_SALE as per assignment document
    private static final String HEADER_SALE = "SaleID          CustomerID      SaleDate            Status";
    private static final String FILE_PATH_SALELINE = "src/resources/saleLineItem.txt"; // Corrected extension
    // Corrected HEADER_SALELINE as per assignment document
    private static final String HEADER_SALELINE = "LineNo          SaleID          ItemID          Quantity        Amount";
    private static final String SEPARATOR = "----------------------------------------------------------------------------------------------------";

    // Kept private static int saleLinNo = 1 as it's user's original. It should be based on nextLineNo.
    // private static int saleLinNo = 1; // This should be dynamically determined like getNextSaleLineNo()

    /**
     * Constructs a new SaleController.
     *
     * @param customersList A shared ArrayList for customer data.
     * @param itemList      A shared ArrayList for item data.
     */
    public SaleController(ArrayList<Customer> customersList, ArrayList<Item> itemList) {
        this.salesList = new ArrayList<>();
        this.saleLineItems = new ArrayList<>();
        this.itemList = itemList; // Assign shared list
        this.customersList = customersList; // Assign shared list
        loadSales();
        loadSaleLineItems(); // Load sale line items
    }

    private void loadSales() {
        salesList = readSalesFromFile();
    }

    private void loadSaleLineItems() {
        saleLineItems = readSaleLineItemsFromFile();
    }


    private int getNextSalId() {
        int maxSaleId = 0;
        for (Sale sale : salesList) { // Retaining for-each loop as requested
            if (sale.getSaleId() > maxSaleId) {
                maxSaleId = sale.getSaleId();
            }
        }
        return maxSaleId + 1;
    }

    private int getNextSaleLineNo() {
        int maxLineNo = 0;
        for (SaleLineItem sli : saleLineItems) { // Retaining for-each loop as requested
            if (sli.getLineNo() > maxLineNo) {
                maxLineNo = sli.getLineNo();
            }
        }
        return maxLineNo + 1;
    }

    public void makeNewSale(Scanner input) {
        int saleId = getNextSalId();
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        String saleDate = now.format(dateFormat);

        System.out.println("\n=== New Sale ===");
        System.out.println("Sales Date: " + saleDate);
        System.out.println("Generated sale number: " + saleId);
        System.out.print("Enter Customer ID: ");
        int customerId = -1;
        while (true) {
            try {
                customerId = input.nextInt();
                input.nextLine(); // Consume newline
                break;
            } catch (java.util.InputMismatchException e) {
                System.out.println("Invalid input. Please enter a numeric Customer ID:");
                input.next(); // Consume the invalid input
            }
        }

        Customer foundCustomer = null;
        for (Customer customer : customersList) {
            if (customer.getCustomerId() == customerId) {
                foundCustomer = customer;
                break;
            }
        }

        if (foundCustomer == null) {
            System.out.println("❌ Customer not found. Sale cancelled.");
            return;
        }

        Sale newSale = new Sale(saleId, customerId, saleDate, "active");
        salesList.add(newSale);
        saveSalesToFile();

        int choice;
        do {
            System.out.println("\nChoices:");
            System.out.println("1. Add item to sale ");
            System.out.println("2. End Sale");
            System.out.println("3. Remove Item from sale ");
            System.out.println("4. Cancel Sale");
            System.out.print("Choose option (1-4): ");
            choice = -1;
            while (true) {
                try {
                    choice = input.nextInt();
                    input.nextLine(); // Consume newline
                    if (choice >= 1 && choice <= 4) break;
                    System.out.println("Invalid choice. Please enter a number between 1 and 4.");
                } catch (java.util.InputMismatchException e) {
                    System.out.println("Invalid input. Please enter a numeric choice:");
                    input.next(); // Consume the invalid input
                }
            }


            switch (choice) {
                case 1:
                    addItemToSale(input, saleId, foundCustomer);
                    break;
                case 2:
                    endSale(newSale, input); // Pass scanner for "Press any key to continue"
                    // Customer's amount payable will be updated after sale completion (or payment).
                    // This update needs to be persisted by CustomerController.
                    break;
                case 3:
                    removeItemFromSale(input, saleId);
                    break;
                case 4:
                    cancelSale(saleId);
                    // If sale is cancelled, exit the loop
                    choice = 5; // Set choice to exit the loop (loop condition is choice != 2 && choice != 4)
                    break;
                default:
                    // This case should ideally not be reached due to validation above, but kept for robustness.
                    System.out.println("Invalid choice! Please try again.");
            }
        } while (choice != 2 && choice != 4); // Loop until sale is ended (2) or cancelled (4)
    }


    private void addItemToSale(Scanner input, int saleId, Customer customer) {
        System.out.print("Enter Item ID: ");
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
        for (Item item : itemList) {
            if (item.getItemId() == itemId) {
                foundItem = item;
                break;
            }
        }

        if (foundItem == null) {
            System.out.println("❌ Item not found.");
            return;
        }

        System.out.println("Description: " + foundItem.getDescription());
        System.out.println("Price: " + String.format("%.2f", foundItem.getPrice()));
        System.out.println("Available Quantity: " + foundItem.getQuantity());
        System.out.print("Enter Quantity to add: ");
        int quantity = -1;
        while (true) {
            try {
                quantity = input.nextInt();
                input.nextLine(); // Consume newline
                if (quantity > 0) break;
                System.out.println("Quantity must be positive. Please enter a valid quantity:");
            } catch (java.util.InputMismatchException e) {
                System.out.println("Invalid input. Please enter an integer quantity:");
                input.next(); // Consume the invalid input
            }
        }

        if (quantity > foundItem.getQuantity()) {
            System.out.println("❌ Not enough stock! Only " + foundItem.getQuantity() + " available.");
            return;
        }

        double amount = foundItem.getPrice() * quantity;
        if ((calculateSaleTotal(saleId) + amount) > customer.getSalesLimit()) {
            System.out.println("❌ Cannot add item. Total sale amount will exceed customer's sales limit of " + String.format("%.2f", customer.getSalesLimit()) + "!");
            return;
        }

        // Check if item already exists in current sale, if so, update quantity
        SaleLineItem existingLineItem = null;
        int existingLineItemIndex = -1;
        for (int i = 0; i < saleLineItems.size(); i++) { // Using indexed loop for safe modification/removal
            SaleLineItem sli = saleLineItems.get(i);
            if (sli.getSaleId() == saleId && sli.getItemId() == itemId) {
                existingLineItem = sli;
                existingLineItemIndex = i;
                break;
            }
        }

        if (existingLineItem != null) {
            System.out.println("Item already in sale. Updating quantity.");
            // Create a new SaleLineItem with updated quantity and amount.
            // Old lineNo is reused for consistency, but a new one could also be generated if lineNo is per-sale.
            SaleLineItem updatedLineItem = new SaleLineItem(existingLineItem.getLineNo(), saleId, itemId, existingLineItem.getQuantity() + quantity, existingLineItem.getAmount() + amount);
            saleLineItems.set(existingLineItemIndex, updatedLineItem); // Replace the old entry
        } else {
            SaleLineItem saleLineItem = new SaleLineItem(getNextSaleLineNo(), saleId, itemId, quantity, amount);
            saleLineItems.add(saleLineItem);
        }

        saveSaleLineItemsToFile(); // Save the updated list of sale line items

        // Decrease stock quantity immediately
        foundItem.setQuantity(foundItem.getQuantity() - quantity);
        // This change needs to be saved by the ItemController later.

        System.out.println("✅ Item added to sale successfully!");
        System.out.println("Current Sale Total: Rs. " + String.format("%.2f", calculateSaleTotal(saleId)));
    }

    private void removeItemFromSale(Scanner input, int saleId) { // Original name kept
        System.out.print("Enter Item ID to remove from current sale: ");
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

        SaleLineItem itemToRemove = null;
        int removeIndex = -1;
        // Iterate backwards to safely remove elements while iterating
        for (int i = saleLineItems.size() - 1; i >= 0; i--) {
            SaleLineItem saleLineItem = saleLineItems.get(i);
            if (saleLineItem.getItemId() == itemId && saleLineItem.getSaleId() == saleId) {
                itemToRemove = saleLineItem;
                removeIndex = i;
                break;
            }
        }

        if (itemToRemove != null) {
            saleLineItems.remove(removeIndex);
            saveSaleLineItemsToFile(); // Save the updated list of sale line items

            // Return item quantity to stock
            Item foundItem = null;
            for (Item item : itemList) { // Retaining for-each loop as requested
                if (item.getItemId() == itemToRemove.getItemId()) {
                    foundItem = item;
                    break;
                }
            }
            if (foundItem != null) {
                foundItem.setQuantity(foundItem.getQuantity() + itemToRemove.getQuantity());
                // This change needs to be saved by the ItemController later.
            }
            System.out.println("✅ Item removed from current sale.");
            System.out.println("Current Sale Total: Rs. " + String.format("%.2f", calculateSaleTotal(saleId)));
        } else {
            System.out.println("❌ Item not found in current sale.");
        }
    }

    /**
     * Completes an active sale. Calculates and displays the total amount.
     * Updates the sale status to "Completed".
     *
     * @param sale  The Sale object to be ended.
     * @param input The Scanner object for user input (for "press any key" prompt).
     */
    private void endSale(Sale sale, Scanner input) { // Added Scanner parameter
        boolean hasItem = false;
        for (SaleLineItem saleLineItem : saleLineItems) { // Retaining for-each loop as requested
            if (saleLineItem.getSaleId() == sale.getSaleId()) {
                hasItem = true;
                break;
            }
        }
        if (!hasItem) {
            System.out.println("Cannot end sale with no items! Please add items first.");
            return;
        }

        sale.setStatus("Completed");
        saveSalesToFile(); // Save the updated sale status

        System.out.println("\nSales ID: " + sale.getSaleId());
        Customer customer = null;
        for (Customer c : customersList) { // Retaining for-each loop as requested
            if (c.getCustomerId() == sale.getCustomerId()) {
                customer = c;
                break;
            }
        }
        System.out.println("Customer ID: " + sale.getCustomerId() + "\t\t\t\tName: " + (customer != null ? customer.getName() : "N/A"));
        System.out.println("Sales Date: " + sale.getSaleDate());
        System.out.println(SEPARATOR);
        // Using fixed-width format for display output as per assignment example
        System.out.println("Item Id\t\tDescription\t\t\tQuantity\t\tAmount");
        System.out.println(SEPARATOR);

        double totalSaleAmount = 0;
        for (SaleLineItem sli : saleLineItems) { // Retaining for-each loop as requested
            if (sli.getSaleId() == sale.getSaleId()) {
                Item item = null;
                for (Item i : itemList) { // Retaining for-each loop as requested
                    if (i.getItemId() == sli.getItemId()) {
                        item = i;
                        break;
                    }
                }
                String desc = (item != null ? item.getDescription() : "Unknown Item");
                // Format: ItemId (8), Description (20), Quantity (10), Amount (float with 2 decimals)
                System.out.printf("%-8d\t\t%-20s\t\t%-10d\t\t%.2f\n",
                        sli.getItemId(), desc, sli.getQuantity(), sli.getAmount());
                totalSaleAmount += sli.getAmount();
            }
        }
        System.out.println(SEPARATOR);
        // Right-align "Total Sales"
        System.out.printf("%-70sTotal Sales: Rs. %.2f\n", "", totalSaleAmount);
        System.out.println(SEPARATOR);
        System.out.println("✅ Sale completed successfully.");
        System.out.println("Press any key to continue....");
        input.nextLine(); // Wait for user to press enter
    }

    /**
     * Calculates the total amount for a given sale ID.
     *
     * @param saleId The ID of the sale.
     * @return The total monetary amount of the sale.
     */
    private double calculateSaleTotal(int saleId) {
        double total = 0;
        for (SaleLineItem sli : saleLineItems) { // Retaining for-each loop as requested
            if (sli.getSaleId() == saleId) {
                total += sli.getAmount();
            }
        }
        return total;
    }


    private void cancelSale(int saleId) {
        // Return item quantities to stock for cancelled sale line items
        ArrayList<SaleLineItem> lineItemsToKeep = new ArrayList<>();
        for (SaleLineItem sli : saleLineItems) { // Retaining for-each loop as requested
            if (sli.getSaleId() == saleId) {
                Item foundItem = null;
                for (Item item : itemList) { // Retaining for-each loop as requested
                    if (item.getItemId() == sli.getItemId()) {
                        foundItem = item;
                        break;
                    }
                }
                if (foundItem != null) {
                    foundItem.setQuantity(foundItem.getQuantity() + sli.getQuantity());
                    // This change needs to be saved by the ItemController later.
                }
            } else {
                lineItemsToKeep.add(sli); // Collect items not associated with the cancelled sale
            }
        }
        saleLineItems = lineItemsToKeep; // Replace with filtered list
        saveSaleLineItemsToFile(); // Save the updated list of sale line items

        // Remove the sale itself
        Sale saleToRemove = null;
        for (Sale sale : salesList) { // Retaining for-each loop as requested
            if (sale.getSaleId() == saleId) {
                saleToRemove = sale;
                break;
            }
        }
        if (saleToRemove != null) {
            salesList.remove(saleToRemove);
        }
        saveSalesToFile(); // Save the updated list of sales
        System.out.println("✅ Sale cancelled successfully.");
    }

    /**
     * Processes a payment for a specific sale.
     *
     * @param input The Scanner object for user input.
     */
    public void makePayment(Scanner input) {
        System.out.print("Enter Sale ID for payment: ");
        int saleId = -1;
        while (true) {
            try {
                saleId = input.nextInt();
                input.nextLine(); // Consume newline
                break;
            } catch (java.util.InputMismatchException e) {
                System.out.println("Invalid input. Please enter a numeric Sale ID:");
                input.next(); // Consume the invalid input
            }
        }

        Sale saleToPay = null;
        for (Sale sale : salesList) { // Retaining for-each loop as requested
            if (sale.getSaleId() == saleId) {
                saleToPay = sale;
                break;
            }
        }

        if (saleToPay != null) {
            Customer customer = null;
            for (Customer c : customersList) { // Retaining for-each loop as requested
                if (c.getCustomerId() == saleToPay.getCustomerId()) {
                    customer = c;
                    break;
                }
            }

            double totalSaleAmount = calculateSaleTotal(saleId);
            // This requires a Receipt system to accurately get "Amount Paid"
            // For now, let's assume AmountPaid is based on what's already paid towards customer's amountPayable
            // Or if no Receipt system, assume 0 for initial amount paid for a specific sale.
            double currentAmountPaid = totalSaleAmount - customer.getAmountPayable(); // Simplistic, assumes amountPayable reduces
            if (currentAmountPaid < 0)
                currentAmountPaid = 0; // Don't let paid amount be negative if customer has credit

            // This is a placeholder. A proper receipt system would sum receipts for this saleId.
            // For now, let's represent `Amount Paid` as sum of `Receipt` amounts for this `SaleId` if a `Receipt` model existed.
            // Since we don't have a Receipt model/file yet, we'll simplify.
            // Let's assume customer.getAmountPayable() accurately reflects what's owed for THIS sale, which is a simplification.
            // A better way: store `amountPaidForThisSale` in `Sale` object.

            // For now, calculate remaining amount based on sale total and customer's *current* amount payable relevant to this sale
            // This is a simplification. The assignment implies tracking payments per sale.
            // Assuming `customer.getAmountPayable()` is the grand total of *all* outstanding amounts for that customer.
            // The assignment wants "Remaining Amount: 12,450" for *this specific sale*.
            // This would mean tracking per-sale payments, which requires a Receipt model/file.
            // Let's use `saleToPay.getAmountPaid()` if it existed, for now `amountPaid = 0;` and `remainingAmount = totalSaleAmount;`
            // and prompt for `Amount to be Paid` which reduces `customer.getAmountPayable()` and *potentially* marks sale as paid.

            double amountPaidOnThisSale = 0.0; // This should come from Receipts tied to this SaleId
            double remainingAmountOnSale = totalSaleAmount - amountPaidOnThisSale;

            System.out.println("Sale ID: " + saleId);
            System.out.println("Customer Name: " + (customer != null ? customer.getName() : "N/A"));
            System.out.println("Total Sales Amount: " + String.format("%.2f", totalSaleAmount));
            System.out.println("Amount Paid: " + String.format("%.2f", amountPaidOnThisSale)); // This needs real receipt data
            System.out.println("Remaining Amount: " + String.format("%.2f", remainingAmountOnSale));

            System.out.print("Amount to be Paid: ");
            double paymentAmount = -1;
            while (true) {
                try {
                    paymentAmount = input.nextDouble();
                    input.nextLine(); // Consume newline
                    if (paymentAmount > 0) break;
                    System.out.println("Payment amount must be positive. Please enter a valid amount:");
                } catch (java.util.InputMismatchException e) {
                    System.out.println("Invalid input. Please enter a numeric amount:");
                    input.next(); // Consume the invalid input
                }
            }


            if (paymentAmount > remainingAmountOnSale) {
                System.out.println("⚠️ Payment amount exceeds remaining balance for this sale. Paying full remaining amount: " + String.format("%.2f", remainingAmountOnSale));
                paymentAmount = remainingAmountOnSale;
            }

            // Update customer's overall amount payable
            if (customer != null) {
                customer.setAmountPayable(customer.getAmountPayable() - paymentAmount);
                // This change needs to be saved by the CustomerController later.
                System.out.println("✅ Customer's overall balance updated. New balance: " + String.format("%.2f", customer.getAmountPayable()));
            }

            // Update sale status if fully paid for this specific sale
            // This would require a field in Sale for `amountPaid` or a `Receipt` object.
            // For now, simplified check: if remaining on sale is zero after this payment.
            if (remainingAmountOnSale - paymentAmount <= 0.01) { // Small tolerance for double comparison
                saleToPay.setStatus("Paid"); // Mark the sale as paid
                System.out.println("✅ Sale ID: " + saleId + " is now fully paid.");
            } else {
                System.out.println("Payment processed. Remaining balance for Sale ID " + saleId + ": " + String.format("%.2f", (remainingAmountOnSale - paymentAmount)));
            }
            saveSalesToFile(); // Save updated sale status
        } else {
            System.out.println("❌ Sale ID not found.");
        }
    }

    /**
     * Saves the current salesList to the sales file.
     */
    public void saveSalesToFile() { // Changed to public so MainView can call it explicitly for saving
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_PATH_SALE))) {
            out.println(HEADER_SALE);
            out.println(SEPARATOR);
            for (Sale sale : salesList) { // Retaining for-each loop as requested
                // SaleID(16), CustomerID(16), SaleDate(20), Status(20)
                String formatted = String.format("%-16d%-16d%-20s%-20s",
                        sale.getSaleId(),
                        sale.getCustomerId(),
                        sale.getSaleDate(),
                        sale.getStatus());
                out.println(formatted);
            }
        } catch (IOException e) {
            System.err.println("Error saving sales to file: " + e.getMessage());
        }
    }

    /**
     * Reads sales data from the sales file.
     *
     * @return An ArrayList of Sale objects read from the file.
     */
    private ArrayList<Sale> readSalesFromFile() {
        ArrayList<Sale> sales = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_PATH_SALE))) {
            String line;
            reader.readLine(); // Skip HEADER_SALE
            reader.readLine(); // Skip SEPARATOR
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty() || line.trim().startsWith(SEPARATOR.substring(0, 5))) {
                    continue;
                }
                try {
                    // Adjust indices to match saveSalesToFile() format:
                    // SaleID(16), CustomerID(16), SaleDate(20), Status(20)
                    int saleId = Integer.parseInt(line.substring(0, 16).trim());
                    int customerId = Integer.parseInt(line.substring(16, 32).trim());
                    String date = line.substring(32, 52).trim();
                    String status = line.substring(52, 72).trim();
                    sales.add(new Sale(saleId, customerId, date, status));
                } catch (NumberFormatException | StringIndexOutOfBoundsException e) {
                    System.err.println("⚠️ Skipping malformed sale line: '" + line + "' - Error: " + e.getMessage());
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Sale file not found. A new one will be created upon saving.");
        } catch (IOException e) {
            System.err.println("Error reading sale file: " + e.getMessage());
        }
        return sales;
    }

    /**
     * Saves the current saleLineItems to the sale line item file.
     */
    public void saveSaleLineItemsToFile() { // Original name kept as SaveSalesLineToFile but changed to public
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_PATH_SALELINE))) {
            out.println(HEADER_SALELINE);
            out.println(SEPARATOR);
            for (SaleLineItem saleLineItem : saleLineItems) { // Retaining for-each loop as requested
                // LineNo(16), SaleID(16), ItemID(16), Quantity(16), Amount(16)
                // Corrected format specifier for amount from %-20s to %-16.2f and removed redundant quantity
                String formatted = String.format("%-16d%-16d%-16d%-16d%-16.2f",
                        saleLineItem.getLineNo(),
                        saleLineItem.getSaleId(),
                        saleLineItem.getItemId(),
                        saleLineItem.getQuantity(),
                        saleLineItem.getAmount() // Corrected to getAmount()
                );
                out.println(formatted);
            }
        } catch (IOException e) { // Changed to IOException as FileWriter can throw it
            System.err.println("Error saving sale line items to file: " + e.getMessage());
        }
    }

    /**
     * Reads sale line item data from the sale line item file.
     *
     * @return An ArrayList of SaleLineItem objects read from the file.
     */
    private ArrayList<SaleLineItem> readSaleLineItemsFromFile() { // Original name kept as readSaleLine but changed to full name
        ArrayList<SaleLineItem> saleLines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_PATH_SALELINE))) {
            String line;
            reader.readLine(); // Skip HEADER_SALELINE
            reader.readLine(); // Skip SEPARATOR
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty() || line.trim().startsWith(SEPARATOR.substring(0, 5))) {
                    continue;
                }
                try {
                    // Adjust substring indices to match saveSaleLineItemsToFile() format:
                    // LineNo(16), SaleID(16), ItemID(16), Quantity(16), Amount(16)
                    int lineNo = Integer.parseInt(line.substring(0, 16).trim());
                    int saleId = Integer.parseInt(line.substring(16, 32).trim());
                    int itemId = Integer.parseInt(line.substring(32, 48).trim());
                    int quantity = Integer.parseInt(line.substring(48, 64).trim());
                    double amount = Double.parseDouble(line.substring(64, 80).trim());

                    saleLines.add(new SaleLineItem(lineNo, saleId, itemId, quantity, amount));
                } catch (NumberFormatException | StringIndexOutOfBoundsException e) {
                    System.err.println("⚠️ Skipping malformed sale line item line: '" + line + "' - Error: " + e.getMessage());
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Sale line item file not found. A new one will be created upon saving.");
        } catch (IOException e) {
            System.err.println("Error reading sale line item file: " + e.getMessage());
        }
        return saleLines;
    }

    /**
     * Displays all sales with "active" status.
     */
    public void viewActiveSales() {
        System.out.println("\n--- Active Sales ---");
        System.out.println(HEADER_SALE);
        System.out.println(SEPARATOR);
        boolean found = false;
        for (Sale sale : salesList) { // Retaining for-each loop as requested
            if (sale.getStatus().equalsIgnoreCase("active")) {
                String formatted = String.format("%-16d%-16d%-20s%-20s",
                        sale.getSaleId(),
                        sale.getCustomerId(),
                        sale.getSaleDate(),
                        sale.getStatus());
                System.out.println(formatted);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No active sales found.");
        }
        System.out.println(SEPARATOR);
    }


    public void viewAllSales() {
        if (salesList.isEmpty()) {
            System.out.println("No sales to display.");
            return;
        }
        System.out.println("\n--- All Sales ---");
        System.out.println(HEADER_SALE);
        System.out.println(SEPARATOR);
        for (Sale sale : salesList) { // Retaining for-each loop as requested
            String formatted = String.format("%-16d%-16d%-20s%-20s",
                    sale.getSaleId(),
                    sale.getCustomerId(),
                    sale.getSaleDate(),
                    sale.getStatus());
            System.out.println(formatted);
        }
        System.out.println(SEPARATOR);
    }


    public void viewSaleDetails(Scanner input) {
        System.out.print("Enter Sale ID to view details: ");
        int saleId = -1;
        while (true) {
            try {
                saleId = input.nextInt();
                input.nextLine(); // Consume newline
                break;
            } catch (java.util.InputMismatchException e) {
                System.out.println("Invalid input. Please enter a numeric Sale ID:");
                input.next(); // Consume the invalid input
            }
        }

        Sale targetSale = null;
        for (Sale sale : salesList) {
            if (sale.getSaleId() == saleId) {
                targetSale = sale;
                break;
            }
        }

        if (targetSale == null) {
            System.out.println("Sale not found.");
            return;
        }

        System.out.println("\n--- Details for Sale ID: " + saleId + " ---");
        System.out.println(targetSale); // Prints basic sale info

        System.out.println("\n" + HEADER_SALELINE);
        System.out.println(SEPARATOR);
        boolean foundItems = false;
        for (SaleLineItem sli : saleLineItems) { // Retaining for-each loop as requested
            if (sli.getSaleId() == saleId) {
                String formatted = String.format("%-16d%-16d%-16d%-16d%-16.2f",
                        sli.getLineNo(),
                        sli.getSaleId(),
                        sli.getItemId(),
                        sli.getQuantity(),
                        sli.getAmount());
                System.out.println(formatted);
                foundItems = true;
            }
        }
        if (!foundItems) {
            System.out.println("No items found for this sale.");
        }
        System.out.println(SEPARATOR);
    }
}
