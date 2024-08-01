import { Component, OnInit, inject } from '@angular/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from 'src/app/core/data-access/auth.service';
import { AccountService } from '../../data-access/account.service';
import { MatIconModule } from '@angular/material/icon';
import { MatRadioModule } from '@angular/material/radio';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatButtonModule } from '@angular/material/button';
import { DatePipe } from '@angular/common';
import { AccountSecurityDetail } from '../../data-access/model/account-security-detail';
import { NavigationService } from 'src/app/shared/data-access/navigation.service';

@Component({
  selector: 'security-information-form',
  standalone: true,
  imports: [
    RouterLink,
    MatButtonModule,
    ReactiveFormsModule,
    FormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatRadioModule,
    MatIconModule,
    DatePipe
  ],
  templateUrl: './security-information-form.component.html',
  styleUrls: ['../../ui/account-form.component.css']
})
export class SecurityInformationFormComponent implements OnInit {
  accountSecurityDetail!: AccountSecurityDetail;
  private navigationService = inject(NavigationService);

  constructor(private router: Router, private authService: AuthService, private accountService: AccountService) {
  }

  ngOnInit(): void {
    this.accountService.getAccount().subscribe(data => {
      this.accountSecurityDetail = data;
    });
  }

  goBack(): void {
    return this.navigationService.goBack();
  }

  hideString(str: string): string {
    const length = str.length;
    const first = str.substring(0, 1);
    const last = str.substring(length - 1, length);
    const hided = '*'.repeat(length - 2);
    return first + hided + last;
  }

}
