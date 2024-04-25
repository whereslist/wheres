import { Component, OnInit } from '@angular/core';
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

@Component({
  selector: 'account-security-information-detail',
  standalone: true,
  imports: [RouterLink, MatButtonModule, ReactiveFormsModule, FormsModule, MatFormFieldModule, MatInputModule, MatRadioModule, MatIconModule, DatePipe],
  templateUrl: './account-security-information-detail.component.html',
  styleUrls: ['../../ui/account-detail.component.css', '../../ui/account-form.component.css']
})
export class AccountSecurityInformationDetailComponent implements OnInit {
  accountSecurityDetail!: AccountSecurityDetail;

  constructor(private router: Router, private authService: AuthService, private accountService: AccountService) {
  }

  ngOnInit(): void {
    this.accountService.getAccount().subscribe(data => {
      this.accountSecurityDetail = data;
    });
  }

  goBack(): void {
    this.router.navigate(['my-account']);
  }

  formatarString(str: string): string {
    const tamanho = str.length;
    const doisPrimeiros = str.substring(0, 2);
    const doisUltimos = str.substring(tamanho - 2, tamanho);
    const cobertos = '*'.repeat(tamanho - 4);
    return doisPrimeiros + cobertos + doisUltimos;
  }
  

}
