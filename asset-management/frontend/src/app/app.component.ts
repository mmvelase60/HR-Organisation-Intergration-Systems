import { Component } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';
@Component({selector:'app-root',standalone:true,imports:[RouterLink,RouterOutlet],template:`
<header class="topbar"><a routerLink="/dashboard" class="brand">SITA HCM <span>Employee Lifecycle Management</span></a><nav><a routerLink="/dashboard">Dashboard</a><a routerLink="/employees">Employees</a></nav></header>
<main class="page"><router-outlet/></main>`})
export class AppComponent {}
