import { Routes } from '@angular/router';
import { DashboardComponent } from './features/dashboard/dashboard.component';
import { EmployeesComponent } from './features/employees/employees.component';
import { NewEmployeeComponent } from './features/employees/new-employee.component';
import { EmployeeDetailComponent } from './features/employees/employee-detail.component';
import { OnboardingPageComponent } from './features/onboarding/onboarding-page.component';
import { LoginComponent } from './features/auth/login.component';
import { authGuard, loginRedirectGuard } from './core/auth.guard';
export const routes: Routes = [
 {path:'',redirectTo:'dashboard',pathMatch:'full'},
 {path:'login',component:LoginComponent,canActivate:[loginRedirectGuard]},
 {path:'dashboard',component:DashboardComponent,canActivate:[authGuard]},
 {path:'employees',component:EmployeesComponent,canActivate:[authGuard]},
 {path:'employees/new',component:NewEmployeeComponent,canActivate:[authGuard]},
 {path:'onboarding/:employeeNumber',component:OnboardingPageComponent,canActivate:[authGuard]},
 {path:'employees/:employeeNumber/onboarding',component:OnboardingPageComponent,canActivate:[authGuard]},
 {path:'employees/:employeeNumber',component:EmployeeDetailComponent,canActivate:[authGuard]},
 {path:'**',redirectTo:'dashboard'}
];
