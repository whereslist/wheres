import {Component, inject, OnInit} from '@angular/core';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {RouterLink} from '@angular/router';
import {AccountService} from '../../../accounts/data-access/account.service';
import {MatIconModule} from '@angular/material/icon';
import {MatRadioModule} from '@angular/material/radio';
import {MatInputModule} from '@angular/material/input';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatButtonModule} from '@angular/material/button';
import {DatePipe} from '@angular/common';
import {AccountSecurityDetail} from '../../../accounts/data-access/model/account-security-detail';

@Component({
  selector: 'security-information-settings',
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
  templateUrl: './security-information-settings.component.html',
  styleUrls: ['../../../accounts/ui/account-form.component.css']
})
export class SecurityInformationSettingsComponent implements OnInit {

  accountSecurityDetail!: AccountSecurityDetail;

  private readonly accountService: AccountService = inject(AccountService);

  ngOnInit(): void {
    this.accountService.getAccountDetails().subscribe(data => {
      this.accountSecurityDetail = data;
    });
  }

  hideString(str: string): string {
    const length = str.length;
    const first = str.substring(0, 1);
    const last = str.substring(length - 1, length);
    const hided = '*'.repeat(length - 2);
    return first + hided + last;
  }

}
