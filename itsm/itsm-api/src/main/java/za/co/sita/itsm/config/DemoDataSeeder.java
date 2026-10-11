package za.co.sita.itsm.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import za.co.sita.itsm.request.ServiceRequest;
import za.co.sita.itsm.request.ServiceRequestPriority;
import za.co.sita.itsm.request.ServiceRequestRepository;
import za.co.sita.itsm.request.ServiceRequestStatus;

import java.time.LocalDateTime;

@Configuration
public class DemoDataSeeder {
    @Bean
    CommandLineRunner seed(ServiceRequestRepository r) {
        return a -> {
            if (r.count() > 0) return;
            r.save(make("EMP10045", "Thabo Mokoena", "IT Onboarding", "Create IT onboarding service request and provision standard developer access", ServiceRequestPriority.HIGH, ServiceRequestStatus.IN_PROGRESS, "Service Desk"));
            r.save(make("EMP10046", "Jane Smith", "Laptop Request", "Prepare standard laptop and network access for new joiner", ServiceRequestPriority.MEDIUM, ServiceRequestStatus.APPROVAL_PENDING, "End User Computing"));
        };
    }

    private ServiceRequest make(String e, String n, String t, String s, ServiceRequestPriority p, ServiceRequestStatus st, String g) {
        ServiceRequest x = new ServiceRequest();
        x.setRequestNumber("REQ-" + e);
        x.setEmployeeNumber(e);
        x.setEmployeeName(n);
        x.setServiceType(t);
        x.setSummary(s);
        x.setPriority(p);
        x.setStatus(st);
        x.setAssignedGroup(g);
        x.setSourceSystem("HCM");
        x.setCreatedAt(LocalDateTime.now().minusHours(4));
        x.setUpdatedAt(LocalDateTime.now());
        return x;
    }
}

