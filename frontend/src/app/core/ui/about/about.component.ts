import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { WheresLogoComponent } from 'src/app/shared/ui/wheres-logo/wheres-logo.component';

@Component({
  selector: 'about',
  standalone: true,
  imports: [WheresLogoComponent, RouterLink],
  templateUrl: './about.component.html',
  styleUrl: './about.component.css'
})
export class AboutComponent {

}
