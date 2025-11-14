package java_project;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.io.*;
import java.util.*;

public class useroutput {

    public static void main(String[] args) {
        try {
            initializeUserData();

            Scanner sc = new Scanner(System.in);

            long inputCard = 0;
            while (true) {
                System.out.print("Enter Your Card Number: ");
                try {
                    inputCard = sc.nextLong();
                    break;
                } catch (InputMismatchException e) {
                    System.out.println("Invalid input! Please enter digits only.");
                    sc.next();
                }
            }

            FileInputStream r = new FileInputStream("userdata.txt");
            DataInputStream d = new DataInputStream(r);

            boolean foundCard = false;
            boolean authenticated = false;

            String username = "";
            long an = 0, cn = 0, am = 0;
            int pi = 0;

            while (d.available() > 0) {
                username = d.readUTF();
                an = d.readLong();
                cn = d.readLong();
                pi = d.readInt();
                am = d.readLong();

                if (cn == inputCard) {
                    foundCard = true;

                    System.out.print("Enter Your PIN: ");
                    int inputPin = sc.nextInt();

                    if (inputPin == pi) {
                        authenticated = true;
                        break;
                    } else {
                        System.out.println("Incorrect PIN!");
                        logOutput("Failed login attempt for card " + inputCard + ": Incorrect PIN");
                        break;
                    }
                }
            }

            d.close();
            r.close();

            if (!foundCard) {
                System.out.println("Card Number not found!");
                logOutput("Failed login attempt: Card number " + inputCard + " not found");
                return;
            }

            if (!authenticated) {
                return;
            }

            System.out.println("....Welcome To SBI_ATM.....");
            System.out.println("User Name: " + username);
            System.out.println("Account Number: " + an);
            System.out.println("Card Number: " + cn);
            
            logOutput("Login successful for user '" + username + "' with card number " + cn);

            List<String> miniStatement = new ArrayList<>();
            DateTimeFormatter format = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

            while (true) {
                System.out.println("\n----- MENU -----");
                System.out.println("1. Check Balance");
                System.out.println("2. Deposit");
                System.out.println("3. Withdraw");
                System.out.println("4. Mini Statement");
                System.out.println("5. Exit");
                System.out.println("--------------------------");
                System.out.print("Enter your choice: ");

                int choice = sc.nextInt();

                switch (choice) {
                    case 1:
                        System.out.println("--------------------------");
                        System.out.println(" Current Balance: ₹" + am);
                        System.out.println("--------------------------");
                        logOutput("Balance checked for user '" + username + "': ₹" + am);
                        break;

                    case 2:
                        System.out.println("--------------------------");
                        System.out.print("Enter deposit amount: ");
                        long dep = sc.nextLong();
                        if (dep > 0) {
                            am += dep;
                            String time = LocalDateTime.now().format(format);
                            miniStatement.add("[" + time + "] Deposited ₹" + dep + " | Balance ₹" + am);
                            System.out.println(" Deposit successfuly. current balance:" +am);
                            logOutput("User '" + username + "' deposited ₹" + dep + ". New balance: ₹" + am);
                        } else {
                            System.out.println(" Invalid amount!");
                        }
                        System.out.println("--------------------------");
                        break;

                    case 3:
                        System.out.println("--------------------------");
                        System.out.print("Enter withdraw amount: ");
                        long wd = sc.nextLong();
                        if (wd > 0 && wd <= am) {
                            am -= wd;
                            String time = LocalDateTime.now().format(format);
                            miniStatement.add("[" + time + "] Withdrawn ₹" + wd + " | Balance ₹" + am);
                            System.out.println(" Withdraw successfully. current balance:"+am);
                            logOutput("User '" + username + "' withdrew ₹" + wd + ". New balance: ₹" + am);
                        } else {
                            System.out.println(" Insufficient balance or invalid amount!");
                        }
                        System.out.println("--------------------------");
                        break;

                    case 4:
                        System.out.println("--------------------------");
                        System.out.println("----- MINI STATEMENT -----");
                        if (miniStatement.isEmpty()) {
                            System.out.println("No transactions yet.");
                        } else {
                            for (String entry : miniStatement) {
                                System.out.println(entry);
                            }
                        }
                        System.out.println("--------------------------");
                        logOutput("Mini statement viewed by user '" + username + "'");
                        break;

                    case 5:
                        System.out.println("--------------------------");
                        System.out.println(" Saving updated balance...");
                        updateBalance(username, an, cn, pi, am);
                        System.out.println(" Thank you! Exiting...");
                        logOutput("User '" + username + "' exited. Final balance: ₹" + am);
                        return;

                    default:
                        System.out.println(" Invalid choice! Try again.");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void initializeUserData() {
        File file = new File("userdata.txt");
        if (file.exists()) return;

        try (FileOutputStream fos = new FileOutputStream(file);
             DataOutputStream dos = new DataOutputStream(fos)) {

            String[] usernames = {"prasanna", "Priya", "aakash"};
            long[] accountNums = {625625722L, 725625823L, 825625924L};
            long[] cardNums = {454534536L, 554534537L, 654534538L};
            int[] atmPins = {7258, 8321, 9472};
            long[] amounts = {10000L, 15000L, 12000L};

            for (int i = 0; i < usernames.length; i++) {
                dos.writeUTF(usernames[i]);
                dos.writeLong(accountNums[i]);
                dos.writeLong(cardNums[i]);
                dos.writeInt(atmPins[i]);
                dos.writeLong(amounts[i]);
            }

            System.out.println("User data initialized.");
        } catch (Exception e) {
            System.out.println("⚠ Error initializing user data: " + e.getMessage());
        }
    }

    private static void updateBalance(String username, long an, long cn, int pin, long updatedAmount) {
        try {
            FileInputStream fis = new FileInputStream("userdata.txt");
            DataInputStream dis = new DataInputStream(fis);

            List<User> users = new ArrayList<>();

            while (dis.available() > 0) {
                String uname = dis.readUTF();
                long accNum = dis.readLong();
                long cardNum = dis.readLong();
                int userPin = dis.readInt();
                long balance = dis.readLong();

                if (userPin == pin && cardNum == cn) {
                    balance = updatedAmount;
                }

                users.add(new User(uname, accNum, cardNum, userPin, balance));
            }

            dis.close();
            fis.close();

            DataOutputStream dos = new DataOutputStream(new FileOutputStream("userdata.txt"));

            for (User u : users) {
                dos.writeUTF(u.username);
                dos.writeLong(u.accountNum);
                dos.writeLong(u.cardNum);
                dos.writeInt(u.pin);
                dos.writeLong(u.balance);
            }

            dos.close();

        } catch (Exception e) {
            System.out.println("⚠ Error updating balance: " + e.getMessage());
        }
    }

    private static void logOutput(String message) {
        try (FileWriter fw = new FileWriter("transaction.txt", true);
             BufferedWriter bw = new BufferedWriter(fw);
             PrintWriter out = new PrintWriter(bw)) {

            String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
            out.println("[" + time + "] " + message);
        } catch (IOException e) {
            System.out.println("⚠ Error writing to transaction file: " + e.getMessage());
        }
    }

    static class User {
        String username;
        long accountNum, cardNum, balance;
        int pin;

        User(String username, long accountNum, long cardNum, int pin, long balance) {
            this.username = username;
            this.accountNum = accountNum;
            this.cardNum = cardNum;
            this.pin = pin;
            this.balance = balance;
        }
    }
}
