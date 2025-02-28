import {Component, inject, Input, OnInit} from '@angular/core';
import {LanguageResponse} from "../../data-access/language-response";
import {LanguageService} from "../../data-access/language.service";
import {FormControl, ReactiveFormsModule} from "@angular/forms";
import {LocalStorageService} from "../../../shared/data-access/local-storage.service";
import {SharedLanguageService} from "../../../shared/data-access/shared-language.service";

@Component({
  selector: 'language-selector',
  standalone: true,
  imports: [
    ReactiveFormsModule
  ],
  templateUrl: './language-selector.component.html',
  styleUrl: './language-selector.component.css'
})
export class LanguageSelectorComponent implements OnInit {

  @Input() isLoggedIn!: boolean;

  languages: LanguageResponse[] = [];
  selectedLanguage = new FormControl('');

  private languageService = inject(LanguageService);
  private sharedLanguageService = inject(SharedLanguageService);
  private localStorageService = inject(LocalStorageService);

  ngOnInit() {
    let storedLanguage = this.localStorageService.getItem('ws_lang');
    if (!storedLanguage) {
      storedLanguage = navigator.languages ? navigator.languages[0] : navigator.language;
    }
    this.languageService.listByLanguage().subscribe(data => {
      this.languages = data;
      if (storedLanguage) {
        this.selectedLanguage.setValue(storedLanguage);
      }
    });
  }

  changeLanguage(event: any) {
    const selectedLang = event.target.value;
    this.localStorageService.setItem('ws_lang', selectedLang);
    this.languageService.changeLanguage(selectedLang).subscribe(() => {
      this.sharedLanguageService.changeLanguage(selectedLang);
    });
  }

}
