import {Component, inject, OnInit} from '@angular/core';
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

  languages: LanguageResponse[] = [];

  private languageService = inject(LanguageService);
  private sharedLanguageService = inject(SharedLanguageService);
  private localStorageService = inject(LocalStorageService);

  ngOnInit() {
    this.languageService.listByLanguage().subscribe(data => {
      this.languages = data;
    });
  }

  changeLanguage(event: any) {
    const selectedLanguage = event.target.value;
    console.log(selectedLanguage);

    this.languageService.changeLanguage(selectedLanguage).subscribe(() => {
      this.sharedLanguageService.changeLanguage(selectedLanguage);
      this.localStorageService.setItem('ws_lang', selectedLanguage);
    });
  }

}
