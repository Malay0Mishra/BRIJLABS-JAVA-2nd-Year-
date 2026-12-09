package library;

import java.io.IOException;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Main {
    private static final Scanner SCANNER = new Scanner(System.in);
    private static LibraryService library;

    public static void main(String[] args) {
        try {
            Path dataPath = Path.of("data");
            library = new LibraryService(dataPath);
            printHeader();
            runMenu();
        } catch (IOException ex) {
            System.out.println("Could not load library data: " + ex.getMessage());
        }
    }

    private static void printHeader() {
        System.out.println("\n========================================");
        System.out.println("       LIBRARY MANAGEMENT SYSTEM");
        System.out.println("========================================");
        System.out.println("Welcome! Manage books, students and loans.");
    }

    private static void runMenu() {
        while (true) {
            System.out.println("\n--------------- MAIN MENU ---------------");
            System.out.println("1. Add a book");
            System.out.println("2. Remove a book");
            System.out.println("3. Register a student");
            System.out.println("4. View all books");
            System.out.println("5. Search books");
            System.out.println("6. Issue a book");
            System.out.println("7. Return a book");
            System.out.println("8. View students");
            System.out.println("9. View issued books / loan history");
            System.out.println("0. Exit");
            int choice = readInt("Enter your choice: ");
            try {
                switch (choice) {
                    case 1 -> addBook();
                    case 2 -> removeBook();
                    case 3 -> registerStudent();
                    case 4 -> viewBooks();
                    case 5 -> searchBooks();
                    case 6 -> issueBook();
                    case 7 -> returnBook();
                    case 8 -> viewStudents();
                    case 9 -> viewLoans();
                    case 0 -> { System.out.println("Thank you for using the Library Management System!"); return; }
                    default -> System.out.println("Invalid choice. Please select 0-9.");
                }
            } catch (IllegalArgumentException | IllegalStateException ex) {
                System.out.println("Error: " + ex.getMessage());
            } catch (IOException ex) {
                System.out.println("Data could not be saved: " + ex.getMessage());
            }
        }
    }

    private static void addBook() throws IOException {
        System.out.println("\n--- Add Book ---");
        String id = readRequired("Book ID: ");
        String title = readRequired("Title: ");
        String author = readRequired("Author: ");
        String category = readRequired("Category: ");
        library.addBook(id, title, author, category);
        System.out.println("Book added successfully.");
    }

    private static void removeBook() throws IOException {
        String id = readRequired("Enter Book ID to remove: ");
        library.removeBook(id);
        System.out.println("Book removed successfully.");
    }

    private static void registerStudent() throws IOException {
        System.out.println("\n--- Register Student ---");
        String id = readRequired("Student ID: ");
        String name = readRequired("Student name: ");
        String email = readRequired("Email: ");
        library.registerStudent(id, name, email);
        System.out.println("Student registered successfully.");
    }

    private static void viewBooks() {
        System.out.println("\n--- Book Catalogue ---");
        if (library.getBooks().isEmpty()) { System.out.println("No books found."); return; }
        System.out.printf("%-12s %-25s %-20s %-16s %-12s%n", "BOOK ID", "TITLE", "AUTHOR", "CATEGORY", "STATUS");
        for (Book b : library.getBooks()) printBook(b);
    }

    private static void printBook(Book b) {
        System.out.printf("%-12s %-25s %-20s %-16s %-12s%n", b.getId(), clip(b.getTitle(), 24),
                clip(b.getAuthor(), 19), clip(b.getCategory(), 15), b.isAvailable() ? "Available" : "Issued");
    }

    private static void searchBooks() {
        String query = readRequired("Search by ID, title, author or category: ");
        List<Book> results = library.searchBooks(query);
        if (results.isEmpty()) { System.out.println("No matching books found."); return; }
        System.out.printf("%-12s %-25s %-20s %-16s %-12s%n", "BOOK ID", "TITLE", "AUTHOR", "CATEGORY", "STATUS");
        results.forEach(Main::printBook);
    }

    private static void issueBook() throws IOException {
        System.out.println("\n--- Issue Book ---");
        String bookId = readRequired("Book ID: ");
        String studentId = readRequired("Student ID: ");
        library.issueBook(bookId, studentId);
        System.out.println("Book issued successfully. Return within " + LibraryService.LOAN_DAYS + " days.");
    }

    private static void returnBook() throws IOException {
        String bookId = readRequired("Enter Book ID to return: ");
        double fine = library.returnBook(bookId);
        System.out.printf(Locale.US, "Book returned successfully. Fine due: Rs. %.2f%n", fine);
    }

    private static void viewStudents() {
        System.out.println("\n--- Registered Students ---");
        if (library.getStudents().isEmpty()) { System.out.println("No students registered."); return; }
        System.out.printf("%-12s %-25s %-30s%n", "STUDENT ID", "NAME", "EMAIL");
        for (Student s : library.getStudents())
            System.out.printf("%-12s %-25s %-30s%n", s.getId(), clip(s.getName(), 24), clip(s.getEmail(), 29));
    }

    private static void viewLoans() {
        System.out.println("\n--- Loan Records ---");
        if (library.getLoans().isEmpty()) { System.out.println("No loan records found."); return; }
        DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;
        System.out.printf("%-9s %-12s %-12s %-12s %-12s %-12s %-10s%n",
                "LOAN ID", "BOOK ID", "STUDENT ID", "ISSUED", "DUE", "RETURNED", "FINE");
        for (Loan l : library.getLoans()) {
            System.out.printf(Locale.US, "%-9s %-12s %-12s %-12s %-12s %-12s Rs.%-7.2f%n",
                    l.getId(), l.getBookId(), l.getStudentId(), l.getIssueDate().format(fmt),
                    l.getDueDate().format(fmt), l.getReturnDate() == null ? "Active" : l.getReturnDate().format(fmt),
                    library.calculateFine(l));
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = SCANNER.nextLine().trim();
            try { return Integer.parseInt(value); }
            catch (NumberFormatException ex) { System.out.println("Please enter a valid number."); }
        }
    }

    private static String readRequired(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = SCANNER.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("This field cannot be empty.");
        }
    }

    private static String clip(String value, int max) {
        if (value.length() <= max) return value;
        return value.substring(0, max - 1) + "…";
    }
}
