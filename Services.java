import java.util.*;
import java.io.*;

public class Services {
    private String name;
    private String type;
    private String category;
    private String description;
    private double price;
    private String author;

    public void setName (String name) {
        this.name = name;
    }

    public void setType (String type) {
        this.type = type;
    }

    public void setCategory (String category) {
        this.category = category;
    }

    public void setDescription (String description) {
        this.description = description;
    }

    public void setPrice (double price) {
        this.price = price;
    }

    public void setAuthor (String author) {
        this.author = author;
    }

    public String getName() {
        return name;
    }

    public String getType () {
        return type;
    }

    public String getCategory () {
        return category;
    }

    public String getDescription () {
        return description;
    }

    public double getPrice () {
        return price;
    }

    public String getAuthor () {
        return author;
    }

    public static Services createServiceCard (String author, Scanner scan) {
        Services s = new Services();
        s.setAuthor(author);
        System.out.print("Enter service name : ");
        s.setName(scan.nextLine().trim());
        String[] types = { "Web Development", "Digital Marketing", "Graphics Design" };
        String[][] categories = {
            { "Ecommerce Website Development", "EdTech Website Development", "Portfolio Website Development", "Blog Website Development", "News Website Development" },
            { "Meta Ads", "Google Ads", "Email Marketing", "Content Marketing", "SEO" },
            { "UI Design", "Logo Design", "Flyer & Poster Design", "Fashion Design", "Social Media Post Design" }
        };
        int typeChoice = -1;
        while (typeChoice < 1 || typeChoice > types.length) {
            System.out.println("\nSelect Service Type :");
            for (int i = 0; i < types.length; i++) {
                System.out.println((i + 1) + ". " + types[i]);
            }
            System.out.print("Enter choice (1-" + types.length + ") : ");
            try {
                typeChoice = Integer.parseInt(scan.nextLine());
                if (typeChoice < 1 || typeChoice > types.length) {
                    System.out.println("Invalid choice. Please try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
        s.setType(types[typeChoice - 1]);
        char catChoice = ' ';
        while (catChoice < 'a' || catChoice >= 'a' + categories[typeChoice - 1].length) {
            System.out.println("\nSelect Category :");
            for (int i = 0; i < categories[typeChoice - 1].length; i++) {
                System.out.println((char)('a' + i) + ". " + categories[typeChoice - 1][i]);
            }
            System.out.print("Enter choice (a-" + (char)('a' + categories[typeChoice - 1].length - 1) + ") : ");
            String input = scan.nextLine().toLowerCase();
            if (input.length() == 1) {
                catChoice = input.charAt(0);
                if (catChoice < 'a' || catChoice >= 'a' + categories[typeChoice - 1].length) {
                    System.out.println("Invalid choice. Please try again.");
                }
            } else {
                System.out.println("Invalid input. Please enter a single character.");
            }
        }
        int catIndex = catChoice - 'a';
        s.setCategory(categories[typeChoice - 1][catIndex]);
        String desc;
        while (true) {
            System.out.print("Enter short description (max 90 characters) : ");
            desc = scan.nextLine().trim();
            if (desc.length() <= 90) {
                s.setDescription(desc);
                break;
            } else {
                System.out.println("Description too long. Please limit to 90 characters.");
            }
        }
        double price = -1;
        while (price < 0) {
            System.out.print("Enter price (positive number) : ");
            try {
                price = Double.parseDouble(scan.nextLine());
                if (price < 0) {
                    System.out.println("Price cannot be negative. Try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
            }
        }
        s.setPrice(price);
        return s;
    }

    public static void viewServiceCardsByAuthor (String author) {
        try (BufferedReader br = new BufferedReader(new FileReader("services.txt"))) {
            String line;
            boolean found = false;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",", 6);
                if (parts.length == 6 && parts[0].equals(author)) {
                    found = true;
                    System.out.println("Service Name : " + parts[1]);
                    System.out.println("Type : " + parts[2]);
                    System.out.println("Category : " + parts[3]);
                    System.out.println("Description : " + parts[4]);
                    System.out.println("Price : $" + parts[5]);
                    System.out.println("---------------------------");
                }
            }
            if (!found) {
                System.out.println("You have not created any service cards yet.");
            }
        } catch (FileNotFoundException e) {
            System.out.println("No services have been created yet.");
        } catch (IOException e) {
            System.out.println("Error reading services file.");
        }
    }

    public static void searchServices (Scanner scan) {
        String[] types = { "Web Development", "Digital Marketing", "Graphics Design" };
        String[][] categories = {
            { "Ecommerce Website Development", "EdTech Website Development", "Portfolio Website Development", "Blog Website Development", "News Website Development" },
            { "Meta Ads", "Google Ads", "Email Marketing", "Content Marketing", "SEO" },
            { "UI Design", "Logo Design", "Flyer & Poster Design", "Fashion Design", "Social Media Post Design" }
        };
        System.out.println("Select Service Type :");
        for (int i = 0; i < types.length; i++) {
            System.out.println((i + 1) + ". " + types[i]);
        }
        System.out.print("Enter choice : ");
        int typeChoice;
        try {
            typeChoice = Integer.parseInt(scan.nextLine());
            if (typeChoice < 1 || typeChoice > types.length) {
                System.out.println("Invalid choice.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
            return;
        }
        System.out.println("Select Category :");
        for (int i = 0; i < categories[typeChoice - 1].length; i++) {
            System.out.println((char)('a' + i) + ". " + categories[typeChoice - 1][i]);
        }
        System.out.print("Enter choice (a-e) : ");
        String catInput = scan.nextLine().toLowerCase();
        if (catInput.length() != 1 || catInput.charAt(0) < 'a' || catInput.charAt(0) >= 'a' + categories[typeChoice - 1].length) {
            System.out.println("Invalid choice.");
            return;
        }
        int catIndex = catInput.charAt(0) - 'a';
        String selectedType = types[typeChoice - 1];
        String selectedCategory = categories[typeChoice - 1][catIndex];
        System.out.println("\nSearching for services in " + selectedType + " > " + selectedCategory + "...\n");
        try (BufferedReader br = new BufferedReader(new FileReader("services.txt"))) {
            String line;
            boolean found = false;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",", 6);
                if (parts.length == 6) {
                    String type = parts[2];
                    String category = parts[3];
                    if (type.equals(selectedType) && category.equals(selectedCategory)) {
                        found = true;
                        System.out.println("Service Name : " + parts[1]);
                        System.out.println("Author : " + parts[0]);
                        System.out.println("Description : " + parts[4]);
                        System.out.println("Price : $" + parts[5]);
                        String authorUsername = parts[0];
                        float rating = 0;
                        for (Freelancer fr : ServiceConnect.freelancers) {
                            if (fr.getUsername().equals(authorUsername)) {
                                rating = fr.getRating();
                                break;
                            }
                        }
                        System.out.printf("Freelancer Rating : %.2f\n", rating);
                        System.out.println("-------------------------");
                    }
                }
            }
            if (!found) {
                System.out.println("No services found matching your criteria.");
            }
        } catch (FileNotFoundException e) {
            System.out.println("No services have been created yet.");
        } catch (IOException e) {
            System.out.println("Error reading services file.");
        }
    }

    public boolean saveToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter("services.txt", true))) {
            pw.println(author + "," + name + "," + type + "," + category + "," + description.replace(",", ";") + "," + price);
            return true;
        } catch (IOException e) {
            System.out.println("Error saving service to file.");
            return false;
        }
    }
}