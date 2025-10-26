// src/app/features/profile/data-access/profile-state.service.ts
import {computed, inject, Injectable, signal} from '@angular/core';
import {Title} from '@angular/platform-browser';
import {catchError, EMPTY, tap} from 'rxjs';
import {NavigationService} from "../../shared/data-access/navigation.service";
import {ProfileData} from "./profile-data";
import {SharedAccountService} from "../../account/data-access/shared-account.service";

@Injectable()
export class ProfileStateService {

  private sharedAccountService = inject(SharedAccountService);
  private titleService = inject(Title);
  private navigationService = inject(NavigationService);

  private readonly _data = signal<any>(null);
  private readonly _isLoggedIn = signal<boolean>(false);
  private readonly _currentUserAlias = signal<string | null>(null);

  public readonly data = this._data.asReadonly();
  public readonly isLoggedIn = this._isLoggedIn.asReadonly();
  public readonly isCurrentUser = computed<boolean>(() => {
    return this.isLoggedIn() && this._data() && this._currentUserAlias() === this._data().aliasName;
  });
  public readonly followButtonText = computed<string>(() => {
    return this.isCurrentUser() ? 'Editar' : 'Seguir';
  });

  constructor() {
    this.sharedAccountService.user$.subscribe(user => {
      if (user) {
        this._isLoggedIn.set(true);
        this._currentUserAlias.set(user.user.aliasName);
      } else {
        this._isLoggedIn.set(false);
        this._currentUserAlias.set(null);
      }
    });
  }

  public loadProfile(aliasName: string, fetchData: ProfileData): void {
    this._data.set(null);

    fetchData.loadByAliasName(aliasName).pipe(
      tap(data => this.handleData(data)),
      catchError(() => {
        this.handleError();
        return EMPTY;
      })
    ).subscribe();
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
