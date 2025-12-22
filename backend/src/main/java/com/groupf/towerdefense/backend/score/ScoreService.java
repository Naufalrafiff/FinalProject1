package com.groupf.towerdefense.backend.score;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.groupf.towerdefense.backend.score.dto.LeaderboardEntry;
import com.groupf.towerdefense.backend.user.UserAccount;
import com.groupf.towerdefense.backend.user.UserRepository;

@Service
public class ScoreService {
  private static final Logger log = LoggerFactory.getLogger(ScoreService.class);

  private final ScoreRepository scoreRepository;
  private final UserRepository userRepository;

  public ScoreService(ScoreRepository scoreRepository, UserRepository userRepository) {
    this.scoreRepository = scoreRepository;
    this.userRepository = userRepository;
  }

  @Transactional
  public ScoreEntry submitScore(int score) {
    UserAccount user = currentUser();
    log.info("Score submit user={} score={}", user.getUsername(), score);
    return scoreRepository.save(new ScoreEntry(user, score));
  }

  @Transactional(readOnly = true)
  public List<ScoreEntry> myScores() {
    UserAccount user = currentUser();
    List<ScoreEntry> scores = scoreRepository.findByUserOrderByCreatedAtDesc(user);
    log.info("Scores myScores user={} count={}", user.getUsername(), scores.size());
    return scores;
  }

  @Transactional(readOnly = true)
  public List<LeaderboardEntry> leaderboardAll() {
    List<LeaderboardEntry> entries = scoreRepository.findAllByOrderByScoreDescCreatedAtAsc().stream()
        .map(s -> new LeaderboardEntry(s.getUser().getUsername(), s.getScore()))
        .toList();
    log.info("Scores leaderboardAll count={}", entries.size());
    return entries;
  }

  private UserAccount currentUser() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || auth.getName() == null) {
      throw new IllegalStateException("Not authenticated");
    }

    return userRepository
        .findByUsername(auth.getName())
        .orElseThrow(() -> new IllegalStateException("User not found"));
  }
}
