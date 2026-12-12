package library_odb;

import java.util.*;
import javax.persistence.*;

// CRUD operations + Queries
public class DB {

    private static final String DB_PATH = "$objectdb/db/library.odb";

    // ---------------- Create ----------------

    public static void addMember(Member m) { persist(m); }

    public static void addBook(Book b) { persist(b); }

    public static void addLoan(Loan l) { persist(l); }

    private static void persist(Object o) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory(DB_PATH);
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(o);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
            emf.close();
        }
    }

    // ---------------- Retrieve (single objects) ----------------

    public static Member getMemberById(int id) { return find(Member.class, id); }

    public static Book getBookById(int id) { return find(Book.class, id); }

    public static Loan getLoanById(int id) { return find(Loan.class, id); }

    private static <T> T find(Class<T> type, int id) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory(DB_PATH);
        EntityManager em = emf.createEntityManager();
        T result = em.find(type, id);
        em.close();
        emf.close();
        return result;
    }

    // ---------------- Retrieve (lists with queries) ----------------

    public static List<Member> getAllMembers() {
        return runList("SELECT m FROM Member m", Member.class);
    }

    public static List<Book> getAllBooks() {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory(DB_PATH);
        EntityManager em = emf.createEntityManager();
        // Named query defined on Book
        List<Book> list = em.createNamedQuery("Book.findAll", Book.class).getResultList();
        em.close();
        emf.close();
        return list;
    }

    public static List<Loan> getAllLoans() {
        return runList("SELECT l FROM Loan l", Loan.class);
    }

    private static <T> List<T> runList(String jpql, Class<T> type) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory(DB_PATH);
        EntityManager em = emf.createEntityManager();
        List<T> list = em.createQuery(jpql, type).getResultList();
        em.close();
        emf.close();
        return list;
    }

    // ---------------- Update ----------------

    public static void updateMember(int id, String newName, String newEmail) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory(DB_PATH);
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Member m = em.find(Member.class, id);
            if (m != null) {
                if (newName != null) m.setName(newName);
                if (newEmail != null) m.setEmail(newEmail);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
            emf.close();
        }
    }

    public static void updateBook(int id, String newTitle, String newAuthor, Integer newYear) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory(DB_PATH);
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Book b = em.find(Book.class, id);
            if (b != null) {
                if (newTitle != null) b.setTitle(newTitle);
                if (newAuthor != null) b.setAuthor(newAuthor);
                if (newYear != null) b.setYear(newYear);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
            emf.close();
        }
    }

    // Mark a loan as returned and set the fine
    public static void returnLoan(int id, double fine) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory(DB_PATH);
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Loan l = em.find(Loan.class, id);
            if (l != null) {
                l.setReturned(true);
                l.setFine(fine);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
            emf.close();
        }
    }

    // ---------------- Delete ----------------

    public static void deleteMember(int id) { delete(Member.class, id, "Member"); }

    public static void deleteBook(int id) { delete(Book.class, id, "Book"); }

    public static void deleteLoan(int id) { delete(Loan.class, id, "Loan"); }

    private static <T> void delete(Class<T> type, int id, String label) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory(DB_PATH);
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            T o = em.find(type, id);
            if (o != null) {
                em.remove(o);
                System.out.printf("SUCCESS: %s with id : \"%d\" deleted successfully.%n", label, id);
            } else {
                System.out.printf("ERROR: There's no %s with id : \"%d\" in the database.%n", label, id);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
            emf.close();
        }
    }

    // ---------------- Queries ----------------

    // Parameterized query (named parameter :author)
    public static List<Book> findBooksByAuthor(String author) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory(DB_PATH);
        EntityManager em = emf.createEntityManager();
        List<Book> list = em.createNamedQuery("Book.findByAuthor", Book.class)
                .setParameter("author", author)
                .getResultList();
        em.close();
        emf.close();
        return list;
    }

    // Parameterized TypedQuery (named parameter :name) - navigates relationships
    public static List<Loan> findLoansByMemberName(String name) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory(DB_PATH);
        EntityManager em = emf.createEntityManager();
        TypedQuery<Loan> q = em.createQuery(
                "SELECT l FROM Loan l WHERE l.member.name = :name", Loan.class);
        List<Loan> list = q.setParameter("name", name).getResultList();
        em.close();
        emf.close();
        return list;
    }

    // Ordinal parameter (?1)
    public static List<Book> findBooksPublishedAfter(int year) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory(DB_PATH);
        EntityManager em = emf.createEntityManager();
        TypedQuery<Book> q = em.createQuery(
                "SELECT b FROM Book b WHERE b.year > ?1 ORDER BY b.year", Book.class);
        List<Book> list = q.setParameter(1, year).getResultList();
        em.close();
        emf.close();
        return list;
    }

    // Books that were never borrowed
    public static List<Book> findNeverBorrowedBooks() {
        return runList("SELECT b FROM Book b WHERE b.loans IS EMPTY", Book.class);
    }

    // Loans that are still active (not returned yet)
    public static List<Loan> findActiveLoans() {
        return runList("SELECT l FROM Loan l WHERE l.returned = false", Loan.class);
    }

    // Aggregate: COUNT
    public static long countBooks() {
        return runAggregate("SELECT COUNT(b) FROM Book b", Long.class);
    }

    // Aggregate: SUM
    public static double totalFines() {
        Double d = runAggregate("SELECT SUM(l.fine) FROM Loan l", Double.class);
        return d == null ? 0 : d;
    }

    // Aggregate: AVG
    public static double averageBookYear() {
        Double d = runAggregate("SELECT AVG(b.year) FROM Book b", Double.class);
        return d == null ? 0 : d;
    }

    // Aggregate: MIN / MAX
    public static int oldestBookYear() {
        return runAggregate("SELECT MIN(b.year) FROM Book b", Integer.class);
    }

    public static int newestBookYear() {
        return runAggregate("SELECT MAX(b.year) FROM Book b", Integer.class);
    }

    private static <T> T runAggregate(String jpql, Class<T> type) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory(DB_PATH);
        EntityManager em = emf.createEntityManager();
        T result = em.createQuery(jpql, type).getSingleResult();
        em.close();
        emf.close();
        return result;
    }

    // Untyped Query example (needs casting)
    public static void printMemberNamesUntyped() {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory(DB_PATH);
        EntityManager em = emf.createEntityManager();
        Query query = em.createQuery("SELECT m FROM Member m");
        List results = query.getResultList();
        for (Object result : results) {
            Member m = (Member) result; // Casting is needed here
            System.out.println(m.getName());
        }
        em.close();
        emf.close();
    }
}
