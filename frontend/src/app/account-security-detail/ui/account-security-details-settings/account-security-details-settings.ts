import {Component, inject, OnInit} from '@angular/core';
import {RouterLink} from '@angular/router';
import {AccountService} from '../../../account/data-access/account.service';
import {DatePipe} from '@angular/common';
import {AccountDto} from "../../../account/data-access/model/account.dto";

@Component({
  selector: 'security-information-setting',
  standalone: true,
  imports: [
    RouterLink,
    DatePipe
  ],
  templateUrl: './account-security-details-settings.html',
  styleUrls: ['../../../account/ui/account-form.component.css']
})
export class AccountSecurityDetailsSettings implements OnInit {

  private readonly accountService: AccountService = inject(AccountService);

  public accountDto!: AccountDto;

  ngOnInit(): void {
    this.accountService.getAccount().subscribe(data => {
      this.accountDto = data;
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
