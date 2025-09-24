package views;

import dao.UserDAO;
import model.User;
import service.GenerateOTP;
import service.SendOTPService;
import service.UserService;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.sql.SQLException;
import java.util.InputMismatchException;
import java.util.Scanner;

public class Welcome {
    public void welcomeScreen() {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        int choice = 0;

        while(true) { // Loop add kiya taaki invalid input par dobara prompt kiya jaa sake
            System.out.println("welcome to the app");
            System.out.println("press 1 to login");
            System.out.println("press 2 to signup");
            System.out.println("press 3 to exit");

            try {
                String input = br.readLine();
                if (input == null || input.trim().isEmpty()) {
                    System.out.println("Invalid input! Please enter a number.");
                    continue; // Loop ke shuruat mein wapas jaao
                }
                choice = Integer.parseInt(input);
                break; // Valid input par loop se bahar niklo
            } catch (NumberFormatException ex) {
                System.out.println("Invalid input! Please enter a valid number (1, 2, or 3).");
            } catch (IOException ex) {
                ex.printStackTrace();
                break; // Fatal error par loop se bahar niklo
            }
        }

        switch (choice) {
            case 1 -> login();
            case 2 -> signUp();
            case 3 -> System.out.println("Exiting the application. Goodbye!");
            default -> System.out.println("Invalid choice! Please restart the application.");
        }
    }

    private void login() {
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter your email:");
        String email = sc.nextLine();
        try {
            if (UserDAO.isExists(email)) {
                String genOTP = GenerateOTP.getOTP();
                SendOTPService.sendOTP(email, genOTP);
                System.out.println("Enter the OTP");
                String otp = sc.nextLine();
                if (otp.equals(genOTP)) {
                    new UserView(email).home();
                } else {
                    System.out.println("Wrong OTP");
                }
            } else {
                System.out.println("User not found");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void signUp() {
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter name");
        String name = sc.nextLine();
        System.out.println("Enter email");
        String email = sc.nextLine();
        String genOTP = GenerateOTP.getOTP();
        SendOTPService.sendOTP(email, genOTP);
        System.out.println("Enter the OTP");
        String otp = sc.nextLine();
        if (otp.equals(genOTP)) {
            User user = new User(name, email);
            int response = UserService.saveUser(user);
            switch (response) {
                case 0 -> System.out.println("User registered successfully");
                case 1 -> System.out.println("User already exists");
            }
        } else {
            System.out.println("Wrong OTP");
        }
    }
}
