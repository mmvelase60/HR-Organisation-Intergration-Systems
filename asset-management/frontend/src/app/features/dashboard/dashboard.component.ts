import { Component, inject } from '@angular/core';
import { AsyncPipe, NgFor } from '@angular/common';
import { ApiService } from '../../core/api.service';
@Component({selector:'app-dashboard',standalone:true,imports:[AsyncPipe],template:`
<section><p class="eyebrow">HCM OPERATIONS</p><h1>Employee Lifecycle Dashboard</h1><p class="muted">Monitor joiners, onboarding and employee records from one operational view.</p>
@if(summary$ | async; as s){<div class="cards"><div class="card"><span>Total employees</span><strong>{{s.totalEmployees}}</strong></div><div class="card"><span>New joiners</span><strong>{{s.joiners}}</strong></div><div class="card"><span>Onboarding</span><strong>{{s.onboarding}}</strong></div><div class="card"><span>Active</span><strong>{{s.active}}</strong></div><div class="card"><span>Completed onboarding</span><strong>{{s.completedOnboarding}}</strong></div></div>}
<div class="panel"><h2>Employee 360</h2><p>Use the Employees view to open the HCM employee record and, in the next phase, cross-system onboarding information from Boomi.</p></div></section>`})
export class DashboardComponent { private api=inject(ApiService); summary$=this.api.dashboard(); }
