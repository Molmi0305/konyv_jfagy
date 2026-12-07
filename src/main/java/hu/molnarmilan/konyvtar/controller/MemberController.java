package hu.molnarmilan.konyvtar.controller;

import hu.molnarmilan.konyvtar.dto.MemberRequest;
import hu.molnarmilan.konyvtar.dto.MemberResponse;
import hu.molnarmilan.konyvtar.service.MemberService;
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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/members", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Members")
public class MemberController {

  private final MemberService memberService;

  public MemberController(MemberService memberService) {
    this.memberService = memberService;
  }

  @PostMapping
  @Operation(summary = "Új olvasó felvétele")
  public ResponseEntity<MemberResponse> create(@Valid @RequestBody MemberRequest request) {
    MemberResponse response = MemberResponse.from(memberService.create(request));
    return ResponseEntity.created(URI.create("/api/members/" + response.id())).body(response);
  }

  @GetMapping
  @Operation(summary = "Összes olvasó listázása")
  public List<MemberResponse> list() {
    return memberService.findAll().stream()
        .map(MemberResponse::from)
        .toList();
  }

  @GetMapping("/{id}")
  @Operation(summary = "Egy olvasó lekérése")
  public MemberResponse get(@PathVariable Long id) {
    return MemberResponse.from(memberService.get(id));
  }

  @PutMapping("/{id}")
  @Operation(summary = "Olvasó módosítása")
  public MemberResponse update(@PathVariable Long id, @Valid @RequestBody MemberRequest request) {
    return MemberResponse.from(memberService.update(id, request));
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Olvasó törlése (csak ha nincs nála könyv)")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    memberService.delete(id);
    return ResponseEntity.noContent().build();
  }
}