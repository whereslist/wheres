import {Component, inject, OnInit} from '@angular/core';
import {LanguageDto} from "../../data-access/model/language.dto";
import {LanguageService} from "../../data-access/language.service";
import {FormControl, ReactiveFormsModule} from "@angular/forms";
import {LocalStorageService} from "../../../shared/data-access/local-storage.service";
import {SharedLanguageService} from "../../data-access/shared-language.service";
import {TranslateService} from "@ngx-translate/core";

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
    this.translateService.use(storedLanguage);
    this.languageService.listByLanguage().subscribe(data => {
      this.languages = data;
      if (storedLanguage) {
        this.selectedLanguage.setValue(storedLanguage);
      }
    });
  }

  changeLanguage(event: any) {
    const selectedLang = event.target.value;
    this.localStorageService.setItem(this.LANG_KEY, selectedLang);
    this.translateService.use(selectedLang);
    this.languageService.selectLanguage(selectedLang).subscribe(() => {
      this.sharedLanguageService.changeLanguage(selectedLang);
    });
  }

}
