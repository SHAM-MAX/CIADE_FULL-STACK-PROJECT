package com.cms.repository;

import com.cms.model.PasswordResetToken;
import com.cms.model.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    List<PasswordResetToken> findByUserOrderByCreatedAtDesc(User user);
}
