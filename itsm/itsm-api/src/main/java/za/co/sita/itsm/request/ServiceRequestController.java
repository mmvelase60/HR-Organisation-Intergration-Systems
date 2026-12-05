package za.co.sita.itsm.request;

import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.time.LocalDateTime;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/service-requests")
public class ServiceRequestController {
    private final ServiceRequestRepository repo;

    public ServiceRequestController(ServiceRequestRepository r) {
        repo = r;
    }

    @GetMapping
    public List<ServiceRequest> all() {
        return repo.findAll();
    }

    @GetMapping("/{number}")
    public ServiceRequest one(@PathVariable String number) {
        return repo.findByRequestNumber(number).orElseThrow();
    }

    @GetMapping("/employee/{employeeNumber}")
    public List<ServiceRequest> employee(@PathVariable String employeeNumber) {
        return repo.findByEmployeeNumber(employeeNumber);
    }

    @PostMapping
    public ServiceRequest create(@Valid @RequestBody ServiceRequestRequest r) {
        ServiceRequest x = new ServiceRequest();
        x.setRequestNumber("INC-" + System.currentTimeMillis() % 1000000);
        x.setEmployeeNumber(r.employeeNumber());
        x.setEmployeeName(r.employeeName());
        x.setServiceType(r.serviceType());
        x.setSummary(r.summary());
        x.setPriority(r.priority());
        x.setAssignedGroup(r.assignedGroup());
        x.setSourceSystem(r.sourceSystem() == null ? "HCM" : r.sourceSystem());
        x.setStatus(ServiceRequestStatus.SUBMITTED);
        x.setCreatedAt(LocalDateTime.now());
        x.setUpdatedAt(LocalDateTime.now());
        return repo.save(x);
    }

    @PatchMapping("/{number}/status")
    public ServiceRequest status(@PathVariable String number, @RequestParam ServiceRequestStatus status) {
        ServiceRequest x = one(number);
        if (x.getStatus() == ServiceRequestStatus.FULFILLED || x.getStatus() == ServiceRequestStatus.CANCELLED)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A closed request cannot change status");
        if (!validTransition(x.getStatus(), status))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Invalid service request status transition");
        x.setStatus(status);
        x.setUpdatedAt(LocalDateTime.now());
        return repo.save(x);
    }

    @PatchMapping("/{number}/assignment")
    public ServiceRequest assign(@PathVariable String number, @RequestParam String assignedTo) {
        ServiceRequest x = one(number);
        if (x.getStatus() == ServiceRequestStatus.FULFILLED || x.getStatus() == ServiceRequestStatus.CANCELLED)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A closed request cannot be assigned");
        if (assignedTo == null || assignedTo.isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "assignedTo is required");
        x.setAssignedTo(assignedTo);
        x.setStatus(ServiceRequestStatus.IN_PROGRESS);
        x.setUpdatedAt(LocalDateTime.now());
        return repo.save(x);
    }

    @PatchMapping("/{number}/resolve")
    public ServiceRequest resolve(@PathVariable String number, @RequestParam String notes) {
        ServiceRequest x = one(number);
        if (x.getStatus() == ServiceRequestStatus.FULFILLED || x.getStatus() == ServiceRequestStatus.CANCELLED)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The request is already closed");
        if (notes == null || notes.isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Resolution notes are required");
        x.setResolutionNotes(notes);
        x.setStatus(ServiceRequestStatus.FULFILLED);
        x.setUpdatedAt(LocalDateTime.now());
        return repo.save(x);
    }

    private boolean validTransition(ServiceRequestStatus current, ServiceRequestStatus next) {
        return switch (current) {
            case SUBMITTED -> next == ServiceRequestStatus.APPROVAL_PENDING || next == ServiceRequestStatus.APPROVED || next == ServiceRequestStatus.IN_PROGRESS || next == ServiceRequestStatus.CANCELLED;
            case APPROVAL_PENDING -> next == ServiceRequestStatus.APPROVED || next == ServiceRequestStatus.CANCELLED;
            case APPROVED -> next == ServiceRequestStatus.IN_PROGRESS || next == ServiceRequestStatus.CANCELLED;
            case IN_PROGRESS -> next == ServiceRequestStatus.FULFILLED || next == ServiceRequestStatus.CANCELLED;
            case FULFILLED, CANCELLED -> false;
        };
    }
}

