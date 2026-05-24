package com.cms.repository;

import com.cms.model.User;
import com.cms.security.SecurityConstants;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByUsernameAndIdNot(String username, Long id);

    boolean existsByEmailAndIdNot(String email, Long id);

    @Query("""
        SELECT DISTINCT u
        FROM User u
        JOIN u.roles r
        WHERE r.name = :roleName
    """)
    List<User> findAllByRoleName(@Param("roleName") String roleName);

    List<User> findByCompanyId(Long companyId);

    default List<User> findAllAdmins() {
        return findAllByRoleName(SecurityConstants.ROLE_ADMIN);
    }
}
