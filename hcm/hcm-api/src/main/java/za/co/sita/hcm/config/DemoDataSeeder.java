package za.co.sita.hcm.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import za.co.sita.hcm.employee.*;
import za.co.sita.hcm.onboarding.*;
import java.time.LocalDate;

@Configuration
@RequiredArgsConstructor
public class DemoDataSeeder {
    @Bean
    @ConditionalOnProperty(prefix = "hcm.demo-data", name = "enabled", havingValue = "true")
    CommandLineRunner seed(EmployeeRepository employees, OnboardingRepository onboardings, OnboardingTaskRepository tasks) {
        return args -> {
            if (employees.count() > 0) return;
            Employee thabo = employees.save(Employee.builder().employeeNumber("EMP10045").firstName("Thabo").lastName("Mokoena").email("thabo.mokoena@sita.co.za").phoneNumber("+27 71 000 1001").jobTitle("Junior Software Developer").department("Technology").employmentType("Permanent").joinDate(LocalDate.of(2026,10,12)).onboardingDueDate(LocalDate.of(2026,10,23)).managerEmployeeNumber("EMP10001").status(EmployeeStatus.ONBOARDING).build());
            Employee jane = employees.save(Employee.builder().employeeNumber("EMP10046").firstName("Jane").lastName("Smith").email("jane.smith@sita.co.za").jobTitle("Business Analyst").department("Finance").employmentType("Permanent").joinDate(LocalDate.of(2026,10,15)).onboardingDueDate(LocalDate.of(2026,10,28)).managerEmployeeNumber("EMP10002").status(EmployeeStatus.JOINER).build());
            Employee sipho = employees.save(Employee.builder().employeeNumber("EMP10047").firstName("Sipho").lastName("Dlamini").email("sipho.dlamini@sita.co.za").jobTitle("HR Specialist").department("Human Capital Management").employmentType("Permanent").joinDate(LocalDate.of(2026,10,20)).onboardingDueDate(LocalDate.of(2026,10,30)).managerEmployeeNumber("EMP10003").status(EmployeeStatus.ACTIVE).build());
            Onboarding o = onboardings.save(Onboarding.builder().employee(thabo).status(OnboardingStatus.IN_PROGRESS).startDate(thabo.getJoinDate()).targetCompletionDate(thabo.getOnboardingDueDate()).completionPercentage(50).build());
            String[] names={"HCM employee record verification","BMC IT onboarding request","Asset allocation","SITA Varsity orientation","Cyber awareness training","Final HCM onboarding verification"};
            String[] owners={"HCM","BMC_ITSM","ASSET_MANAGEMENT","VARSITY","VARSITY","HCM"};
            for(int i=0;i<names.length;i++) tasks.save(OnboardingTask.builder().onboarding(o).taskName(names[i]).ownerSystem(owners[i]).status(i<3?TaskStatus.COMPLETED:TaskStatus.PENDING).build());
        };
    }
}
