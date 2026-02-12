import { Component, inject, OnInit } from '@angular/core';
import { LanguageDto } from "../../data-access/model/language.dto";
import { LanguageService } from "../../data-access/language.service";
import { FormControl, ReactiveFormsModule } from "@angular/forms";
import { LocalStorageService } from "../../../shared/data-access/local-storage.service";
import { SharedLanguageService } from "../../data-access/shared-language.service";
import { TranslateService } from "@ngx-translate/core";

@Component({
  selector: 'app-language-selector',
  imports: [
    ReactiveFormsModule
  ],
  templateUrl: './language-selector.component.html',
  styleUrl: './language-selector.component.css'
})
export class LanguageSelectorComponent implements OnInit {

  languages: LanguageDto[] = [];
  selectedLanguage = new FormControl('');

  private readonly LANG_KEY = 'ws_lang';

  private languageService = inject(LanguageService);
  private sharedLanguageService = inject(SharedLanguageService);
  private localStorageService = inject(LocalStorageService);
  private translateService = inject(TranslateService);

  ngOnInit() {
    let storedLanguage = this.localStorageService.getItem(this.LANG_KEY);
    if (!storedLanguage) {
      storedLanguage = navigator.languages ? navigator.languages[0] : navigator.language;
    }
    // use base language for translate (avoid missing regional files)
    const langForTranslate = storedLanguage.split('-')[0];
    this.translateService.use(langForTranslate);
    this.languageService.listByLanguage().subscribe(data => {
      this.languages = data;
      if (storedLanguage) {
        this.selectedLanguage.setValue(storedLanguage);
      }
    });
  }

  changeLanguage(event: any) {
    const selectedLang = event.target.value;
    // store full code (e.g. pt-BR) so selectors and backend remain consistent
    this.localStorageService.setItem(this.LANG_KEY, selectedLang);
    // mark that the user explicitly chose a language on this device
    this.localStorageService.setItem(this.LANG_KEY + '_explicit', 'true');
    const selectedForTranslate = selectedLang.split('-')[0];
    this.translateService.use(selectedForTranslate);
    this.languageService.selectLanguage(selectedLang).subscribe(() => {
      this.sharedLanguageService.changeLanguage(selectedLang);
    });
  }

}
