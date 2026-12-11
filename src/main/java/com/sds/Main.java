package com.sds;

import com.sds.model.*;
import com.sds.model.Package;
import com.sds.service.*;
import com.sds.util.*;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.UUID;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final AuthService authService = new AuthService();
    private static final CustomerService customerService = new CustomerService();
    private static final PackageService packageService = new PackageService();
    private static final RouteService routeService = new RouteService();
    private static final InventoryService inventoryService = new InventoryService(routeService);
    private static final DeliveryAgentService agentService = new DeliveryAgentService();
    private static final NotificationService notificationService = new NotificationService();
    private static final DispatchService dispatchService = new DispatchService(packageService, agentService,
            notificationService);
    private static final DashboardService dashboardService = new DashboardService();

    private static final LRUCache<Integer, Customer> customerCache = new LRUCache<>(100);

    public static void main(String[] args) {
        LoggerUtil.info("Application Started");
        System.out.println("===========================================");
        System.out.println("  Smart Route & Delivery Management System ");
        System.out.println("===========================================");

        boolean running = true;
        while (running) {
            System.out.println("\n1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            int choice = readInt("Select an option: ");
            if (choice == Integer.MIN_VALUE) {
                TaskExecutor.shutdown();
                break;
            }

            switch (choice) {
                case 1:
                    login();
                    break;
                case 2:
                    register();
                    break;
                case 3:
                    running = false;
                    TaskExecutor.shutdown();
                    System.out.println("Exiting System. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private static void register() {
        String username = readNonEmptyLine("Enter username: ");
        if (username.isEmpty()) return;
        String password = readNonEmptyLine("Enter password: ");
        if (password.isEmpty()) return;
        String email = readNonEmptyLine("Enter email: ");
        if (email.isEmpty()) return;
        User.Role role = readRole();

        if (authService.register(username, password, email, role)) {
            System.out.println("Registration successful!");
            LoggerUtil.info("New user registered: " + username);
        } else {
            System.out.println("Registration failed.");
        }
    }

    private static void login() {
        String username = readNonEmptyLine("Enter username: ");
        if (username.isEmpty()) return;
        String password = readNonEmptyLine("Enter password: ");
        if (password.isEmpty()) return;

        Optional<User> userOpt = authService.login(username, password);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            System.out.println("Login successful. Welcome " + user.getUsername() + "!");
            LoggerUtil.info("User logged in: " + username);

            if (user.getRole() == User.Role.ADMIN) {
                adminMenu();
            } else if (user.getRole() == User.Role.CUSTOMER) {
                customerMenu(user);
            } else if (user.getRole() == User.Role.AGENT) {
                agentMenu(user);
            } else {
                System.out.println("Menu for this role is under construction.");
            }
        }
    }

    private static void adminMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Admin Dashboard ---");
            System.out.println("1. View Revenue Report");
            System.out.println("2. Process Dispatch Queue");
            System.out.println("3. Logout");
            int choice = readInt("Select: ");
            if (choice == Integer.MIN_VALUE) {
                back = true;
                continue;
            }

            switch (choice) {
                case 1:
                    dashboardService.generateRevenueReport();
                    break;
                case 2:
                    dispatchService.processDispatch();
                    break;
                case 3:
                    back = true;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private static void agentMenu(User user) {
        Optional<DeliveryAgent> optAgent = agentService.getAgentByUserId(user.getUserId());
        DeliveryAgent agent;
        if (optAgent.isEmpty()) {
            System.out.println("Please complete your agent profile.");
            String name = readNonEmptyLine("Full Name: ");
            String phone = readNonEmptyLine("Phone: ");
            String vehicleType = readNonEmptyLine("Vehicle Type (e.g. Van, Bike): ");
            String licenseNumber = readNonEmptyLine("License Number: ");
            String city = readNonEmptyLine("City: ");

            agent = new DeliveryAgent(0, user.getUserId(), name, phone, user.getEmail(), vehicleType, licenseNumber,
                    city, "AVAILABLE", null);
            if (!agentService.addAgent(agent)) {
                System.out.println("Failed to create agent profile.");
                return;
            }

            optAgent = agentService.getAgentByUserId(user.getUserId());
            agent = optAgent.orElse(agent);
            System.out.println("Agent Profile created.");
        } else {
            agent = optAgent.get();
        }

        boolean back = false;
        while (!back) {
            System.out.println("\n--- Agent Menu ---");
            System.out.println("1. View My Assigned Packages");
            System.out.println("2. Mark Package as DELIVERED");
            System.out.println("3. Logout");
            int choice = readInt("Select: ");
            if (choice == Integer.MIN_VALUE) {
                back = true;
                continue;
            }

            switch (choice) {
                case 1:
                    List<Package> myPackages = packageService.getPackagesByAgentId(agent.getAgentId());
                    if (myPackages.isEmpty()) {
                        System.out.println("You have no packages assigned.");
                    } else {
                        System.out.println("\n--- Assigned Packages ---");
                        for (Package p : myPackages) {
                            System.out.println("ID: " + p.getPackageId() + " | Tracking: " + p.getTrackingId()
                                    + " | Destination: " + p.getDestinationCity() + " | Status: " + p.getStatus());
                        }
                    }
                    break;
                case 2:
                    int pkgId = readInt("Enter Package ID (the number, e.g. 1) to mark as DELIVERED: ");
                    Optional<Package> optPkg = packageService.getPackage(pkgId);

                    if (optPkg.isPresent()) {
                        Package pkg = optPkg.get();
                        if (pkg.getAgentId() != null && pkg.getAgentId() == agent.getAgentId()) {
                            if (!"DELIVERED".equals(pkg.getStatus())) {
                                pkg.setStatus("DELIVERED");
                                if (packageService.updatePackage(pkg)) {
                                    System.out.println("Package " + pkg.getTrackingId()
                                            + " successfully marked as DELIVERED.");
                                    agent.setStatus("AVAILABLE");
                                    agentService.updateAgent(agent);
                                } else {
                                    System.out.println("Failed to update package status.");
                                }
                            } else {
                                System.out.println("Package is already DELIVERED.");
                            }
                        } else {
                            System.out.println("This package is not assigned to you.");
                        }
                    } else {
                        System.out.println("Package not found.");
                    }
                    break;
                case 3:
                    back = true;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private static void customerMenu(User user) {
        Optional<Customer> optCustomer = customerService.getCustomerByUserId(user.getUserId());
        Customer customer;
        if (optCustomer.isEmpty()) {
            System.out.println("Please complete your profile.");
            String name = readNonEmptyLine("Full Name: ");
            String phone = readNonEmptyLine("Phone: ");
            String address = readNonEmptyLine("Address: ");
            String city = readNonEmptyLine("City: ");
            String pincode = readNonEmptyLine("Pincode: ");

            customer = new Customer(0, user.getUserId(), name, phone, user.getEmail(), address, city, pincode, null);
            if (!customerService.addCustomer(customer)) {
                System.out.println("Failed to create customer profile.");
                return;
            }
            System.out.println("Profile created.");
        } else {
            customer = optCustomer.get();
        }

        customerCache.put(customer.getCustomerId(), customer);

        boolean back = false;
        while (!back) {
            System.out.println("\n--- Customer Menu ---");
            System.out.println("1. Send a Package");
            System.out.println("2. View My Profile");
            System.out.println("3. Logout");
            int choice = readInt("Select: ");
            if (choice == Integer.MIN_VALUE) {
                back = true;
                continue;
            }

            switch (choice) {
                case 1:
                    sendPackage(customer);
                    break;
                case 2:
                    Customer cached = customerCache.get(customer.getCustomerId());
                    if (cached == null) {
                        cached = customerService.getCustomer(customer.getCustomerId()).orElse(customer);
                        customerCache.put(cached.getCustomerId(), cached);
                    }
                    System.out.println(cached);
                    break;
                case 3:
                    back = true;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private static void sendPackage(Customer customer) {
        String description = readNonEmptyLine("Description: ");
        if (description.isEmpty()) return;
        String toCity = readNonEmptyLine("Receiver City: ");
        if (toCity.isEmpty()) return;
        double weight = readPositiveDouble("Weight (kg): ");
        if (weight <= 0) return;

        Package pkg = new Package();
        pkg.setTrackingId("TRK" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        pkg.setCustomerId(customer.getCustomerId());
        pkg.setDescription(description);
        pkg.setSourceCity(customer.getCity());
        pkg.setDestinationCity(toCity);
        pkg.setWeight(weight);
        pkg.setStatus("PENDING");

        if (routeService.cityExists(customer.getCity()) && routeService.cityExists(toCity)) {
            RouteService.RouteResult route = routeService.findShortestPathDijkstra(customer.getCity(), toCity);
            if (route != null) {
                CostCalculatorService costService = new CostCalculatorService();
                double cost = costService.calculateDeliveryCost(route.totalDistance, weight, null, null);
                pkg.setDeliveryCost(cost);
                System.out.println("Calculated Cost: Rs." + cost + " (Distance: " + route.totalDistance + " km)");
            } else {
                System.out.println("No route found between cities. Defaulting cost.");
                pkg.setDeliveryCost(500.0);
            }
        } else {
            pkg.setDeliveryCost(500.0);
        }

        if (packageService.addPackage(pkg)) {
            System.out.println("Package added successfully! Tracking ID: " + pkg.getTrackingId());

            TaskExecutor.submitTask(() -> FileHandler.generateInvoice(pkg));

            Warehouse bestWarehouse = inventoryService.allocateBestWarehouse(pkg);
            if (bestWarehouse != null) {
                inventoryService.storePackageInWarehouse(bestWarehouse, pkg, "A1", "Outbound");
                System.out.println("Allocated to Warehouse: " + bestWarehouse.getWarehouseName());
            }

            dispatchService.addToDispatchQueue(pkg);
        } else {
            System.out.println("Failed to add package.");
        }
    }

    private static String readNonEmptyLine(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return "";
            }
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return Integer.MIN_VALUE;
            }
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please enter a valid integer.");
            }
        }
    }

    private static double readPositiveDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return -1;
            }
            String input = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(input);
                if (value > 0) {
                    return value;
                }
                System.out.println("Value must be greater than zero.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please enter a valid decimal value.");
            }
        }
    }

    private static User.Role readRole() {
        while (true) {
            System.out.print("Role (ADMIN, CUSTOMER, AGENT, EMPLOYEE): ");
            if (!scanner.hasNextLine()) {
                return User.Role.CUSTOMER;
            }
            String input = scanner.nextLine().trim().toUpperCase();
            try {
                return User.Role.valueOf(input);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid role. Choose ADMIN, CUSTOMER, AGENT, or EMPLOYEE.");
            }
        }
    }
}
