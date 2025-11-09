import {computed, inject, Injectable, signal} from '@angular/core';
import {Title} from '@angular/platform-browser';
import {catchError, EMPTY, tap} from 'rxjs';
import {NavigationService} from "../../shared/data-access/navigation.service";
import {ProfileData} from "./model/profile-data";
import {SharedAccountService} from "../../account/data-access/shared-account.service";
import {ProfileTooth} from "./model/profile-tooth.enum";

@Injectable()
export class ProfileStateService {

  private sharedAccountService = inject(SharedAccountService);
  private titleService = inject(Title);
  private navigationService = inject(NavigationService);

  readonly activePanel = signal<ProfileTooth | null>(null);

  private readonly _data = signal<any>(null);
  private readonly _currentUserAliasName = signal<string | null>(null);
  private readonly _currentFetchData = signal<ProfileData | null>(null);
  private readonly _viewedProfileAliasName = signal<string | null>(null);

  public readonly isLoggedIn = this.sharedAccountService.isLoggedIn;
  public readonly data = this._data.asReadonly();
  public readonly isCurrentUser = computed<boolean>(() => {
      if (!this.isLoggedIn() || !this._currentUserAliasName() || !this._viewedProfileAliasName()) {
        return false;
      }
      return this._currentUserAliasName() === this._viewedProfileAliasName();
    }
  );
  public readonly followButtonText = computed<string>(() => {
    return this.isCurrentUser() ? 'Editar' : 'Seguir';
  });

  constructor() {
    this.sharedAccountService.user$.subscribe(user => {
      if (user) {
        this._currentUserAliasName.set(user.user.aliasName);
      } else {
        this._currentUserAliasName.set(null);
      }
    });
  }

  public loadProfile(aliasName: string, fetchData: ProfileData): void {
    this._viewedProfileAliasName.set(aliasName);
    this._currentFetchData.set(fetchData);

    this._internalLoadProfile(aliasName, fetchData);
  }

  public reloadProfile(): void {
    const alias = this._viewedProfileAliasName();
    const fetcher = this._currentFetchData();
    if (alias && fetcher) {
      this._internalLoadProfile(alias, fetcher);
    }
  }

  public goBack(): void {
    this.navigationService.back();
  }

  public followButtonAction(): void {
    if (this.isCurrentUser()) {
      this.navigationService.navigate('/settings/my-profile');
    } else {
      this.performFollowAction();
    }
  }

  public selectPanel(panel: ProfileTooth) {
    this.activePanel.set(this.activePanel() === panel ? null : panel);
  }

  public shareProfile(): void {
    const data = this.data();
    if (!data) return;

    console.log(`Lógica para COMPARTILHAR o perfil ${data.aliasName}`);
    // Ex: Lógica com navigator.share
  }

  public favoriteProfile(): void {
    if (this.isCurrentUser() || !this.isLoggedIn()) return; // Não pode favoritar a si mesmo

    const data = this.data();
    if (!data) return;

    console.log(`Lógica para FAVORITAR o perfil ${data.aliasName}`);
    // Ex: Chamar um favoriteService.toggleFavorite(data.id)
  }

  public reportProfile(): void {
    if (this.isCurrentUser() || !this.isLoggedIn()) return; // Não pode denunciar a si mesmo

    const data = this.data();
    if (!data) return;

    console.log(`Lógica para DENUNCIAR o perfil ${data.aliasName}`);
    // Ex: Abrir um modal de denúncia
  }

  // --- Fim dos novos métodos ---

  private _internalLoadProfile(aliasName: string, fetchData: ProfileData): void {
    this._data.set(null);

    fetchData.loadByAliasName(aliasName).pipe(
      tap(data => this.handleData(data)),
      catchError(() => {
        this.handleError();
        return EMPTY;
      })
    ).subscribe();
  }

  private performFollowAction(): void {
    console.log(`Lógica para seguir o usuário ${this.data()?.aliasName} executada!`);
  }

  private handleData(data: any): void {
    this._data.set(data);
    this.titleService.setTitle(`${data.profile.name} (&${data.aliasName}) ~ Wheres`);
  }

  private handleError(): void {
    this.navigationService.navigate('/page-not-found');
  }
}
