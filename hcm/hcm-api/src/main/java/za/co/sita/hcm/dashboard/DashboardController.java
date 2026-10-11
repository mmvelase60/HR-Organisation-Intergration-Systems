package za.co.sita.hcm.dashboard;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import za.co.sita.hcm.employee.*;
import za.co.sita.hcm.onboarding.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    private final EmployeeRepository employees;
    private final OnboardingRepository onboardings;

    @GetMapping
    public Map<String, Object> summary() {
        return Map.of("totalEmployees", employees.count(), "joiners", employees.findByStatusOrderByJoinDateAsc(EmployeeStatus.JOINER).size(), "onboarding", employees.findByStatusOrderByJoinDateAsc(EmployeeStatus.ONBOARDING).size(), "active", employees.findByStatusOrderByJoinDateAsc(EmployeeStatus.ACTIVE).size(), "onHold", employees.findByStatusOrderByJoinDateAsc(EmployeeStatus.ON_HOLD).size(), "completedOnboarding", onboardings.findAll().stream().filter(o -> o.getStatus() == OnboardingStatus.COMPLETED).count());
    }
}

