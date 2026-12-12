package library_odb;

import java.util.*;

public class Main {

    public static void main(String[] args) {

        // ---- CREATE ----
        DB.addMember(new Member("Ahmed Hassan", "ahmed@mail.com"));
        DB.addMember(new Member("Sara Ali", "sara@mail.com"));
        DB.addMember(new Member("Omar Khaled", "omar@mail.com"));

        DB.addBook(new Book("Clean Code", "Robert Martin", 2008));
        DB.addBook(new Book("Clean Architecture", "Robert Martin", 2017));
        DB.addBook(new Book("Effective Java", "Joshua Bloch", 2018));
        DB.addBook(new Book("Database System Concepts", "Silberschatz", 2019));

        List<Member> members = DB.getAllMembers();
        List<Book> books = DB.getAllBooks();

        DB.addLoan(new Loan(members.get(0), books.get(0), new Date(), 0));
        DB.addLoan(new Loan(members.get(0), books.get(2), new Date(), 0));
        DB.addLoan(new Loan(members.get(1), books.get(1), new Date(), 0));

        // ---- RETRIEVE ----
        System.out.println("=== All Members ===");
        for (Member m : DB.getAllMembers()) System.out.println(m);

        System.out.println("=== All Books ===");
        for (Book b : DB.getAllBooks()) System.out.println(b);

        System.out.println("=== All Loans ===");
        for (Loan l : DB.getAllLoans()) System.out.println(l);

        // ---- UPDATE ----
        DB.updateMember(members.get(1).getId(), "Sara Ali Mohamed", null);
        DB.updateBook(books.get(3).getId(), null, null, 2020);

        List<Loan> loans = DB.getAllLoans();
        DB.returnLoan(loans.get(0).getId(), 15.5);

        // ---- QUERIES ----
        System.out.println("=== Books by Robert Martin ===");
        for (Book b : DB.findBooksByAuthor("Robert Martin")) System.out.println(b);

        System.out.println("=== Loans of Ahmed Hassan ===");
        for (Loan l : DB.findLoansByMemberName("Ahmed Hassan")) System.out.println(l);

        System.out.println("=== Books published after 2015 ===");
        for (Book b : DB.findBooksPublishedAfter(2015)) System.out.println(b);

        System.out.println("=== Books never borrowed ===");
        for (Book b : DB.findNeverBorrowedBooks()) System.out.println(b);

        System.out.println("=== Active loans ===");
        for (Loan l : DB.findActiveLoans()) System.out.println(l);

        System.out.println("=== Aggregates ===");
        System.out.println("Number of books: " + DB.countBooks());
        System.out.println("Total fines: " + DB.totalFines());
        System.out.println("Average publication year: " + DB.averageBookYear());
        System.out.println("Oldest / newest book year: " + DB.oldestBookYear() + " / " + DB.newestBookYear());

        // ---- DELETE ----
        DB.deleteLoan(loans.get(2).getId());
        DB.deleteMember(members.get(2).getId());
        DB.deleteBook(books.get(3).getId());
        DB.deleteBook(9999); // non-existent id -> prints an error message
    }
}
