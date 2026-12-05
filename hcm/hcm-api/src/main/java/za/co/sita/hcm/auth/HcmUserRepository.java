package za.co.sita.hcm.auth;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface HcmUserRepository extends JpaRepository<HcmUser, Long> {
    Optional<HcmUser> findByUsernameIgnoreCase(String username);

    boolean existsByUsernameIgnoreCase(String username);
}
