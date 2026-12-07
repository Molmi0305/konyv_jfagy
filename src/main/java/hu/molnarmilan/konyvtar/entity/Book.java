package hu.molnarmilan.konyvtar.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "book")
public class Book {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String title;

  @Column(nullable = false)
  private String author;

  @Column(nullable = false, unique = true)
  private String isbn;

  @ManyToOne
  @JoinColumn(name = "borrower_id")
  private Member borrower;

  @Column(name = "borrowed_at")
  private LocalDate borrowedAt;

  public Book() {
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getAuthor() {
    return author;
  }

  public void setAuthor(String author) {
    this.author = author;
  }

  public String getIsbn() {
    return isbn;
  }

  public void setIsbn(String isbn) {
    this.isbn = isbn;
  }

  public Member getBorrower() {
    return borrower;
  }

  public void setBorrower(Member borrower) {
    this.borrower = borrower;
  }

  public LocalDate getBorrowedAt() {
    return borrowedAt;
  }

  public void setBorrowedAt(LocalDate borrowedAt) {
    this.borrowedAt = borrowedAt;
  }

  public boolean isAvailable() {
    return borrower == null;
  }
}