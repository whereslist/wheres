// src/app/features/profile/ui/profile-header/profile-header.component.ts
import {Component, EventEmitter, Input, Output} from '@angular/core';
import {ProfileConfig} from '../../data-access/profile-config';
import {CommonModule} from '@angular/common';
import {ButtonComponent} from '../../../button/ui/button/button.component';
import {IsOpenComponent} from '../../../opening-hour/ui/is-open/is-open.component';

@Component({
  selector: 'app-profile-header',
  imports: [CommonModule, ButtonComponent, IsOpenComponent],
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
