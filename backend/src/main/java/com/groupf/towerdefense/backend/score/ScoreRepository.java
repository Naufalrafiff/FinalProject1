package com.groupf.towerdefense.backend.score;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.groupf.towerdefense.backend.user.UserAccount;

public interface ScoreRepository extends JpaRepository<ScoreEntry, Long> {
  List<ScoreEntry> findByUserOrderByCreatedAtDesc(UserAccount user);

  List<ScoreEntry> findTop10ByOrderByScoreDescCreatedAtAsc();

  List<ScoreEntry> findAllByOrderByScoreDescCreatedAtAsc();
}
