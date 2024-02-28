import { Component } from '@angular/core';
import { FormGroup, NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from 'src/app/core/data-access/auth.service';
import { WheresLogoComponent } from 'src/app/shared/ui/wheres-logo/wheres-logo.component';
import { AccountService } from '../account.service';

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
  styleUrl: './find-account.component.css'
})
export class FindAccountComponent {
  formFindAccount!: FormGroup;
  hide = true;

  constructor(private router: Router, private formBuilder: NonNullableFormBuilder, private accountService: AccountService) {
    this.formFindAccount = this.formBuilder.group({
      username: ['']
    });
  }

  onClick(): void {
    const username = this.formFindAccount.get('username')?.value;
    this.accountService.findSecurityDetailsByUsername(username).subscribe(
      {
        next: () => {
          this.router.navigate(['/account-details']);
        },
        error: (error) => { console.log(error) }
      }
    );
  }
}
