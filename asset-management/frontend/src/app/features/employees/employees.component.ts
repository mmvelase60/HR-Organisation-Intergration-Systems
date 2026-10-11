import { Component, inject } from '@angular/core';
import { AsyncPipe, NgFor } from '@angular/common';
import { ApiService } from '../../core/api.service';
import { RouterLink } from '@angular/router';
@Component({selector:'app-employees',standalone:true,imports:[AsyncPipe,NgFor,RouterLink],template:`
<section><p class="eyebrow">EMPLOYEE RECORDS</p><h1>Employees & Joiners</h1><p class="muted">HCM operational view of employee records and lifecycle status.</p><a class="button" routerLink="/employees/new">+ New Joiner</a>
<div class="panel"><table><thead><tr><th>Employee</th><th>Employee No.</th><th>Department</th><th>Join date</th><th>Status</th></tr></thead><tbody><tr *ngFor="let e of employees$ | async"><td><strong>{{e.firstName}} {{e.lastName}}</strong><small>{{e.jobTitle}}</small></td><td>{{e.employeeNumber}}</td><td>{{e.department}}</td><td>{{e.joinDate}}</td><td><span class="status">{{e.status}}</span></td></tr></tbody></table></div></section>`})
export class EmployeesComponent { private api=inject(ApiService); employees$=this.api.employees(); }
