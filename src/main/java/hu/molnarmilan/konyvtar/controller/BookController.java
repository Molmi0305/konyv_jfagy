package hu.molnarmilan.konyvtar.controller;

import hu.molnarmilan.konyvtar.dto.BookRequest;
import hu.molnarmilan.konyvtar.dto.BookResponse;
import hu.molnarmilan.konyvtar.dto.LendRequest;
import hu.molnarmilan.konyvtar.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/books", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Books")
public class BookController {

  private final BookService bookService;

  public BookController(BookService bookService) {
    this.bookService = bookService;
  }

  @PostMapping
  @Operation(summary = "Új könyv felvétele")
  public ResponseEntity<BookResponse> create(@Valid @RequestBody BookRequest request) {
    BookResponse response = BookResponse.from(bookService.create(request));
    return ResponseEntity.created(URI.create("/api/books/" + response.id())).body(response);
  }

  @GetMapping
  @Operation(summary = "Könyvek listázása, szűrhető elérhetőség és olvasó szerint")
  public List<BookResponse> list(
      @RequestParam(required = false) Boolean available,
      @RequestParam(required = false) Long memberId) {
    return bookService.search(available, memberId).stream()
        .map(BookResponse::from)
        .toList();
  }

  @GetMapping("/{id}")
  @Operation(summary = "Egy könyv lekérése")
  public BookResponse get(@PathVariable Long id) {
    return BookResponse.from(bookService.get(id));
  }

  @PutMapping("/{id}")
  @Operation(summary = "Könyv módosítása")
  public BookResponse update(@PathVariable Long id, @Valid @RequestBody BookRequest request) {
    return BookResponse.from(bookService.update(id, request));
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Könyv törlése (csak ha nincs kikölcsönözve)")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    bookService.delete(id);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/{id}/lend")
  @Operation(summary = "Könyv kikölcsönzése")
  public BookResponse lend(@PathVariable Long id, @Valid @RequestBody LendRequest request) {
    return BookResponse.from(bookService.lend(id, request.memberId()));
  }

  @PostMapping("/{id}/return")
  @Operation(summary = "Könyv visszavétele")
  public BookResponse giveBack(@PathVariable Long id) {
    return BookResponse.from(bookService.giveBack(id));
  }
}