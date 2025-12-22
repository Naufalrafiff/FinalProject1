package com.groupf.towerdefense.backend.score.dto;

import java.time.Instant;

public record ScoreResponse(long id, int score, Instant createdAt) {}
