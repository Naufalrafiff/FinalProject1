package com.groupf.towerdefense.backend.score;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.groupf.towerdefense.backend.score.dto.LeaderboardEntry;
import com.groupf.towerdefense.backend.score.dto.ScoreResponse;
import com.groupf.towerdefense.backend.score.dto.SubmitScoreRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/scores")
public class ScoreController {
  private final ScoreService scoreService;

  public ScoreController(ScoreService scoreService) {
    this.scoreService = scoreService;
  }

  @PostMapping
  public ResponseEntity<ScoreResponse> submit(@Valid @RequestBody SubmitScoreRequest request) {
    ScoreEntry saved = scoreService.submitScore(request.score());
    return ResponseEntity.status(HttpStatus.CREATED)
      .body(new ScoreResponse(saved.getId(), saved.getScore(), saved.getCreatedAt()));
  }

  @GetMapping("/me")
  public List<ScoreResponse> myScores() {
    return scoreService.myScores().stream()
      .map(s -> new ScoreResponse(s.getId(), s.getScore(), s.getCreatedAt()))
        .toList();
  }

  @GetMapping("/leaderboard")
  public List<LeaderboardEntry> leaderboard() {
    return scoreService.leaderboardAll();
  }
}
