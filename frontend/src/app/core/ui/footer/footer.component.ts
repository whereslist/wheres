import {Component, Input} from '@angular/core';
import { RouterLink } from '@angular/router';
import {LanguageSelectorComponent} from "../../../language/feature/language-selector/language-selector.component";

@Component({
  selector: 'footer',
  standalone: true,
    imports: [
      RouterLink,
      LanguageSelectorComponent],
  templateUrl: './footer.component.html',
  styleUrl: './footer.component.css'
})
export class FooterComponent {

  @Input() isLoggedIn!: boolean;

}
