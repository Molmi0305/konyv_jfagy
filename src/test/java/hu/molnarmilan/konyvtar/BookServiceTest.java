package hu.molnarmilan.konyvtar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import hu.molnarmilan.konyvtar.entity.Book;
import hu.molnarmilan.konyvtar.entity.Member;
import hu.molnarmilan.konyvtar.exception.ConflictException;
import hu.molnarmilan.konyvtar.repository.BookRepository;
import hu.molnarmilan.konyvtar.service.BookService;
import hu.molnarmilan.konyvtar.service.MemberService;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class BookServiceTest {

  private final BookRepository repository = mock(BookRepository.class);
  private final MemberService memberService = mock(MemberService.class);
  private final BookService service = new BookService(repository, memberService);

  private static Book book(long id) {
    Book b = new Book();
    b.setId(id);
    return b;
  }

  private static Member member(long id) {
    Member m = new Member();
    m.setId(id);
    return m;
  }

  @Test
  void searchByMemberAlsoAppliesAvailabilityFilter() {
    Book borrowedBook = book(1);
    borrowedBook.setBorrower(member(7));
    when(memberService.get(7L)).thenReturn(member(7));
    when(repository.findByBorrowerId(7L)).thenReturn(List.of(borrowedBook));

    assertEquals(List.of(borrowedBook), service.search(false, 7L));
    assertTrue(service.search(true, 7L).isEmpty());
  }

  @Test
  void lendSetsBorrowerAndDate() {
    Book b = book(1);
    Member m = member(7);
    when(repository.findById(1L)).thenReturn(Optional.of(b));
    when(memberService.get(7L)).thenReturn(m);
    when(repository.countByBorrowerId(7L)).thenReturn(0L);

    Book result = service.lend(1L, 7L);

    assertSame(m, result.getBorrower());
    assertEquals(LocalDate.now(), result.getBorrowedAt());
  }

  @Test
  void lendFailsWhenLoanLimitIsReached() {
    when(repository.findById(1L)).thenReturn(Optional.of(book(1)));
    when(memberService.get(7L)).thenReturn(member(7));
    when(repository.countByBorrowerId(7L)).thenReturn(3L);

    assertThrows(ConflictException.class, () -> service.lend(1L, 7L));
  }

  @Test
  void lendFailsWhenBookIsAlreadyBorrowed() {
    Book b = book(1);
    b.setBorrower(member(5));
    when(repository.findById(1L)).thenReturn(Optional.of(b));

    assertThrows(ConflictException.class, () -> service.lend(1L, 7L));
  }

  @Test
  void giveBackClearsBorrower() {
    Book b = book(1);
    b.setBorrower(member(5));
    b.setBorrowedAt(LocalDate.now());
    when(repository.findById(1L)).thenReturn(Optional.of(b));

    Book result = service.giveBack(1L);

    assertTrue(result.isAvailable());
    assertNull(result.getBorrowedAt());
  }

  @Test
  void giveBackFailsWhenBookIsNotBorrowed() {
    when(repository.findById(1L)).thenReturn(Optional.of(book(1)));

    assertThrows(ConflictException.class, () -> service.giveBack(1L));
  }
}