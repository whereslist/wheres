import {Component, inject, OnInit} from '@angular/core';
import {RouterLink} from '@angular/router';
import {AccountService} from '../../data-access/account.service';
import {AccountDto} from '../../data-access/model/account.dto';
import {TranslateModule} from '@ngx-translate/core';

@Component({
  selector: 'app-account-setting',
  imports: [
    RouterLink,
    TranslateModule
  ],
  templateUrl: './account-settings.component.html',
})
export class AccountSettingsComponent implements OnInit {

  private accountService = inject(AccountService);

  account!: AccountDto;

  ngOnInit(): void {
    this.accountService.getAccount().subscribe(data => {
      this.account = data;
    });
  }

}
