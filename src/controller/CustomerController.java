package controller;

import model.Customer;
import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;


public class CustomerController {
    private ArrayList<Customer> customersList;
    // Corrected file path and consistent naming as per assignment doc.
    private static final String FILE_PATH = "src/resources/customer.txt";
    // Updated HEADER to match assignment document's fields and approximate widths.
    private static final String HEADER = "CustomerID      Name            Address                 Phone           Email                   AmountPayable   SalesLimit";
    private static final String SEPARATOR = "------------------------------------------------------------------------------------------------------------------------------------------------";


    public CustomerController(ArrayList<Customer> customersList) {
        this.customersList = customersList;
        // Loading is explicitly called by MainView after controller instantiation.
    }


    public void loadCustomers() {
        customersList.clear(); // Clear existing data to prevent duplicates on reload
        customersList.addAll(readFile()); // Add all customers read from file
        //customersList=readFile();
    }

    public void addCustomer(Scanner input) {
        int customerId = getNextCustomerId();
        System.out.println("🆔 Generated Customer ID: " + customerId);

        System.out.print("Enter Name: ");
        String name = input.nextLine();

        System.out.print("Enter Address: ");
        String address = input.nextLine();

        System.out.print("Enter Phone: ");
        String phone = input.nextLine();

        System.out.print("Enter Email: ");
        String email = input.nextLine();

        // As per assignment payable amount will be zero.
        double amountPayable = 0.0;

        System.out.print("Enter Sales Limit: ");
        double salesLimit = -1;
        while (salesLimit < 0) { // Input validation
            try {
                salesLimit = input.nextDouble();
                if (salesLimit < 0) {
                    System.out.println("Sales limit cannot be negative. Please enter a non-negative value:");
                }
            } catch (java.util.InputMismatchException e) {
                System.out.println("Invalid input. Please enter a numeric value for sales limit:");
                input.next(); // Consume the invalid input
            } finally {
                input.nextLine(); // Consume newline
            }
        }

        // Confirmation
        System.out.println("\n📋 Confirm the entered information:");
        System.out.println("ID: " + customerId);
        System.out.println("Name: " + name);
        System.out.println("Address: " + address);
        System.out.println("Phone: " + phone);
        System.out.println("Email: " + email);
        System.out.println("Amount Payable: " + String.format("%.2f", amountPayable));
        System.out.println("Sales Limit: " + String.format("%.2f", salesLimit));

        System.out.print("Do you want to save this customer (yes/no)? ");
        String confirm = input.nextLine().trim();

        if (confirm.equalsIgnoreCase("yes")) {
            Customer newCustomer = new Customer(customerId, name, address, phone, email, amountPayable, salesLimit);
            customersList.add(newCustomer);
            saveCustomersToFile(); // Save the updated list to file
            System.out.println("✅ Customer added successfully");
        } else {
            System.out.println("❌ Operation cancelled.");
        }
    }


    public void removeCustomer(Scanner input) {
        if (customersList.isEmpty()) {
            System.out.println("⚠ The customer list is empty. Nothing to remove.");
            return;
        }
        System.out.print("Enter ID of the Customer you want to remove: ");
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

        Customer customerToRemove = null;
        for (Customer customer : customersList) {
            if (customer.getCustomerId() == customerId) {
                customerToRemove = customer;
                break;
            }
        }

        if (customerToRemove != null) {

            customersList.remove(customerToRemove);
            saveCustomersToFile(); // Save the updated list to file
            System.out.println("✅ Customer with ID " + customerId + " removed successfully");
        } else {
            System.out.println("❌ Customer with ID " + customerId + " does not exist");
        }
    }


    public void searchCustomer(Scanner input) {
        if (customersList.isEmpty()) {
            System.out.println("⚠ The customer list is empty. No customers to search.");
            return;
        }
        System.out.print("Enter customer ID to search: ");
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

        if (foundCustomer != null) {
            System.out.println("✅ Customer found:");
            printCustomerDetails(foundCustomer);
        } else {
            System.out.println("❌ Customer with ID " + customerId + " not found.");
        }
    }


