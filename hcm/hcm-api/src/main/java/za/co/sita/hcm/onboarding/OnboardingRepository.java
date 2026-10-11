package za.co.sita.hcm.onboarding;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface OnboardingRepository extends JpaRepository<Onboarding, Long> {
    Optional<Onboarding> findByEmployeeEmployeeNumber(String employeeNumber);
}

