package hu.molnarmilan.konyvtar.service;

import hu.molnarmilan.konyvtar.dto.BookRequest;
import hu.molnarmilan.konyvtar.entity.Book;
import hu.molnarmilan.konyvtar.entity.Member;
import hu.molnarmilan.konyvtar.exception.ConflictException;
import hu.molnarmilan.konyvtar.exception.NotFoundException;
import hu.molnarmilan.konyvtar.repository.BookRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BookService {

  private static final int MAX_BOOKS_PER_MEMBER = 3;

  private final BookRepository bookRepository;
  private final MemberService memberService;

  public BookService(BookRepository bookRepository, MemberService memberService) {
    this.bookRepository = bookRepository;
    this.memberService = memberService;
  }

  public Book create(BookRequest request) {
    // az ISBN egyedi, ezt még mentés előtt ellenőrizzük
    if (bookRepository.existsByIsbn(request.isbn())) {
      throw new ConflictException("Ez az ISBN már létezik: " + request.isbn());
    }

    Book book = new Book();
    book.setTitle(request.title());
    book.setAuthor(request.author());
    book.setIsbn(request.isbn());
    return bookRepository.save(book);
  }

  @Transactional(readOnly = true)
  public List<Book> search(Boolean available, Long memberId) {
    if (memberId != null) {
      // ha nincs ilyen olvasó, a get() 404-et dob
      memberService.get(memberId);
      List<Book> borrowedBooks = bookRepository.findByBorrowerId(memberId);

      if (available == null) {
        return borrowedBooks;
      }

      return borrowedBooks.stream()
          .filter(book -> book.isAvailable() == available)
          .toList();
    }

    if (available == null) {
      return bookRepository.findAll();
    }

    return available
        ? bookRepository.findByBorrowerIsNull()
        : bookRepository.findByBorrowerIsNotNull();
  }

  @Transactional(readOnly = true)
  public Book get(Long id) {
    return bookRepository.findById(id)
        .orElseThrow(() -> new NotFoundException("Könyv", id));
  }

  public Book update(Long id, BookRequest request) {
    Book book = get(id);
    boolean isbnChanged = !book.getIsbn().equals(request.isbn());

    if (isbnChanged && bookRepository.existsByIsbn(request.isbn())) {
      throw new ConflictException("Ez az ISBN már létezik: " + request.isbn());
    }

    book.setTitle(request.title());
    book.setAuthor(request.author());
    book.setIsbn(request.isbn());
    return book;
  }

  public void delete(Long id) {
    Book book = get(id);

    if (!book.isAvailable()) {
      throw new ConflictException("A könyv ki van kölcsönözve: " + id);
    }

    bookRepository.delete(book);
  }

  public Book lend(Long id, Long memberId) {
    Book book = get(id);

    if (!book.isAvailable()) {
      throw new ConflictException("A könyv már ki van kölcsönözve: " + id);
    }

    Member member = memberService.get(memberId);
    long borrowedBookCount = bookRepository.countByBorrowerId(memberId);
    if (borrowedBookCount >= MAX_BOOKS_PER_MEMBER) {
      throw new ConflictException("Az olvasó elérte a kölcsönzési limitet: " + memberId);
    }

    book.setBorrower(member);
    book.setBorrowedAt(LocalDate.now());
    return book;
  }

  public Book giveBack(Long id) {
    Book book = get(id);

    if (book.isAvailable()) {
      throw new ConflictException("A könyv nincs kikölcsönözve: " + id);
    }

    book.setBorrower(null);
    book.setBorrowedAt(null);
    return book;
  }
}