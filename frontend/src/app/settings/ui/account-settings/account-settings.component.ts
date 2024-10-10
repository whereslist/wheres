import {Component, inject, OnInit} from '@angular/core';
import {RouterLink} from '@angular/router';
import {AccountService} from '../../data-access/account.service';
import {AccountResponse} from '../../data-access/model/account-response';

@Component({
  selector: 'account-settings',
  standalone: true,
  imports: [
    RouterLink
  ],
  templateUrl: './account-settings.component.html',
  styleUrl: '../../ui/account-form.component.css'
})
export class AccountSettingsComponent implements OnInit {

  private accountService = inject(AccountService);

  account!: AccountResponse;

  constructor() {
  }

  ngOnInit(): void {
    this.accountService.getAccount().subscribe(data => {
      this.account = data;
    });
  }

}
