package Bank;
// updated from GitHub
import java.sql.*;
import java.util.*;
import java.security.MessageDigest;

  // MODEL CLASS

class User {
    private int accNo;
    private String name;
    private String pinHash;
    private double balance;

    public User(int accNo, String name, String pinHash, double balance) {
        this.accNo = accNo;
        this.name = name;
        this.pinHash = pinHash;
        this.balance = balance;
    }

    public int getAccNo() { return accNo; }
    public String getName() { return name; }
    public String getPinHash() { return pinHash; }
    public double getBalance() { return balance; }
}


  // DB UTILL 
class DBUtil {

    static final String URL =
            "jdbc:mysql://localhost:3306/bank_backend";

    static final String USER = "root";
    static final String PASSWORD = "Hari@8328";

    public static Connection getConnection() throws Exception {
    	Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}

  // DAO INTERFACE

interface UserDAO {

    void createAccount(String name, String pin, double bal);

    User login(int accNo, String pin);

    void deposit(int accNo, double amt);

    void withdraw(int accNo, double amt);

    void transfer(int from, int to, double amt);

    void changePin(int accNo, String newPin);
}


 //  DAO IMPLEMENTATION 
class UserDAOImpl implements UserDAO {

    /* ----- PIN HASHING ----- */
    private String hashPin(String pin) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] arr = md.digest(pin.getBytes());

            StringBuilder sb = new StringBuilder();
            for (byte b : arr) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* ----- CREATE ACCOUNT ----- */
    public void createAccount(String name, String pin, double bal) {

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(
                             "INSERT INTO users(name,pin,balance) VALUES(?,?,?)")) {

            ps.setString(1, name);
            ps.setString(2, hashPin(pin));
            ps.setDouble(3, bal);

            ps.executeUpdate();
            System.out.println("✅ Account Created");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* ----- LOGIN ----- */
    public User login(int accNo, String pin) {

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(
                             "SELECT * FROM users WHERE acc_no=? AND pin=?")) {

            ps.setInt(1, accNo);
            ps.setString(2, hashPin(pin));

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new User(
                        rs.getInt("acc_no"),
                        rs.getString("name"),
                        rs.getString("pin"),
                        rs.getDouble("balance"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    /* ----- DEPOSIT ----- */
    public void deposit(int accNo, double amt) {

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(
                             "UPDATE users SET balance = balance + ? WHERE acc_no=?")) {

            ps.setDouble(1, amt);
            ps.setInt(2, accNo);
            ps.executeUpdate();

            System.out.println("💰 Deposited Successfully");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* ----- WITHDRAW WITH CHECK ----- */
    public void withdraw(int accNo, double amt) {

        try (Connection con = DBUtil.getConnection()) {

            PreparedStatement check =
                    con.prepareStatement(
                            "SELECT balance FROM users WHERE acc_no=?");

            check.setInt(1, accNo);

            ResultSet rs = check.executeQuery();

            if (rs.next()) {

                double bal = rs.getDouble(1);

                if (bal < amt) {
                    System.out.println("❌ Insufficient Balance");
                    return;
                }

                PreparedStatement ps =
                        con.prepareStatement(
                                "UPDATE users SET balance = balance - ? WHERE acc_no=?");

                ps.setDouble(1, amt);
                ps.setInt(2, accNo);
                ps.executeUpdate();

                System.out.println("💸 Withdraw Successful");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* ----- TRANSFER WITH TRANSACTION ----- */
    public void transfer(int from, int to, double amt) {

        try (Connection con = DBUtil.getConnection()) {

            con.setAutoCommit(false);

            PreparedStatement balCheck =
                    con.prepareStatement(
                            "SELECT balance FROM users WHERE acc_no=?");

            balCheck.setInt(1, from);

            ResultSet rs = balCheck.executeQuery();

            if (!rs.next() || rs.getDouble(1) < amt) {
                System.out.println("❌ Insufficient Balance");
                con.rollback();
                return;
            }

            PreparedStatement debit =
                    con.prepareStatement(
                            "UPDATE users SET balance = balance - ? WHERE acc_no=?");

            PreparedStatement credit =
                    con.prepareStatement(
                            "UPDATE users SET balance = balance + ? WHERE acc_no=?");

            debit.setDouble(1, amt);
            debit.setInt(2, from);

            credit.setDouble(1, amt);
            credit.setInt(2, to);

            debit.executeUpdate();
            credit.executeUpdate();

            con.commit();
            System.out.println("💸 Transfer Successful");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* ----- CHANGE PIN ----- */
    public void changePin(int accNo, String newPin) {
	if (newPin.length() < 4) {
    System.out.println("❌ PIN must be at least 4 digits");
    return;
}

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(
                             "UPDATE users SET pin=? WHERE acc_no=?")) {

            ps.setString(1, hashPin(newPin));
            ps.setInt(2, accNo);

            ps.executeUpdate();
            System.out.println("🔐 PIN Updated");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

 //  MAIN APPLICATION
public class BankApp {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        UserDAO dao = new UserDAOImpl();

        while (true) {

<<<<<<< HEAD
     System.out.println("\n===== MASTER VERSION =====");
=======
     System.out.println("\n===== HARI BANK =====");
>>>>>>> conflict-test
            System.out.println("1.Create Account");
            System.out.println("2.Login");
            System.out.println("3.Exit");

            int ch = sc.nextInt();

            switch (ch) {

                case 1:
                    System.out.print("Name: ");
                    sc.nextLine();
                    String name = sc.nextLine();

                    System.out.print("PIN: ");
                    String pin = sc.next();

                    System.out.print("Initial Balance: ");
                    double bal = sc.nextDouble();

                    dao.createAccount(name, pin, bal);
                    break;

                case 2:
                    System.out.print("Acc No: ");
                    int acc = sc.nextInt();

                    System.out.print("PIN: ");
                    String p = sc.next();

                    User u = dao.login(acc, p);

                    if (u == null) {
                        System.out.println("❌ Invalid Login");
                        break;
                    }

                    System.out.println("✅ Welcome " + u.getName());

                    /* ---- LOGIN SESSION LOOP ---- */
                    while (true) {

                        System.out.println("\n1.Deposit");
                        System.out.println("2.Withdraw");
                        System.out.println("3.Transfer");
                        System.out.println("4.Change PIN");
                        System.out.println("5.Logout");

                        int op = sc.nextInt();

                        if (op == 5) break;

                        switch (op) {

                            case 1:
                                System.out.print("Amount: ");
                                dao.deposit(acc, sc.nextDouble());
                                break;

                            case 2:
                                System.out.print("Amount: ");
                                dao.withdraw(acc, sc.nextDouble());
                                break;

                            case 3:
                                System.out.print("To Acc: ");
                                int to = sc.nextInt();

                                System.out.print("Amount: ");
                                dao.transfer(acc, to, sc.nextDouble());
                                break;

                            case 4:
                                System.out.print("New PIN: ");
                                dao.changePin(acc, sc.next());
                                break;
                        }
                    }
                    break;

                case 3:
                    System.exit(0);
            }
        }
    }
}

