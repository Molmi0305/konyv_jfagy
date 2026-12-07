package hu.molnarmilan.konyvtar.exception;

public class NotFoundException extends RuntimeException {

  public NotFoundException(String entity, Long id) {
    super(entity + " nem található: " + id);
  }
}