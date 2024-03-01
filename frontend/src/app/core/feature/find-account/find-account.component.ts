import { Component } from '@angular/core';
import { FormGroup, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { Router, RouterLink } from '@angular/router';
import { WheresLogoComponent } from 'src/app/shared/ui/wheres-logo/wheres-logo.component';
import { AccountSecurityDetailService } from '../../data-access/account-security-detail.service';

@Component({
  selector: 'app-find-account',
  standalone: true,
  imports: [
    MatButtonModule,
    MatIconModule,
    MatInputModule,
    MatCardModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    WheresLogoComponent,
    RouterLink
  ],
  templateUrl: './find-account.component.html',
  styleUrl: '../../../shared/ui/shared-card.css'
})
export class FindAccountComponent {
  formFindAccount!: FormGroup;

  constructor(private router: Router, private formBuilder: NonNullableFormBuilder, private accountSecurityDetailService: AccountSecurityDetailService) {
    this.formFindAccount = this.formBuilder.group({
      username: ['', Validators.required]
    });
  }

  onClick(): void {
    const username = this.formFindAccount.get('username')?.value;
    this.accountSecurityDetailService.findSecurityDetailsByUsername(username).subscribe(
      {
        next: () => {
          this.router.navigate(['/questions-validation']);
        },
        error: (error) => { console.log(error) }
      }
    );
  }
}
