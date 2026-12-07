package hu.molnarmilan.konyvtar.dto;

import hu.molnarmilan.konyvtar.entity.Book;
import java.time.LocalDate;

public record BookResponse(
    Long id,
    String title,
    String author,
    String isbn,
    boolean available,
    Long borrowerId,
    LocalDate borrowedAt) {

  public static BookResponse from(Book book) {
    Long borrowerId = book.isAvailable() ? null : book.getBorrower().getId();

    return new BookResponse(
        book.getId(),
        book.getTitle(),
        book.getAuthor(),
        book.getIsbn(),
        book.isAvailable(),
        borrowerId,
        book.getBorrowedAt());
  }
}