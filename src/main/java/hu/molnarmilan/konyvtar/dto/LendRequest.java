package hu.molnarmilan.konyvtar.dto;

import jakarta.validation.constraints.NotNull;

public record LendRequest(@NotNull Long memberId) {}