// src/app/features/profile/ui/profile-body/profile-body.component.ts
import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AvatarComponent } from '../../../core/ui/avatar/avatar.component';
import {ProfileConfig} from "../../data-access/profile-config";

@Component({
  selector: 'app-profile-body',
  imports: [CommonModule, AvatarComponent],
  templateUrl: './profile-body.component.html',
  styleUrl: './profile-body.component.css' // CSS deve ser copiado
})
export class ProfileBodyComponent {
  @Input() config!: ProfileConfig;
  @Input() data: any;
}