    public void modifyCustomer(Scanner input) {
        if (customersList.isEmpty()) {
            System.out.println("⚠ The customer list is empty. No customers to modify.");
            return;
        }
        System.out.print("Enter customer ID to modify: ");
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

        Customer customerToModify = null;
        for (Customer customer : customersList) {
            if (customer.getCustomerId() == customerId) {
                customerToModify = customer;
                break;
            }
        }

        if (customerToModify == null) {
            System.out.println("❌ Customer with ID " + customerId + " not found.");
            return;
        }

        System.out.println("\nCurrent customer details:");
        printCustomerDetails(customerToModify);

        System.out.println("\nEnter new information (press Enter to keep current value):");

        System.out.print("New Name (" + customerToModify.getName() + "): ");
        String newName = input.nextLine();
        if (!newName.isEmpty()) {
            customerToModify.setName(newName);
        }

        System.out.print("New Address (" + customerToModify.getAddress() + "): ");
        String newAddress = input.nextLine();
        if (!newAddress.isEmpty()) {
            customerToModify.setAddress(newAddress);
        }

        System.out.print("New Phone (" + customerToModify.getPhone() + "): ");
        String newPhone = input.nextLine();
        if (!newPhone.isEmpty()) {
            customerToModify.setPhone(newPhone);
        }

        System.out.print("New Email (" + customerToModify.getEmail() + "): ");
        String newEmail = input.nextLine();
        if (!newEmail.isEmpty()) {
            customerToModify.setEmail(newEmail);
        }

        System.out.print("New Amount Payable (" + String.format("%.2f", customerToModify.getAmountPayable()) + "): ");
        String amountInput = input.nextLine();
        if (!amountInput.isEmpty()) {
            try {
                double newAmount = Double.parseDouble(amountInput);
                customerToModify.setAmountPayable(newAmount);
            } catch (NumberFormatException e) {
                System.out.println("Invalid amount payable format. Keeping current.");
            }
        }

        System.out.print("New Sales Limit (" + String.format("%.2f", customerToModify.getSalesLimit()) + "): ");
        String limitInput = input.nextLine();
        if (!limitInput.isEmpty()) {
            try {
                double newLimit = Double.parseDouble(limitInput);
                if (newLimit >= 0) { // Ensure sales limit is non-negative
                    customerToModify.setSalesLimit(newLimit);
                } else {
                    System.out.println("Sales limit cannot be negative. Keeping current.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid sales limit format. Keeping current.");
            }
        }

       saveCustomersToFile();
        System.out.println("✅ Customer updated successfully");
    }

    public void displayCustomers() {
        if (customersList.isEmpty()) {
            System.out.println("📭 Customer list is empty. Add some customers first.");
            return;
        }

        System.out.println("\n📋 Customer List:");
        System.out.println(HEADER);
        System.out.println(SEPARATOR);
        for (Customer customer : customersList) {
            // Ensure widths match HEADER for proper alignment.
            // CustomerID(16), Name(16), Address(24), Phone(16), Email(24), AmountPayable(16), SalesLimit(16)
            String formatted = String.format("%-16d%-16s%-24s%-16s%-24s%-16.2f%-16.2f",
                    customer.getCustomerId(),
                    customer.getName(),
                    customer.getAddress(),
                    customer.getPhone(),
                    customer.getEmail(),
                    customer.getAmountPayable(),
                    customer.getSalesLimit());
            System.out.println(formatted);
        }
        System.out.println(SEPARATOR);
    }

    /**
     * Prints the detailed information of a single customer.
     * @param customer The Customer object to print.
     */
    private void printCustomerDetails(Customer customer) {
        System.out.println("ID: " + customer.getCustomerId());
        System.out.println("Name: " + customer.getName());
        System.out.println("Address: " + customer.getAddress());
        System.out.println("Phone: " + customer.getPhone());
        System.out.println("Email: " + customer.getEmail());
        System.out.println("Amount Payable: " + String.format("%.2f", customer.getAmountPayable()));
        System.out.println("Sales Limit: " + String.format("%.2f", customer.getSalesLimit()));
        System.out.println("----------------------------------------");
    }

    public void saveCustomersToFile() {
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_PATH))) {
            out.println(HEADER);
            out.println(SEPARATOR);

            for (Customer customer : customersList) {

                // CustomerID(16), Name(16), Address(24), Phone(16), Email(24), AmountPayable(16), SalesLimit(16)
                String formatted = String.format("%-16d%-16s%-24s%-16s%-24s%-16.2f%-16.2f",
                        customer.getCustomerId(),
                        customer.getName(),
                        customer.getAddress(),
                        customer.getPhone(),
                        customer.getEmail(),
                        customer.getAmountPayable(),
                        customer.getSalesLimit());
                out.println(formatted);
            }
        } catch (IOException e) {
            System.err.println("❌ Error writing to customer file: " + e.getMessage());
        }
    }

    private int getNextCustomerId() {
        int maxId = 0;
        for (Customer customer : customersList) {
            if (customer.getCustomerId() > maxId) {
                maxId = customer.getCustomerId();
            }
        }
        return maxId + 1;
    }

    private ArrayList<Customer> readFile() {
        ArrayList<Customer> customers = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            // Skip header and separator lines
            br.readLine(); // HEADER
            br.readLine(); // SEPARATOR

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty() || line.trim().startsWith(SEPARATOR.substring(0, 5))) {
                    continue;
                }

                try {
                    // CustomerID(16), Name(16), Address(24), Phone(16), Email(24), AmountPayable(16), SalesLimit(16)
                    int id = Integer.parseInt(line.substring(0, 16).trim());
                    String name = line.substring(16, 32).trim();
                    String address = line.substring(32, 56).trim();
                    String phone = line.substring(56, 72).trim();
                    String email = line.substring(72, 96).trim();
                    double amountPayable = Double.parseDouble(line.substring(96, 112).trim());
                    double salesLimit = Double.parseDouble(line.substring(112, 128).trim()); // Read up to total width 128

                    customers.add(new Customer(id, name, address, phone, email, amountPayable, salesLimit));
                } catch (NumberFormatException | StringIndexOutOfBoundsException e) {
                    System.err.println("⚠️ Skipping malformed customer line: '" + line + "' - Error: " + e.getMessage());
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Customer file not found. A new one will be created upon saving.");
        } catch (IOException e) {
            System.err.println("❌ Error reading customer file: " + e.getMessage());
        }
        return customers;
    }
}