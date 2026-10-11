import { Routes } from '@angular/router';
import { DashboardComponent } from './features/dashboard/dashboard.component';
import { EmployeesComponent } from './features/employees/employees.component';
import { NewEmployeeComponent } from './features/employees/new-employee.component';
import { EmployeeDetailComponent } from './features/employees/employee-detail.component';
import { OnboardingPageComponent } from './features/onboarding/onboarding-page.component';
export const routes: Routes = [
 {path:'',redirectTo:'dashboard',pathMatch:'full'},
 {path:'dashboard',component:DashboardComponent},
 {path:'employees',component:EmployeesComponent},
 {path:'employees/new',component:NewEmployeeComponent},
 {path:'onboarding/:employeeNumber',component:OnboardingPageComponent},
 {path:'employees/:employeeNumber/onboarding',component:OnboardingPageComponent},
 {path:'employees/:employeeNumber',component:EmployeeDetailComponent},
 {path:'**',redirectTo:'dashboard'}
];
