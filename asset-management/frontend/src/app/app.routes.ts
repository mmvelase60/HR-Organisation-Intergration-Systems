import { Routes } from '@angular/router';
import { DashboardComponent } from './features/dashboard/dashboard.component';
import { EmployeesComponent } from './features/employees/employees.component';
import { NewEmployeeComponent } from './features/employees/new-employee.component';
export const routes: Routes = [
 {path:'',redirectTo:'dashboard',pathMatch:'full'},
 {path:'dashboard',component:DashboardComponent},
 {path:'employees',component:EmployeesComponent},
 {path:'employees/new',component:NewEmployeeComponent},
 {path:'**',redirectTo:'dashboard'}
];
