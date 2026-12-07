package hu.molnarmilan.konyvtar;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class LendingApiTests extends ApiTestSupport {

  @Test
  void lendThenReturn() throws Exception {
    long memberId = createMember();
    long bookId = createBook();

    postJson("/api/books/" + bookId + "/lend", lendJson(memberId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.available").value(false))
        .andExpect(jsonPath("$.borrowerId").value((int) memberId))
        .andExpect(jsonPath("$.borrowedAt").exists());
    mvc.perform(get("/api/books/" + bookId))
        .andExpect(jsonPath("$.available").value(false));

    postJson("/api/books/" + bookId + "/return", "")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.available").value(true))
        .andExpect(jsonPath("$.borrowerId").isEmpty())
        .andExpect(jsonPath("$.borrowedAt").isEmpty());
  }

  @Test
  void alreadyBorrowedBookCannotBeLentAgain() throws Exception {
    long bookId = createBook();
    postJson("/api/books/" + bookId + "/lend", lendJson(createMember()))
        .andExpect(status().isOk());
    postJson("/api/books/" + bookId + "/lend", lendJson(createMember()))
        .andExpect(status().isConflict());
  }

  @Test
  void lendRejectsUnknownOrMissingReferences() throws Exception {
    long bookId = createBook();
    long memberId = createMember();
    postJson("/api/books/" + bookId + "/lend", lendJson(55555)).andExpect(status().isNotFound());
    postJson("/api/books/12345/lend", lendJson(memberId)).andExpect(status().isNotFound());
    postJson("/api/books/" + bookId + "/lend", "{}").andExpect(status().isBadRequest());
  }

  @Test
  void memberCannotHoldMoreThanThreeBooks() throws Exception {
    long memberId = createMember();
    // az első könyvet később vissza is hozza
    long first = createBook();
    for (int i = 0; i < 2; i++) {
      postJson("/api/books/" + createBook() + "/lend", lendJson(memberId))
          .andExpect(status().isOk());
    }
    postJson("/api/books/" + first + "/lend", lendJson(memberId)).andExpect(status().isOk());

    long fourth = createBook();
    postJson("/api/books/" + fourth + "/lend", lendJson(memberId))
        .andExpect(status().isConflict());
    postJson("/api/books/" + first + "/return", "").andExpect(status().isOk());
    postJson("/api/books/" + fourth + "/lend", lendJson(memberId)).andExpect(status().isOk());
  }

  @Test
  void returnRequiresBorrowedBook() throws Exception {
    long bookId = createBook();
    postJson("/api/books/" + bookId + "/return", "").andExpect(status().isConflict());
    postJson("/api/books/12345/return", "").andExpect(status().isNotFound());
  }

  @Test
  void borrowedBookAndMemberWithBooksCannotBeDeleted() throws Exception {
    long memberId = createMember();
    long bookId = createBook();
    postJson("/api/books/" + bookId + "/lend", lendJson(memberId)).andExpect(status().isOk());

    mvc.perform(delete("/api/books/" + bookId)).andExpect(status().isConflict());
    mvc.perform(delete("/api/members/" + memberId)).andExpect(status().isConflict());

    postJson("/api/books/" + bookId + "/return", "").andExpect(status().isOk());
    mvc.perform(delete("/api/books/" + bookId)).andExpect(status().isNoContent());
    mvc.perform(delete("/api/members/" + memberId)).andExpect(status().isNoContent());
  }
}