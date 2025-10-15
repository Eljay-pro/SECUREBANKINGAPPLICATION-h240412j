import java.io.*;
import java.util.*;

class BankApp {
    static Scanner scanner=new Scanner(System.in);
    static final String USERS_FILE ="users.txt";
    static final String ACCOUNT_FILE="accounts.txt";

    static String currentUser= null;

    void main(){
        userMenu();
        while (true){
            System.out.println("\n=== Secure Banking APP ===");
            System.out.println("1. Login");
            System.out.println("2. Register" );
            System.out.println("3. Exit");
            System.out.println("choose: ");
            int choice = Integer.parseInt(scanner.nextLine());

            if(choice == 1){
                if(login()){
                    System.out.println("welcome." +currentUser+"!");
                }
            } else if (choice ==2) {
                register();
            }else {
                System.out.println("Goodbye");
                break;
            }
        }
    }
    static boolean login(){
            System.out.print("username: ");
            String username = scanner.nextLine();

            System.out.print("Password: ");
            String password= scanner.nextLine();

            try(BufferedReader reader= new BufferedReader(new FileReader(USERS_FILE))){
                String line;
                while ((line=reader.readLine()) != null){
                    String[] parts= line.split(",");
                    if( parts.length == 2 && parts[0].equals(username) && parts[1].equals(password)){
                        currentUser= username;
                        System.out.println("login successful!");
                        return true;
                    }
                }
            }catch (IOException e){
                System.out.println("error reading users file.");
            }
            System.out.println("login failed. Try again.");
            return false;
    }
    static void register(){
        System.out.print("choose a username: ");
        String username = scanner.nextLine();

        System.out.print("choose a password: ");
        String password = scanner.nextLine();

        try(BufferedWriter writer = new BufferedWriter(new FileWriter(USERS_FILE,true) )){
            writer.write(username + "," + password);
            writer.newLine();
        }catch (IOException e){
            System.out.println("error writing to user file.");
            return;
        }
        try (BufferedWriter writer=new BufferedWriter(new FileWriter(ACCOUNT_FILE, true))){
            writer.write(username + ",0.0");
            writer.newLine();
        }catch (IOException e){
            System.out.println("error initializing account.");
        }
        System.out.println("Registration Successful. You can now login.");
    }
    void userMenu(){
        int choice;
        do {
            System.out.println("\n --- user menu ---");
            System.out.println("1. view balance");
            System.out.println("2. deposit");
            System.out.println("3. withdraw");
            System.out.println("4. logout");
            System.out.print("choose: ");
            choice = Integer.parseInt(scanner.nextLine());

            switch (choice){
                case 1 -> viewBalance();
                case 2 -> deposit();
                case 3 -> withdraw();
                case 4 -> System.out.print("logging out....");
                default -> System.out.println("invalid option");
            }
        } while (choice != 4);
    }
static double getBalance(String username){
        try(BufferedReader reader = new BufferedReader(new FileReader(ACCOUNT_FILE))){
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts =line.split(",");
                if(parts[0].equals(username)){
                    return Double.parseDouble(parts[1]);
                }
            }
        } catch (Exception e) {
            System.out.println("error reading account file");
        }
        return 0.0;
}
static void updateBalance(String username, double newBalance){
        File inputFile =new File(ACCOUNT_FILE);
        File tempFile=new File("temp.txt");

        try(BufferedReader reader =new BufferedReader(new FileReader(inputFile));
        BufferedWriter writer= new BufferedWriter(new FileWriter(tempFile))){
            String line;
            while ((line= reader.readLine()) != null ){
                String[]parts= line.split(",");
                if(parts[0].equals(username)){
                    writer.write(username+","+newBalance);
                }else {
                    writer.write(line);
                }
                writer.newLine();
            }
        }catch(IOException e){
            System.out.println("error updating balance.");
            return;
        }
        if(!inputFile.delete()){
            System.out.println("failed to delete file");
        }
    }
    static void viewBalance(){
        double balance= getBalance(currentUser);
        System.out.println("your balance is: $" +balance);
    }
    static void deposit(){
        System.out.print("enter amount to deposit: ");
        double amount = Double.parseDouble(scanner.nextLine());

        if(amount <= 0){
            System.out.println("Amount must be positive.");
            return;
        }
        double currentBalance = getBalance(currentUser);
        updateBalance(currentUser, currentBalance+ amount);
        System.out.println("Deposit successful.");
    }
    static void withdraw(){
        System.out.print("enter amount to withdraw:");
        double amount = Double.parseDouble(scanner.nextLine());
        double currentBalance = getBalance(currentUser);
        if(amount<= 0){
            System.out.println("amount must be positive.");
        } else if (amount > currentBalance){
            System.out.println("insufficient balance.");
        }else {
            updateBalance(currentUser,currentBalance - amount);
            System.out.println("withdrawal successful.");
        }
    }
}


