import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

public class Admin {
    private static float money;

    public static void setMoney (float m) { money = m; }

    public static float getMoney () { return money; }

    public static boolean authenticateAdmin (Scanner scan) {
        String username = "SHADUL";
        String password = "#24115271";
        System.out.print("Enter admin username : ");
        String inputUsername = scan.nextLine();
        System.out.print("Enter admin password : ");
        String inputPassword = scan.nextLine();
        if (inputUsername.equals(username) && inputPassword.equals(password)) {
            System.out.println("Admin login successful.");
            return true;
        } else {
            System.out.println("Invalid admin credentials.");
            return false;
        }
    }

    public static void viewFreelancerList () {
        if (ServiceConnect.freelancers.isEmpty()) {
            System.out.println("No freelancers available.");
        } else {
            System.out.println("List of Freelancers :");
            for (Freelancer f : ServiceConnect.freelancers) {
                System.out.println("Username : " + f.getUsername());
                System.out.println("Name : " + f.getName());
                System.out.println("Country : " + f.getCountry());
                System.out.println("Rating : " + f.getRating());
                System.out.println("Email : " + f.getEmail());
                System.out.println("Order Count : " + f.getOrderCount());
                System.out.println("--------------------------------");
            }
        }
    }

    public static void viewBuyerList () {
        if (ServiceConnect.buyers.isEmpty()) {
            System.out.println("No buyers available.");
        } else {
            System.out.println("List of Buyers :");
            for (Buyer b : ServiceConnect.buyers) {
                System.out.println("Username : " + b.getUsername());
                System.out.println("Name : " + b.getName());
                System.out.println("Country : " + b.getCountry());
                System.out.println("Email : " + b.getEmail());
                System.out.println("Total Orders : " + b.getTotalOrder());
                System.out.println("--------------------------------");
            }
        }
    }

    public static void banUser (Scanner scan) {
        System.out.println("Choose user type to ban :");
        System.out.println("1. Freelancer");
        System.out.println("2. Buyer");
        System.out.print("Enter choice : ");
        String choice = scan.nextLine();
        switch (choice) {
            case "1":
                System.out.print("Enter Freelancer username to ban : ");
                String freelancerUsername = scan.nextLine();
                Freelancer freelancerToBan = null;
                for (Freelancer f : ServiceConnect.freelancers) {
                    if (f.getUsername().equals(freelancerUsername)) {
                        freelancerToBan = f;
                        break;
                    }
                }
                if (freelancerToBan != null) {
                    ServiceConnect.freelancers.remove(freelancerToBan);
                    System.out.println("Freelancer " + freelancerUsername + " has been banned.");
                } else {
                    System.out.println("Freelancer not found.");
                }
                break;
            case "2":
                System.out.print("Enter Buyer username to ban : ");
                String buyerUsername = scan.nextLine();
                Buyer buyerToBan = null;
                for (Buyer b : ServiceConnect.buyers) {
                    if (b.getUsername().equals(buyerUsername)) {
                        buyerToBan = b;
                        break;
                    }
                }
                if (buyerToBan != null) {
                    ServiceConnect.buyers.remove(buyerToBan);
                    System.out.println("Buyer " + buyerUsername + " has been banned.");
                } else {
                    System.out.println("Buyer not found.");
                }
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }

    public static void viewServiceList () {
        try (BufferedReader br = new BufferedReader(new FileReader("services.txt"))) {
            String line;
            boolean found = false;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",", 6);
                if (parts.length == 6) {
                    found = true;
                    System.out.println("Service Name : " + parts[1]);
                    System.out.println("Type : " + parts[2]);
                    System.out.println("Category : " + parts[3]);
                    System.out.println("Price : $" + parts[5]);
                    System.out.println("Description : " + parts[4]);
                    System.out.println("--------------------------------");
                }
            }
            if (!found) {
                System.out.println("No services found.");
            }
        } catch (FileNotFoundException e) {
            System.out.println("No services have been created yet.");
        } catch (IOException e) {
            System.out.println("Error reading services file.");
        }
    }

    public static void loadMoneyFromFile () {
        try (BufferedReader br = new BufferedReader(new FileReader("admin.txt"))) {
            String line = br.readLine();
            if (line != null) {
                money = Float.parseFloat(line.trim());
            } else {
                System.out.println("Admin file is empty. Money set to 0.");
                money = 0;
            }
        } catch (FileNotFoundException e) {
            System.out.println("Admin file not found. Money set to 0.");
            money = 0;
        } catch (IOException e) {
            System.out.println("Error reading admin file. Money set to 0.");
            money = 0;
        } catch (NumberFormatException e) {
            System.out.println("Invalid money value in admin file. Money set to 0.");
            money = 0;
        }
    }

    public static void saveMoneyToFile () {
        try (PrintWriter pw = new PrintWriter(new FileWriter("admin.txt"))) {
            pw.println(money);
        } catch (IOException e) {
            System.out.println("Error saving admin file.");
        }
    }
}