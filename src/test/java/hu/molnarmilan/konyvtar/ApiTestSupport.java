package hu.molnarmilan.konyvtar;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

abstract class ApiTestSupport {

  @Autowired
  MockMvc mvc;

  static String randomIsbn() {
    long n = ThreadLocalRandom.current().nextLong(1_000_000_000_000L, 10_000_000_000_000L);
    return String.valueOf(n);
  }

  // minden híváshoz új cím kell, mert az e-mail egyedi
  static String randomEmail() {
    return UUID.randomUUID() + "@example.com";
  }

  static String memberJson(String name, String email) {
    return "{\"name\":\"" + name + "\",\"email\":\"" + email + "\"}";
  }

  static String bookJson(String title, String isbn) {
    return "{\"title\":\"" + title + "\",\"author\":\"Teszt Elek\",\"isbn\":\"" + isbn + "\"}";
  }

  static String lendJson(long memberId) {
    return "{\"memberId\":" + memberId + "}";
  }

  static long idOf(String json) {
    return ((Number) JsonPath.read(json, "$.id")).longValue();
  }

  ResultActions postJson(String url, String body) throws Exception {
    return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body));
  }

  ResultActions putJson(String url, String body) throws Exception {
    return mvc.perform(put(url).contentType(MediaType.APPLICATION_JSON).content(body));
  }

  long createMember() throws Exception {
    return idOf(postJson("/api/members", memberJson("Kiss Anna", randomEmail()))
        .andExpect(status().isCreated())
        .andReturn().getResponse().getContentAsString());
  }

  long createBook() throws Exception {
    return idOf(postJson("/api/books", bookJson("Teszt könyv", randomIsbn()))
        .andExpect(status().isCreated())
        .andReturn().getResponse().getContentAsString());
  }
}