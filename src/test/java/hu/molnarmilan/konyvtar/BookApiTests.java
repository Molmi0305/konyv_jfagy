package hu.molnarmilan.konyvtar;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class BookApiTests extends ApiTestSupport {

  @Test
  void bookLifecycle() throws Exception {
    String isbn = randomIsbn();
    String created = postJson("/api/books", bookJson("Dune", isbn))
        .andExpect(status().isCreated())
        .andExpect(header().exists("Location"))
        .andExpect(jsonPath("$.available").value(true))
        .andExpect(jsonPath("$.borrowerId").isEmpty())
        .andReturn().getResponse().getContentAsString();
    long id = idOf(created);

    mvc.perform(get("/api/books/" + id))
        .andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Dune"));
    putJson("/api/books/" + id, bookJson("Dune II", isbn))
        .andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Dune II"));
    putJson("/api/books/4242", bookJson("X", randomIsbn())).andExpect(status().isNotFound());
    mvc.perform(delete("/api/books/" + id)).andExpect(status().isNoContent());
    mvc.perform(get("/api/books/" + id)).andExpect(status().isNotFound());
    mvc.perform(delete("/api/books/" + id)).andExpect(status().isNotFound());
  }

  @Test
  void duplicateIsbnIsRejected() throws Exception {
    String isbn = randomIsbn();
    postJson("/api/books", bookJson("A", isbn)).andExpect(status().isCreated());
    postJson("/api/books", bookJson("B", isbn)).andExpect(status().isConflict());

    String ownIsbn = randomIsbn();
    long ownId = idOf(postJson("/api/books", bookJson("C", ownIsbn))
        .andReturn().getResponse().getContentAsString());
    putJson("/api/books/" + ownId, bookJson("C", isbn)).andExpect(status().isConflict());
    putJson("/api/books/" + ownId, bookJson("C2", ownIsbn)).andExpect(status().isOk());
  }

  @Test
  void invalidBookGetsBadRequest() throws Exception {
    postJson("/api/books", "{\"title\":\"\",\"author\":\"\",\"isbn\":\"abc\"}")
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.detail").value(containsString("isbn")));
    postJson("/api/books", "{}").andExpect(status().isBadRequest());
  }

  @Test
  void booksCanBeFiltered() throws Exception {
    // egy szabad és egy kikölcsönzött könyv
    long freeId = createBook();
    long lentId = createBook();
    long memberId = createMember();
    postJson("/api/books/" + lentId + "/lend", lendJson(memberId)).andExpect(status().isOk());

    mvc.perform(get("/api/books"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[*].id", hasItem((int) freeId)))
        .andExpect(jsonPath("$[*].id", hasItem((int) lentId)));
    mvc.perform(get("/api/books?available=true"))
        .andExpect(jsonPath("$[*].id", hasItem((int) freeId)))
        .andExpect(jsonPath("$[*].id", not(hasItem((int) lentId))));
    mvc.perform(get("/api/books?available=false"))
        .andExpect(jsonPath("$[*].id", hasItem((int) lentId)))
        .andExpect(jsonPath("$[*].id", not(hasItem((int) freeId))));
    mvc.perform(get("/api/books?memberId=" + memberId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].id").value((int) lentId));
    mvc.perform(get("/api/books?memberId=8888")).andExpect(status().isNotFound());

    mvc.perform(get("/api/books?memberId=" + memberId + "&available=false"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].id").value((int) lentId));
    mvc.perform(get("/api/books?memberId=" + memberId + "&available=true"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(0));
  }
}