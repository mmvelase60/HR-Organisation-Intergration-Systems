package za.co.sita.itsm.request;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long> {
    Optional<ServiceRequest> findByRequestNumber(String n);

    List<ServiceRequest> findByEmployeeNumber(String e);
}

