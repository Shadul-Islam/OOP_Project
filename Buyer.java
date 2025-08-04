import java.io.*;
import java.util.ArrayList;

public class Buyer {
    private String username;
    private String password;
    private String name;
    private String country;
    private String phone;
    private String email;
    private String payMethod;
    private String methodInfo;
    private double money;
    private int totalOrder;

    public Buyer () {
        money = 0;
        totalOrder = 0;
    }

    public void setUsername (String username) { this.username = username; }
    public void setPassword (String password) { this.password = password; }
    public void setName (String name) { this.name = name; }
    public void setCountry (String country) { this.country = country; }
    public void setPhone (String phone) { this.phone = phone; }
    public void setEmail (String email) { this.email = email; }
    public void setPayMethod (String payMethod) { this.payMethod = payMethod; }
    public void setMethodInfo (String methodInfo) { this.methodInfo = methodInfo; }
    public void setMoney (double money) { this.money = money; }
    public void setTotalOrder (int totalOrder) { this.totalOrder = totalOrder; }

    public String getUsername () { return username; }
    public String getPassword () { return password; }
    public String getName () { return name; }
    public String getCountry () { return country; }
    public String getPhone () { return phone; }
    public String getEmail () { return email; }
    public String getPayMethod () { return payMethod; }
    public String getMethodInfo () { return methodInfo; }
    public double getMoney () { return money; }
    public int getTotalOrder () { return totalOrder; }

    public void saveToFile () {
        try {
            FileWriter fw = new FileWriter("buyers.txt", true); // append mode
            BufferedWriter bw = new BufferedWriter(fw);
            PrintWriter pw = new PrintWriter(bw);
            pw.println(username + "," + password + "," + name + "," + country + "," + phone + "," +
                       email + "," + payMethod + "," + methodInfo + "," + money + "," + totalOrder);

            pw.close();
        } catch (IOException e) {
            System.out.println("Error saving buyer data.");
        }
    }

    public static ArrayList<Buyer> loadBuyers () {
        ArrayList<Buyer> buyers = new ArrayList<Buyer>();
        try {
            File file = new File("buyers.txt");
            if (!file.exists()) return buyers;
            BufferedReader br = new BufferedReader(new FileReader(file));
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 10) {
                    Buyer b = new Buyer();
                    b.username = parts[0];
                    b.password = parts[1];
                    b.name = parts[2];
                    b.country = parts[3];
                    b.phone = parts[4];
                    b.email = parts[5];
                    b.payMethod = parts[6];
                    b.methodInfo = parts[7];
                    b.money = Double.parseDouble(parts[8]);
                    b.totalOrder = Integer.parseInt(parts[9]);
                    buyers.add(b);
                }
            }
            br.close();
        } catch (IOException e) {
            System.out.println("Error loading buyer data.");
        }
        return buyers;
    }
}