package com.groupf.towerdefense.backend.score.dto;

import jakarta.validation.constraints.Min;

public record SubmitScoreRequest(@Min(0) int score) {}
