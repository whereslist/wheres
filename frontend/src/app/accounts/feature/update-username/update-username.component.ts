import {Component, inject} from '@angular/core';

import {AccountService} from '../../data-access/account.service';
import {UpdateFormComponent} from "../../../shared/ui/update-form/update-form.component";

@Component({
  selector: 'update-username',
  standalone: true,
  imports: [
    UpdateFormComponent
  ],
  templateUrl: './update-username.component.html',
  styleUrls: ['../../ui/account-form.component.css']
})
export class UpdateUsernameComponent {

  private accountService = inject(AccountService);

  fetchData = () => this.accountService.getAccount();
  saveData = (data: any) => this.accountService.patchUsername(data.username);

}
