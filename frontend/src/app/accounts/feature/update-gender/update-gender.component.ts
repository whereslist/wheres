import {Component, inject} from '@angular/core';
import {AccountService} from '../../data-access/account.service';
import {AccountSecurityDetailService} from '../../data-access/account-secury-detail.service';
import {UpdateFormComponent} from "../../../shared/ui/update-form/update-form.component";

@Component({
  selector: 'update-gender',
  standalone: true,
  imports: [
    UpdateFormComponent
  ],
  templateUrl: './update-gender.component.html',
  styleUrl: './update-gender.component.css'
})
export class UpdateGenderComponent {

  private accountService: AccountService = inject(AccountService);
  private accountSecurityDetailService: AccountSecurityDetailService = inject(AccountSecurityDetailService);

  fetchGenderData = () => this.accountService.getAccount();
  saveGenderData = (data: any) => this.accountSecurityDetailService.patchGender(data);

}

