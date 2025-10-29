// profile-body.component.ts
import {Component, Input} from '@angular/core';
import {AvatarComponent} from '../../../core/ui/avatar/avatar.component';
import {ProfileConfig} from "../../data-access/profile-config";
import {MatIconModule} from "@angular/material/icon";
import { CommonModule } from '@angular/common';
import {ProfileSummaryReviewComponent} from "../profile-summary-review/profile-summary-review.component"; // <-- IMPORTADO

@Component({
  selector: 'app-profile-body',
  // ADICIONADO CommonModule
  imports: [CommonModule, AvatarComponent, MatIconModule, ProfileSummaryReviewComponent],
  templateUrl: './profile-body.component.html',
  styleUrl: './profile-body.component.css'
})
export class ProfileBodyComponent {
  @Input() config!: ProfileConfig;
  @Input() data: any;

}
