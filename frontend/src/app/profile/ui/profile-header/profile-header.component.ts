// profile-header.component.ts
import {Component, EventEmitter, Input, Output} from '@angular/core';
import {ProfileConfig} from '../../data-access/profile-config';
import {ButtonComponent} from '../../../button/ui/button/button.component';
import {IsOpenComponent} from '../../../opening-hour/ui/is-open/is-open.component';
import {MatIconModule} from "@angular/material/icon";
import {CommonModule} from '@angular/common';
import {ProfilePriceRangeComponent} from "../profile-price-range/profile-price-range.component";

@Component({
  selector: 'app-profile-header',
  imports: [CommonModule, ButtonComponent, IsOpenComponent, MatIconModule, ProfilePriceRangeComponent],
  templateUrl: './profile-header.component.html',
  styleUrl: './profile-header.component.css'
})
export class ProfileHeaderComponent {
  @Input() config!: ProfileConfig;
  @Input() data: any;
  @Input() isLoggedIn: boolean = false;
  @Input() followButtonText: string = '';

  @Output() onBack = new EventEmitter<void>();
  @Output() onFollow = new EventEmitter<void>();

}
