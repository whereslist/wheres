import {Component, Input} from '@angular/core';
import {Router, RouterLink} from '@angular/router';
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
  currentRoute: string = '';

  constructor(private router: Router) {
    this.currentRoute = this.router.url;
  }

  mustShowAboutLink(): boolean {
    return this.currentRoute !== '/' && this.currentRoute !== '/about';
  }

}
