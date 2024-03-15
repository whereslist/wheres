import { Component, OnInit } from '@angular/core';
import { FormGroup, FormsModule, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from 'src/app/core/data-access/auth.service';
import { AccountService } from '../../data-access/account.service';
import { MatIconModule } from '@angular/material/icon';
import { MatRadioModule } from '@angular/material/radio';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatButtonModule } from '@angular/material/button';
import { AccountSecurityDetail } from 'src/app/core/data-access/account-security-detail';
import { DatePipe } from '@angular/common';

@Component({
  selector: 'update-security-info',
  standalone: true,
  imports: [RouterLink, MatButtonModule, ReactiveFormsModule, FormsModule, MatFormFieldModule, MatInputModule, MatRadioModule, MatIconModule, DatePipe],
  templateUrl: './account-security-info-detail.component.html',
  styleUrls: ['../account-detail.component.css', '../account-form.component.css']
})
export class AccountSecurityInfoDetailComponent implements OnInit {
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

}
