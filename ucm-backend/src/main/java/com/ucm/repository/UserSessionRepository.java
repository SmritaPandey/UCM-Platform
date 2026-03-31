package com.ucm.repository;

import com.ucm.model.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserSessionRepository extends JpaRepository<UserSession, Long> {
    List<UserSession> findByUserIdAndActive(Long userId, Integer active);
    void deleteByUserId(Long userId);
}
