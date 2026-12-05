package za.co.sita.hcm.onboarding;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import za.co.sita.hcm.employee.*;

import java.time.OffsetDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/v1/onboarding")
@RequiredArgsConstructor
public class OnboardingController {
    private final OnboardingRepository onboardingRepository;
    private final OnboardingTaskRepository taskRepository;
    private final EmployeeRepository employeeRepository;

    @GetMapping("/{employeeNumber}")
    public Onboarding get(@PathVariable String employeeNumber) {
        return onboardingRepository.findByEmployeeEmployeeNumber(employeeNumber).orElseThrow(() -> new NoSuchElementException("Onboarding not found"));
    }

    @GetMapping("/{employeeNumber}/tasks")
    public List<OnboardingTask> tasks(@PathVariable String employeeNumber) {
        return taskRepository.findByOnboardingIdOrderByIdAsc(get(employeeNumber).getId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Onboarding create(@Valid @RequestBody OnboardingRequest r) {
        Employee e = employeeRepository.findByEmployeeNumber(r.employeeNumber()).orElseThrow(() -> new NoSuchElementException("Employee not found"));
        if (onboardingRepository.findByEmployeeEmployeeNumber(r.employeeNumber()).isPresent())
            throw new IllegalArgumentException("Onboarding already exists");
        Onboarding o = onboardingRepository.save(Onboarding.builder().employee(e).status(OnboardingStatus.IN_PROGRESS).startDate(e.getJoinDate()).targetCompletionDate(r.targetCompletionDate()).completionPercentage(0).build());
        e.setStatus(EmployeeStatus.ONBOARDING);
        employeeRepository.save(e);
        String[] names = {"HCM employee record verification", "BMC IT onboarding request", "Asset allocation", "SITA Varsity orientation", "Cyber awareness training", "Final HCM onboarding verification"};
        String[] owners = {"HCM", "BMC_ITSM", "ASSET_MANAGEMENT", "VARSITY", "VARSITY", "HCM"};
        for (int i = 0; i < names.length; i++)
            taskRepository.save(OnboardingTask.builder().onboarding(o).taskName(names[i]).ownerSystem(owners[i]).status(TaskStatus.PENDING).build());
        return o;
    }

    @PatchMapping("/{employeeNumber}/tasks/{taskId}")
    @Transactional
    public OnboardingTask updateTask(@PathVariable String employeeNumber, @PathVariable Long taskId, @RequestParam TaskStatus status) {
        Onboarding o = get(employeeNumber);
        OnboardingTask t = taskRepository.findById(taskId).orElseThrow();
        if (!Objects.equals(t.getOnboarding().getId(), o.getId()))
            throw new IllegalArgumentException("Task does not belong to employee onboarding");
        t.setStatus(status);
        if (status == TaskStatus.COMPLETED) t.setCompletedAt(OffsetDateTime.now());
        OnboardingTask saved = taskRepository.save(t);
        List<OnboardingTask> all = taskRepository.findByOnboardingIdOrderByIdAsc(o.getId());
        long done = all.stream().filter(x -> x.getStatus() == TaskStatus.COMPLETED).count();
        int pct = (int) Math.round(done * 100.0 / all.size());
        o.setCompletionPercentage(pct);
        if (pct == 100) {
            o.setStatus(OnboardingStatus.COMPLETED);
            o.setCompletedAt(OffsetDateTime.now());
            o.getEmployee().setStatus(EmployeeStatus.ACTIVE);
            employeeRepository.save(o.getEmployee());
        } else {
            o.setStatus(OnboardingStatus.IN_PROGRESS);
        }
        onboardingRepository.save(o);
        return saved;
    }
}

