import java.util.*;
import java.io.*;

public class ServiceConnect {
    static ArrayList<Freelancer> freelancers = new ArrayList<>();
    static ArrayList<Buyer> buyers = new ArrayList<>();

    public static void clearScreen () {
        for (int i = 0; i < 50; i++) {
            System.out.println();
        }
    }

    public static void pause (Scanner scan) {
        System.out.println("\n\n\nPress Enter to continue...");
        scan.nextLine();
    }

    public static void menu () {
        clearScreen();
        System.out.println("\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\   ServiceConnect   ///////////////");
        System.out.println("///////////////     Main  Menu     \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\n\n\n");
        System.out.println("1. Log in\n");
        System.out.println("2. Sign up\n");
        System.out.println("3. Search\n");
        System.out.println("0. Exit\n\n\n");
        System.out.print("Enter your choice : ");
    }

    public static void loginMenu () {
        clearScreen();
        System.out.println("\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\   ServiceConnect   ///////////////");
        System.out.println("///////////////       Log In       \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\n\n\n");
        System.out.println("1. As Freelancer\n");
        System.out.println("2. As Buyer\n");
        System.out.println("3. As Admin\n");
        System.out.println("0. Back To Main Menu\n\n\n");
        System.out.print("Enter your choice : ");
    }

    public static void signinMenu () {
        clearScreen();
        System.out.println("\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\   ServiceConnect   ///////////////");
        System.out.println("///////////////      Sign  In      \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\n\n\n");
        System.out.println("1. As Freelancer\n");
        System.out.println("2. As Buyer\n");
        System.out.println("0. Back To Main Menu\n\n\n");
        System.out.print("Enter your choice : ");
    }

