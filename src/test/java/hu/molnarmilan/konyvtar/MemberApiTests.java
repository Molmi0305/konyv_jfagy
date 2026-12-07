package hu.molnarmilan.konyvtar;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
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
class MemberApiTests extends ApiTestSupport {

  @Test
  void memberLifecycle() throws Exception {
    String email = randomEmail();
    String created = postJson("/api/members", memberJson("Ann", email))
        .andExpect(status().isCreated())
        .andExpect(header().exists("Location"))
        .andExpect(jsonPath("$.email").value(email))
        .andReturn().getResponse().getContentAsString();
    long id = idOf(created);

    mvc.perform(get("/api/members/" + id))
        .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Ann"));
    mvc.perform(get("/api/members"))
        .andExpect(status().isOk()).andExpect(jsonPath("$[*].id", hasItem((int) id)));
    putJson("/api/members/" + id, memberJson("Anna", email))
        .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Anna"));
    putJson("/api/members/31337", memberJson("X", randomEmail()))
        .andExpect(status().isNotFound());
    mvc.perform(delete("/api/members/" + id)).andExpect(status().isNoContent());
    mvc.perform(get("/api/members/" + id)).andExpect(status().isNotFound());
    mvc.perform(delete("/api/members/" + id)).andExpect(status().isNotFound());
  }

  @Test
  void duplicateEmailIsRejected() throws Exception {
    String email = randomEmail();
    postJson("/api/members", memberJson("A", email)).andExpect(status().isCreated());
    postJson("/api/members", memberJson("B", email)).andExpect(status().isConflict());

    long otherId = createMember();
    putJson("/api/members/" + otherId, memberJson("B", email)).andExpect(status().isConflict());
    String ownEmail = randomEmail();
    long ownId = idOf(postJson("/api/members", memberJson("C", ownEmail))
        .andReturn().getResponse().getContentAsString());
    putJson("/api/members/" + ownId, memberJson("C2", ownEmail)).andExpect(status().isOk());
  }

  @Test
  void invalidMemberGetsBadRequest() throws Exception {
    postJson("/api/members", "{\"name\":\"\",\"email\":\"not-an-email\"}")
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.detail").value(containsString(";")));
    postJson("/api/members", "{}").andExpect(status().isBadRequest());
  }
}