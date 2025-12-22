package com.groupf.towerdefense.backend.score;

import com.groupf.towerdefense.backend.user.UserAccount;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "scores")
public class ScoreEntry {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "user_id", nullable = false)
  private UserAccount user;

  @Column(nullable = false)
  private int score;

  @Column(nullable = false)
  private Instant createdAt = Instant.now();

  protected ScoreEntry() {}

  public ScoreEntry(UserAccount user, int score) {
    this.user = user;
    this.score = score;
  }

  public Long getId() {
    return id;
  }

  public UserAccount getUser() {
    return user;
  }

  public int getScore() {
    return score;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}
