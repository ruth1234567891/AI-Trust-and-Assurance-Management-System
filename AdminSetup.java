
package com.aitams;

import java.util.Scanner;

public class AdminSetup {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("==================================");
        System.out.println("     AITAMS ADMINISTRATOR SETUP");
        System.out.println("==================================");

        System.out.print("Enter administrator's full name: ");
        String fullName = scanner.nextLine();

        System.out.print("Enter username: ");
        String username = scanner.nextLine();

        System.out.print("Enter password (minimum 8 characters): ");
        String password = scanner.nextLine();

        boolean created = UserService.createUser(
                fullName,
                username,
                password,
                "ADMIN"
        );

        if (created) {
            System.out.println("Administrator account is ready!");
        } else {
            System.out.println("Administrator account was not created.");
        }

        scanner.close();
    }
}
