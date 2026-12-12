package library_odb;

import java.util.Date;
import javax.persistence.*;

@Entity
public class Loan {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int id;

    @ManyToOne
    @JoinColumn(name = "member", nullable = false)
    private Member member;

    @ManyToOne
    @JoinColumn(name = "book", nullable = false)
    private Book book;

    @Temporal(TemporalType.DATE)
    private Date loanDate;
    private boolean returned;
    private double fine;

    public Loan() {
    }

    public Loan(Member member, Book book, Date loanDate, double fine) {
        this.member = member;
        this.book = book;
        this.loanDate = loanDate;
        this.fine = fine;
        this.returned = false;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Member getMember() { return member; }
    public void setMember(Member member) { this.member = member; }

    public Book getBook() { return book; }
    public void setBook(Book book) { this.book = book; }

    public Date getLoanDate() { return loanDate; }
    public void setLoanDate(Date loanDate) { this.loanDate = loanDate; }

    public boolean isReturned() { return returned; }
    public void setReturned(boolean returned) { this.returned = returned; }

    public double getFine() { return fine; }
    public void setFine(double fine) { this.fine = fine; }

    @Override
    public String toString() {
        return "Loan[id=" + id + ", member=" + member.getName() + ", book=" + book.getTitle()
                + ", date=" + loanDate + ", returned=" + returned + ", fine=" + fine + "]";
    }
}
