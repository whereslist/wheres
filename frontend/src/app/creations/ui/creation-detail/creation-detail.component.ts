import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { Router, RouterLink, RouterModule } from '@angular/router';

@Component({
  selector: 'creation-detail',
  standalone: true,
  imports: [
    MatButtonModule,
    MatCardModule,
    RouterLink,
    CommonModule,
    RouterModule,
  ],
  templateUrl: './creation-detail.component.html',
  styleUrl: './creation-detail.component.css'
})
export class CreationDetailComponent {

  constructor(private router: Router) { }
  
  navigateToCreate() {
    this.router.navigate(['/create']);
  }


}
