package za.co.sita.hcm.onboarding;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface OnboardingTaskRepository extends JpaRepository<OnboardingTask, Long> {
    List<OnboardingTask> findByOnboardingIdOrderByIdAsc(Long onboardingId);
}

