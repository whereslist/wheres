import {Component, Input} from '@angular/core';
import {MatIconModule} from "@angular/material/icon";
import { ThemePalette } from '@angular/material/core';

@Component({
  selector: 'app-icon',
  imports: [
    MatIconModule
  ],
  templateUrl: './icon.component.html',
  styleUrl: './icon.component.css'
})
export class IconComponent {
  @Input() name?: string;
  @Input() fontSet: string = 'material-icons-outlined';
  @Input() svgIcon?: string;
  @Input() color?: ThemePalette;
  @Input() inline: boolean = false;
}
