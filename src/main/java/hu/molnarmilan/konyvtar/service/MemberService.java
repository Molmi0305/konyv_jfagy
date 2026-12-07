package hu.molnarmilan.konyvtar.service;

import hu.molnarmilan.konyvtar.dto.MemberRequest;
import hu.molnarmilan.konyvtar.entity.Member;
import hu.molnarmilan.konyvtar.exception.ConflictException;
import hu.molnarmilan.konyvtar.exception.NotFoundException;
import hu.molnarmilan.konyvtar.repository.BookRepository;
import hu.molnarmilan.konyvtar.repository.MemberRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MemberService {

  private final MemberRepository memberRepository;
  private final BookRepository bookRepository;

  public MemberService(MemberRepository memberRepository, BookRepository bookRepository) {
    this.memberRepository = memberRepository;
    this.bookRepository = bookRepository;
  }

  public Member create(MemberRequest request) {
    if (memberRepository.existsByEmail(request.email())) {
      throw new ConflictException("Ez az e-mail-cím már foglalt: " + request.email());
    }

    Member member = new Member();
    member.setName(request.name());
    member.setEmail(request.email());
    return memberRepository.save(member);
  }

  @Transactional(readOnly = true)
  public List<Member> findAll() {
    return memberRepository.findAll();
  }

  @Transactional(readOnly = true)
  public Member get(Long id) {
    return memberRepository.findById(id)
        .orElseThrow(() -> new NotFoundException("Olvasó", id));
  }

  public Member update(Long id, MemberRequest request) {
    Member member = get(id);
    boolean emailChanged = !member.getEmail().equals(request.email());

    // csak akkor kell vizsgálni, ha tényleg másik címre cserélik
    if (emailChanged && memberRepository.existsByEmail(request.email())) {
      throw new ConflictException("Ez az e-mail-cím már foglalt: " + request.email());
    }

    member.setName(request.name());
    member.setEmail(request.email());
    return member;
  }

  public void delete(Long id) {
    Member member = get(id);

    if (bookRepository.existsByBorrowerId(id)) {
      throw new ConflictException("Az olvasónál még van kikölcsönzött könyv: " + id);
    }

    memberRepository.delete(member);
  }
}