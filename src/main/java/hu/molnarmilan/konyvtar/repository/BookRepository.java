package hu.molnarmilan.konyvtar.repository;

import hu.molnarmilan.konyvtar.entity.Book;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, Long> {

  boolean existsByIsbn(String isbn);

  boolean existsByBorrowerId(Long memberId);

  long countByBorrowerId(Long memberId);

  List<Book> findByBorrowerId(Long memberId);

  List<Book> findByBorrowerIsNull();

  List<Book> findByBorrowerIsNotNull();
}