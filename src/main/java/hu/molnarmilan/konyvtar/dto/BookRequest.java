package hu.molnarmilan.konyvtar.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record BookRequest(
    @NotBlank String title,
    @NotBlank String author,
    @NotBlank
    @Pattern(
        regexp = "^[0-9X-]{10,17}$",
        message = "10-17 karakter lehet: számjegy, kötőjel vagy X")
    String isbn) {}