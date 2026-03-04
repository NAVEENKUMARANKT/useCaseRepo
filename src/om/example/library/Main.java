package om.example.library;

import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Library library = new Library();
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n===== LIBRARY MENU =====");
            System.out.println("1) Add Book");
            System.out.println("2) List Books");
            System.out.println("3) Borrow Book");
            System.out.println("4) Return Book");
            System.out.println("0) Exit");
            System.out.print("Choose: ");
            String choice = sc.nextLine();

            switch (choice) {
                case "1" -> {
                    System.out.print("Book title: ");
                    String title = sc.nextLine();
                    Book b = library.addBook(title);
                    System.out.println("Added: " + b);
                }
                case "2" -> {
                    List<Book> books = library.listBooks();
                    if (books.isEmpty()) System.out.println("(No books)");
                    else books.forEach(System.out::println);
                }
                case "3" -> {
                    System.out.print("Book ID to borrow: ");
                    int id = Integer.parseInt(sc.nextLine());
                    System.out.println(library.borrowBook(id)
                            ? "Book borrowed!"
                            : "Book not available.");
                }
                case "4" -> {
                    System.out.print("Book ID to return: ");
                    int id = Integer.parseInt(sc.nextLine());
                    System.out.println(library.returnBook(id)
                            ? "Book returned!"
                            : "Invalid book ID.");
                }
                case "0" -> {
                    System.out.println("Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }
}