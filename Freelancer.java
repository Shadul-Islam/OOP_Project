import java.io.*;
import java.util.*;

public class Freelancer {
    private String username;
    private String password;
    private String name;
    private String country;
    private String language;
    private String phone;
    private String email;
    private String payMethod;
    private String methodInfo;
    private double money;
    private float rating;
    private int orderCount;

    public Freelancer () {
        money = 0;
        rating = 0;
        orderCount = 0;
    }

    public void setUsername (String username) { this.username = username; }
    public void setPassword (String password) { this.password = password; }
    public void setName (String name) { this.name = name; }
    public void setCountry (String country) { this.country = country; }
    public void setLanguage (String language) { this.language = language; }
    public void setPhone (String phone) { this.phone = phone; }
    public void setEmail (String email) { this.email = email; }
    public void setPayMethod (String payMethod) { this.payMethod = payMethod; }
    public void setMethodInfo (String methodInfo) { this.methodInfo = methodInfo; }
    public void setMoney (double money) { this.money = money; }
    public void setRating (float rating) { this.rating = rating; }
    public void setOrderCount (int orderCount) { this.orderCount = orderCount; }

    public String getUsername () { return username; }
    public String getPassword () { return password; }
    public String getName () { return name; }
    public String getCountry () { return country; }
    public String getLanguage () { return language; }
    public String getPhone () { return phone; }
    public String getEmail () { return email; }
    public String getPayMethod () { return payMethod; }
    public String getMethodInfo () { return methodInfo; }
    public double getMoney () { return money; }
    public float getRating () { return rating; }
    public int getOrderCount () { return orderCount; }

    public void saveToFile () {
        try {
            FileWriter fw = new FileWriter("freelancers.txt", true);
            BufferedWriter bw = new BufferedWriter(fw);
            PrintWriter pw = new PrintWriter(bw);
            pw.println(username + "," + password + "," + name + "," + country + "," + language + "," +
                    phone + "," + email + "," + payMethod + "," + methodInfo + "," +
                    money + "," + rating + "," + orderCount);

            pw.close();
        } catch (IOException e) {
            System.out.println("Error saving freelancer data.");
        }
    }

    public static ArrayList<Freelancer> loadFreelancers () {
        ArrayList<Freelancer> freelancers = new ArrayList<Freelancer>();
        try {
            File file = new File("freelancers.txt");
            if (!file.exists()) return freelancers;
            BufferedReader br = new BufferedReader(new FileReader(file));
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 12) {
                    Freelancer f = new Freelancer();
                    f.username = parts[0];
                    f.password = parts[1];
                    f.name = parts[2];
                    f.country = parts[3];
                    f.language = parts[4];
                    f.phone = parts[5];
                    f.email = parts[6];
                    f.payMethod = parts[7];
                    f.methodInfo = parts[8];
                    f.money = Double.parseDouble(parts[9]);
                    f.rating = Float.parseFloat(parts[10]);
                    f.orderCount = Integer.parseInt(parts[11]);
                    freelancers.add(f);
                }
            }
            br.close();
        } catch (IOException e) {
            System.out.println("Error loading freelancer data.");
        }
        return freelancers;
    }
}