    public static void freelancerMenu (Freelancer f, Scanner scan) {
        while (true) {
            clearScreen();
            System.out.println("\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\   ServiceConnect   ///////////////");
            System.out.println("///////////////  Freelancer  Menu  \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\n\n\n");
            System.out.println("1. View Profile");
            System.out.println("2. Create Service Card");
            System.out.println("3. View Service Card");
            System.out.println("4. Pending Order");
            System.out.println("5. View Balance");
            System.out.println("6. Withdraw Money");
            System.out.println("7. Search Services");
            System.out.println("0. Logout\n\n\n");
            System.out.print("Enter your choice : ");
            String choice = scan.nextLine();
            switch (choice) {
                case "0":
                    System.out.println("Logging out...");
                    pause(scan);
                    return;
                case "1":
                    clearScreen();
                    System.out.println("\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\   ServiceConnect   ///////////////");
                    System.out.println("///////////////      Profile       \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\n\n\n");
                    showFreelancerProfile(f);
                    pause(scan);
                    break;
                case "2":
                    clearScreen();
                    System.out.println("\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\   ServiceConnect   ///////////////");
                    System.out.println("///////////////       Create       \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\n\n\n");
                    createServiceCard(f, scan);
                    pause(scan);
                    break;
                case "3":
                    clearScreen();
                    System.out.println("\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\   ServiceConnect   ///////////////");
                    System.out.println("///////////////      Services      \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\n\n\n");
                    System.out.println("Your service cards :\n");
                    Services.viewServiceCardsByAuthor(f.getUsername());
                    pause(scan);
                    break;
                case "4":
                    clearScreen();
                    System.out.println("\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\   ServiceConnect   ///////////////");
                    System.out.println("///////////////   Pending Orders   \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\n\n\n");
                    List<String> pendingLines = new ArrayList<>();
                    try (BufferedReader br = new BufferedReader(new FileReader("pending.txt"))) {
                        String line;
                        while ((line = br.readLine()) != null) {
                            pendingLines.add(line);
                        }
                    } catch (IOException e) {
                        System.out.println("Error reading pending orders.");
                    }
                    List<String> toConfirm = new ArrayList<>();
                    int index = 1;
                    for (String l : pendingLines) {
                        String[] parts = l.split(",", 4);
                        if (parts[1].equals(f.getUsername())) {
                            String priceStr = (parts.length >= 4) ? parts[3] : "0.0";
                            System.out.printf("%d. Buyer : %s | Service : %s | Price : $%s\n", index, parts[0], parts[2], priceStr);
                            toConfirm.add(l);
                            index++;
                        }
                    }
                    if (toConfirm.isEmpty()) {
                        System.out.println("No pending orders.");
                        pause(scan);
                        break;
                    }
                    System.out.print("Enter order number to confirm (0 to cancel) : ");
                    String input = scan.nextLine();
                    int sel = Integer.parseInt(input);
                    if (sel <= 0 || sel > toConfirm.size()) {
                        System.out.println("Cancelled.");
                        pause(scan);
                        break;
                    }
                    String selected = toConfirm.get(sel - 1);
                    String[] sParts = selected.split(",", 4);
                    String buyerU = sParts[0];
                    String freelancerU = sParts[1];
                    String serviceName = sParts[2];
                    String priceStr = (sParts.length >= 4) ? sParts[3] : "0.0";
                    pendingLines.remove(selected);
                    try (PrintWriter pw = new PrintWriter(new FileWriter("pending.txt"))) {
                        for (String l : pendingLines) {
                            pw.println(l);
                        }
                    } catch (IOException e) {
                        System.out.println("Error updating pending orders.");
                    }
                    try (PrintWriter pw = new PrintWriter(new FileWriter("confirm.txt", true))) {
                        pw.println(buyerU + "," + freelancerU + "," + serviceName + "," + priceStr + ",false");
                    } catch (IOException e) {
                        System.out.println("Error saving confirmed order.");
                    }
                    double price = Double.parseDouble(priceStr);
                    double freelancerShare = price * 0.8;
                    double adminShare = price * 0.2;
                    f.setMoney(f.getMoney() + freelancerShare);
                    f.setOrderCount(f.getOrderCount() + 1);
                    Admin.setMoney(Admin.getMoney() + (float)adminShare);
                    Admin.saveMoneyToFile();
                    saveFreelancersToFile();
                    System.out.println("Order confirmed and amount transferred.");
                    pause(scan);
                    break;
                case "5":
                    clearScreen();
                    System.out.println("\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\   ServiceConnect   ///////////////");
                    System.out.println("///////////////      Balance       \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\n\n\n");
                    System.out.printf("Your current balance is : $%.2f\n", f.getMoney());
                    pause(scan);
                    break;
                case "6":
                    clearScreen();
                    System.out.println("\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\   ServiceConnect   ///////////////");
                    System.out.println("///////////////   Withdraw Money   \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\n\n\n");
                    System.out.printf("Your current balance : $%.2f\n", f.getMoney());
                    System.out.print("Enter amount to withdraw : ");
                    String amtStr = scan.nextLine();
                    try {
                        double amt = Double.parseDouble(amtStr);
                        if (amt > 0 && amt <= f.getMoney()) {
                            f.setMoney(f.getMoney() - amt);
                            saveFreelancersToFile();
                            System.out.println("Withdrawal successful!");
                        } else {
                            System.out.println("Invalid amount.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid input.");
                    }
                    pause(scan);
                    break;
                case "7":
                    clearScreen();
                    System.out.println("\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\   ServiceConnect   ///////////////");
                    System.out.println("///////////////       Search       \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\n\n\n");
                    Services.searchServices(scan);
                    pause(scan);
                    break;
                default:
                    System.out.println("Invalid choice.");
                    pause(scan);
                    break;
            }
        }
    }

    public static void buyerMenu (Buyer b, Scanner scan) {
        while (true) {
            clearScreen();
            System.out.println("\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\   ServiceConnect   ///////////////");
            System.out.println("///////////////     Buyer Menu     \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\n\n\n");
            System.out.println("1. View Profile");
            System.out.println("2. View Balance");
            System.out.println("3. Add Money");
            System.out.println("4. Place Order");
            System.out.println("5. Give Rating");
            System.out.println("6. Search Services");
            System.out.println("0. Logout\n\n\n");
            System.out.print("Enter your choice : ");
            String choice = scan.nextLine();
            switch (choice) {
                case "0":
                    System.out.println("Logging out...");
                    pause(scan);
                    return;
                case "1":
                    clearScreen();
                    System.out.println("\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\   ServiceConnect   ///////////////");
                    System.out.println("///////////////      Profile       \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\n\n\n");
                    showBuyerProfile(b);
                    pause(scan);
                    break;
                case "2":
                    clearScreen();
                    System.out.println("\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\   ServiceConnect   ///////////////");
                    System.out.println("///////////////      Balance       \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\n\n\n");
                    System.out.printf("Your current balance is : $%.2f\n", b.getMoney());
                    pause(scan);
                    break;
                case "3":
                    clearScreen();
                    System.out.println("\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\   ServiceConnect   ///////////////");
                    System.out.println("///////////////     Add Money      \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\n\n\n");
                    System.out.print("Enter amount to add : ");
                    String amtStr = scan.nextLine();
                    try {
                        double amount = Double.parseDouble(amtStr);
                        if (amount > 0) {
                            b.setMoney(b.getMoney() + amount);
                            saveBuyersToFile();
                            System.out.println("Money added successfully!");
                        } else {
                            System.out.println("Amount must be positive.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid input.");
                    }
                    pause(scan);
                    break;
                case "4":
                    clearScreen();
                    System.out.println("\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\   ServiceConnect   ///////////////");
                    System.out.println("///////////////    Place  Order    \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\n\n\n");
                    Services.searchServices(scan);
                    System.out.print("Enter Service Name to order : ");
                    String serviceName = scan.nextLine().trim();
                    System.out.print("Enter Freelancer Username : ");
                    String freelancerUsername = scan.nextLine().trim();
                    double price = -1;
                    try (BufferedReader br = new BufferedReader(new FileReader("services.txt"))) {
                        String line;
                        while ((line = br.readLine()) != null) {
                            String[] parts = line.split(",", 6);
                            if (parts.length == 6 && parts[0].equals(freelancerUsername) && parts[1].equalsIgnoreCase(serviceName)) {
                                price = Double.parseDouble(parts[5]);
                                break;
                            }
                        }
                    } catch (IOException e) {
                        System.out.println("Error reading services.");
                    }
                    if (price == -1) {
                        System.out.println("Service not found.");
                    } else if (b.getMoney() < price) {
                        System.out.println("Insufficient balance.");
                    } else {
                        b.setMoney(b.getMoney() - price);
                        saveBuyersToFile();
                        try (PrintWriter pw = new PrintWriter(new FileWriter("pending.txt", true))) {
                            pw.println(b.getUsername() + "," + freelancerUsername + "," + serviceName + "," + price);
                        } catch (IOException e) {
                            System.out.println("Error saving order.");
                        }
                        System.out.println("Order placed successfully!");
                    }
                    pause(scan);
                    break;
                case "5":
                    clearScreen();
                    System.out.println("\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\   ServiceConnect   ///////////////");
                    System.out.println("///////////////    Give  Rating    \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\n\n\n");
                    System.out.print("Enter Freelancer Username to rate : ");
                    String freeUsername = scan.nextLine().trim();
                    List<String> confirmLines = new ArrayList<>();
                    boolean rated = false;
                    try (BufferedReader br = new BufferedReader(new FileReader("confirm.txt"))) {
                        String line;
                        while ((line = br.readLine()) != null) {
                            String[] parts = line.split(",");
                            if (parts.length < 5) {
                                confirmLines.add(line);
                                continue;
                            }
                            String buyerUsername = parts[0].trim();
                            String freeUser = parts[1].trim();
                            String ratedStatus = parts[4].trim();
                            if (buyerUsername.equals(b.getUsername()) && freeUser.equals(freeUsername) && ratedStatus.equals("false")) {
                                System.out.print("Enter rating (1.0 to 5.0) : ");
                                String ratingInput = scan.nextLine().trim();
                                float rate;
                                try {
                                    rate = Float.parseFloat(ratingInput);
                                    if (rate < 1.0f || rate > 5.0f) {
                                        System.out.println("Invalid rating. Must be between 1.0 and 5.0");
                                        confirmLines.add(line);
                                        continue;
                                    }
                                } catch (NumberFormatException e) {
                                    System.out.println("Invalid rating input.");
                                    confirmLines.add(line);
                                    continue;
                                }
                                boolean freelancerFound = false;
                                for (Freelancer fr : freelancers) {
                                    if (fr.getUsername().equals(freeUsername)) {
                                        float oldRating = fr.getRating();
                                        float newRating;
                                        if (oldRating == 0) {
                                            newRating = rate;
                                        } else {
                                            newRating = (oldRating + rate) / 2;
                                        }
                                        fr.setRating(newRating);
                                        saveFreelancersToFile();
                                        freelancerFound = true;
                                        rated = true;
                                        System.out.println("Rating saved!");
                                        break;
                                    }
                                }
                                if (!freelancerFound) {
                                    System.out.println("Freelancer not found.");
                                }
                                b.setTotalOrder(b.getTotalOrder() + 1);
                                saveBuyersToFile();
                                parts[4] = "true";
                                String updatedLine = String.join(",", parts);
                                confirmLines.add(updatedLine);
                            } else {
                                confirmLines.add(line);
                            }
                        }
                    } catch (IOException e) {
                        System.out.println("Error reading confirmed orders.");
                    }
                    try (PrintWriter pw = new PrintWriter(new FileWriter("confirm.txt"))) {
                        for (String l : confirmLines) {
                            pw.println(l);
                        }
                    } catch (IOException e) {
                        System.out.println("Error updating confirmed orders.");
                    }
                    if (!rated) {
                        System.out.println("No unrated order found for this freelancer under your account.");
                    }
                    pause(scan);
                    break;
                case "6":
                    clearScreen();
                    System.out.println("\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\   ServiceConnect   ///////////////");
                    System.out.println("///////////////       Search       \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\n\n\n");
                    Services.searchServices(scan);
                    pause(scan);
                    break;
                default:
                    System.out.println("Invalid choice.");
                    pause(scan);
                    break;
            }
        }
    }

    public static void adminMenu () {
        Scanner scan = new Scanner(System.in);
        while (true) {
            clearScreen();
            System.out.println("\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\   ServiceConnect   ///////////////");
            System.out.println("///////////////     Admin Menu     \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\n\n\n");
            System.out.println("1. View Freelancer List");
            System.out.println("2. View Buyer List");
            System.out.println("3. View Balance");
            System.out.println("4. Withdraw Money");
            System.out.println("5. Ban A User");
            System.out.println("6. Services List");
            System.out.println("0. Logout\n\n\n");
            System.out.print("Enter your choice : ");
            String choice = scan.nextLine();
            switch (choice) {
                case "1":
                    clearScreen();
                    System.out.println("\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\   ServiceConnect   ///////////////");
                    System.out.println("///////////////  Freelancer  List  \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\n\n\n");
                    Admin.viewFreelancerList();
                    pause(scan);
                    break;
                case "2":
                    clearScreen();
                    System.out.println("\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\   ServiceConnect   ///////////////");
                    System.out.println("///////////////     Buyer List     \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\n\n\n");
                    Admin.viewBuyerList();
                    pause(scan);
                    break;
                case "3":
                    clearScreen();
                    System.out.println("\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\   ServiceConnect   ///////////////");
                    System.out.println("///////////////    View Balance    \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\n\n\n");
                    System.out.printf("Admin Balance: $%.2f\n", Admin.getMoney());
                    pause(scan);
                    break;
                case "4":
                    clearScreen();
                    System.out.println("\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\   ServiceConnect   ///////////////");
                    System.out.println("///////////////   Withdraw Money   \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\n\n\n");
                    System.out.printf("Current Admin Balance : $%.2f\n", Admin.getMoney());
                    System.out.print("Enter amount to withdraw : ");
                    String amountStr = scan.nextLine();
                    try {
                        float amount = Float.parseFloat(amountStr);
                        if (amount <= 0) {
                            System.out.println("Invalid amount. Must be greater than zero.");
                        } else if (amount > Admin.getMoney()) {
                            System.out.println("Insufficient balance.");
                        } else {
                            Admin.setMoney(Admin.getMoney() - amount);
                            System.out.printf("Successfully withdrawn $%.2f\n", amount);
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid input.");
                    }
                    pause(scan);
                    break;
                case "5":
                    clearScreen();
                    System.out.println("\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\   ServiceConnect   ///////////////");
                    System.out.println("///////////////      Ban User      \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\n\n\n");
                    Admin.banUser(scan);
                    saveFreelancersToFile();
                    saveBuyersToFile();
                    pause(scan);
                    break;
                case "6":
                    clearScreen();
                    System.out.println("\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\   ServiceConnect   ///////////////");
                    System.out.println("///////////////   Services  List   \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\n\n\n");
                    Admin.viewServiceList();
                    pause(scan);
                    break;
                case "0":
                    System.out.println("Logging out...");
                    pause(scan);
                    return;
                default:
                    System.out.println("Invalid choice.");
                    pause(scan);
                    break;
            }
        }
    }

    public static void createServiceCard (Freelancer f, Scanner scan) {
        System.out.println("--- Create Service Card ---");
        Services service = Services.createServiceCard(f.getUsername(), scan);
        if (service.saveToFile()) {
            System.out.println("Service card created and saved successfully!");
        } else {
            System.out.println("Failed to save service card.");
        }
    }

    public static void signUpFreelancer (Scanner scan) {
        clearScreen();
        System.out.println("\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\   ServiceConnect   ///////////////");
        System.out.println("///////////////      Sign  Up      \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\n\n\n");
        Freelancer f = new Freelancer();
        System.out.print("Enter username : ");
        String username = scan.nextLine();
        for (Freelancer fr : freelancers) {
            if (fr.getUsername().equals(username)) {
                System.out.println("Username already taken. Try again.");
                return;
            }
        }
        f.setUsername(username);
        System.out.print("Enter password : ");
        f.setPassword(scan.nextLine());
        System.out.print("Enter name : ");
        f.setName(scan.nextLine());
        System.out.print("Enter country : ");
        f.setCountry(scan.nextLine());
        System.out.print("Enter language : ");
        f.setLanguage(scan.nextLine());
        System.out.print("Enter phone : ");
        f.setPhone(scan.nextLine());
        System.out.print("Enter email : ");
        f.setEmail(scan.nextLine());
        System.out.print("Enter payment method : ");
        f.setPayMethod(scan.nextLine());
        System.out.print("Enter payment method info : ");
        f.setMethodInfo(scan.nextLine());
        freelancers.add(f);
        saveFreelancersToFile();
        System.out.println("Freelancer signed up successfully!");
    }

    public static void signUpBuyer (Scanner scan) {
        clearScreen();
        System.out.println("\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\   ServiceConnect   ///////////////");
        System.out.println("///////////////      Sign  Up      \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\n\n\n");
        Buyer b = new Buyer();
        System.out.print("Enter username : ");
        String username = scan.nextLine();
        for (Buyer buyer : buyers) {
            if (buyer.getUsername().equals(username)) {
                System.out.println("Username already taken. Try again.");
                return;
            }
        }
        b.setUsername(username);
        System.out.print("Enter password : ");
        b.setPassword(scan.nextLine());
        System.out.print("Enter name : ");
        b.setName(scan.nextLine());
        System.out.print("Enter country : ");
        b.setCountry(scan.nextLine());
        System.out.print("Enter phone : ");
        b.setPhone(scan.nextLine());
        System.out.print("Enter email : ");
        b.setEmail(scan.nextLine());
        System.out.print("Enter payment method : ");
        b.setPayMethod(scan.nextLine());
        System.out.print("Enter payment method info : ");
        b.setMethodInfo(scan.nextLine());
        buyers.add(b);
        saveBuyersToFile();
        System.out.println("Buyer signed up successfully!");
    }

    public static Freelancer loginFreelancer (Scanner scan) {
        clearScreen();
        System.out.println("\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\   ServiceConnect   ///////////////");
        System.out.println("///////////////       Log In       \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\n\n\n");
        System.out.print("Enter username : ");
        String username = scan.nextLine();
        System.out.print("Enter password : ");
        String password = scan.nextLine();
        for (Freelancer f : freelancers) {
            if (f.getUsername().equals(username) && f.getPassword().equals(password)) {
                return f;
            }
        }
        return null;
    }

    public static Buyer loginBuyer (Scanner scan) {
        clearScreen();
        System.out.println("\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\   ServiceConnect   ///////////////");
        System.out.println("///////////////       Log In       \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\n\n\n");
        System.out.print("Enter username : ");
        String username = scan.nextLine();
        System.out.print("Enter password : ");
        String password = scan.nextLine();
        for (Buyer b : buyers) {
            if (b.getUsername().equals(username) && b.getPassword().equals(password)) {
                return b;
            }
        }
        return null;
    }

    public static void saveFreelancersToFile () {
        try (PrintWriter pw = new PrintWriter(new FileWriter("freelancers.txt"))) {
            for (Freelancer f : freelancers) {
                pw.println(f.getUsername() + "," + f.getPassword() + "," + f.getName() + "," + f.getCountry() + "," +
                        f.getLanguage() + "," + f.getPhone() + "," + f.getEmail() + "," + f.getPayMethod() + "," +
                        f.getMethodInfo() + "," + f.getMoney() + "," + f.getRating() + "," + f.getOrderCount());
            }
        } catch (IOException e) {
            System.out.println("Error saving freelancers file.");
        }
    }

    public static void saveBuyersToFile () {
        try (PrintWriter pw = new PrintWriter(new FileWriter("buyers.txt"))) {
            for (Buyer b : buyers) {
                pw.println(b.getUsername() + "," + b.getPassword() + "," + b.getName() + "," + b.getCountry() + "," +
                        b.getPhone() + "," + b.getEmail() + "," + b.getPayMethod() + "," + b.getMethodInfo() + "," +
                        b.getMoney() + "," + b.getTotalOrder());
            }
        } catch (IOException e) {
            System.out.println("Error saving buyers file.");
        }
    }

    public static void loadFreelancersFromFile () {
        freelancers.clear();
        try {
            File file = new File("freelancers.txt");
            if (!file.exists()) return;
            BufferedReader br = new BufferedReader(new FileReader(file));
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 12) {
                    Freelancer f = new Freelancer();
                    f.setUsername(parts[0]);
                    f.setPassword(parts[1]);
                    f.setName(parts[2]);
                    f.setCountry(parts[3]);
                    f.setLanguage(parts[4]);
                    f.setPhone(parts[5]);
                    f.setEmail(parts[6]);
                    f.setPayMethod(parts[7]);
                    f.setMethodInfo(parts[8]);
                    f.setMoney(Double.parseDouble(parts[9]));
                    f.setRating(Float.parseFloat(parts[10]));
                    f.setOrderCount(Integer.parseInt(parts[11]));
                    freelancers.add(f);
                }
            }
            br.close();
        } catch (IOException e) {
            System.out.println("Error loading freelancers file.");
        }
    }

    public static void loadBuyersFromFile () {
        buyers.clear();
        try {
            File file = new File("buyers.txt");
            if (!file.exists()) return;
            BufferedReader br = new BufferedReader(new FileReader(file));
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 10) {
                    Buyer b = new Buyer();
                    b.setUsername(parts[0]);
                    b.setPassword(parts[1]);
                    b.setName(parts[2]);
                    b.setCountry(parts[3]);
                    b.setPhone(parts[4]);
                    b.setEmail(parts[5]);
                    b.setPayMethod(parts[6]);
                    b.setMethodInfo(parts[7]);
                    b.setMoney(Double.parseDouble(parts[8]));
                    b.setTotalOrder(Integer.parseInt(parts[9]));
                    buyers.add(b);
                }
            }
            br.close();
        } catch (IOException e) {
            System.out.println("Error loading buyers file.");
        }
    }

    public static void showFreelancerProfile (Freelancer f) {
        System.out.println("Username : " + f.getUsername());
        System.out.println("Name : " + f.getName());
        System.out.println("Country : " + f.getCountry());
        System.out.println("Language : " + f.getLanguage());
        System.out.println("Phone : " + f.getPhone());
        System.out.println("Email : " + f.getEmail());
        System.out.println("Payment Method : " + f.getPayMethod());
        System.out.println("Payment Info : " + f.getMethodInfo());
        System.out.printf("Money : $%.2f\n", f.getMoney());
        System.out.printf("Rating : %.1f\n", f.getRating());
        System.out.println("Order Count : " + f.getOrderCount());
    }

    public static void showBuyerProfile (Buyer b) {
        System.out.println("Username : " + b.getUsername());
        System.out.println("Name : " + b.getName());
        System.out.println("Country : " + b.getCountry());
        System.out.println("Phone : " + b.getPhone());
        System.out.println("Email : " + b.getEmail());
        System.out.println("Payment Method : " + b.getPayMethod());
        System.out.println("Payment Info : " + b.getMethodInfo());
        System.out.printf("Money : $%.2f\n", b.getMoney());
        System.out.println("Total Orders : " + b.getTotalOrder());
    }

    public static void main (String[] args) {
        Scanner scan = new Scanner(System.in);
        loadFreelancersFromFile();
        loadBuyersFromFile();
        Admin.loadMoneyFromFile();
        while (true) {
            menu();
            String choice = scan.nextLine();
            switch (choice) {
                case "0":
                    System.out.println("Exiting...");
                    scan.close();
                    return;
                case "1":
                    loginMenu();
                    String loginChoice = scan.nextLine();
                    switch (loginChoice) {
                        case "1":
                            Freelancer f = loginFreelancer(scan);
                            if (f != null) {
                                System.out.println("Login successful! Welcome, " + f.getUsername());
                                pause(scan);
                                freelancerMenu(f, scan);
                            } else {
                                System.out.println("Invalid username or password.");
                                pause(scan);
                            }
                            break;
                        case "2":
                            Buyer b = loginBuyer(scan);
                            if (b != null) {
                                System.out.println("Login successful! Welcome, " + b.getUsername());
                                pause(scan);
                                buyerMenu(b, scan);
                            } else {
                                System.out.println("Invalid username or password.");
                                pause(scan);
                            }
                            break;
                        case "3":
                            clearScreen();
                            System.out.println("\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\   ServiceConnect   ///////////////");
                            System.out.println("///////////////       Log In       \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\n\n\n");
                            boolean logIn = Admin.authenticateAdmin(scan);
                            if (logIn) {
                                adminMenu();
                            }
                            break;
                        case "0":
                            break;
                        default:
                            System.out.println("Invalid choice.");
                            pause(scan);
                            break;
                    }
                    break;
                case "2":
                    signinMenu();
                    String signupChoice = scan.nextLine();
                    switch (signupChoice) {
                        case "1":
                            signUpFreelancer(scan);
                            pause(scan);
                            break;
                        case "2":
                            signUpBuyer(scan);
                            pause(scan);
                            break;
                        case "0":
                            break;
                        default:
                            System.out.println("Invalid choice.");
                            pause(scan);
                            break;
                    }
                    break;
                case "3":
                    Services.searchServices(scan);
                    pause(scan);
                    break;
                default:
                    System.out.println("Invalid choice.");
                    pause(scan);
                    break;
            }
        }
    }
}