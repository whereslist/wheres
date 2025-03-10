import {Component, inject, OnInit} from '@angular/core';
import {RouterLink} from '@angular/router';
import {AccountService} from '../../../accounts/data-access/account.service';
import {AccountResponse} from '../../../accounts/data-access/model/account-response';

@Component({
  selector: 'account-settings',
  standalone: true,
  imports: [
    RouterLink
  ],
  templateUrl: './account-settings.component.html',
  styleUrl: '../../../accounts/ui/account-form.component.css'
})
export class AccountSettingsComponent implements OnInit {

  private accountService = inject(AccountService);

  account!: AccountResponse;

  ngOnInit(): void {
    this.accountService.getAccountDetails().subscribe(data => {
      this.account = data;
    });
  }

}
