// src/app/features/profile/data-access/profile-state.service.ts
import {computed, inject, Injectable, signal} from '@angular/core';
import {Title} from '@angular/platform-browser';
import {catchError, EMPTY, of, tap} from 'rxjs';
import {NavigationService} from "../../shared/data-access/navigation.service";
import {ProfileData} from "./profile-data";
import {SharedAccountService} from "../../account/data-access/shared-account.service";
import {Panel} from "./profile-panel.enum";
import {PlaceService} from "../../place/data-access/place.service";
import {ReviewResponseDto} from "../../review/data-access/model/review-response.dto";

@Injectable()
export class ProfileStateService {

  private sharedAccountService = inject(SharedAccountService);
  private placeService = inject(PlaceService);
  private titleService = inject(Title);
  private navigationService = inject(NavigationService);

  readonly activePanel = signal<Panel | null>(null);

  private readonly _data = signal<any>(null);
  private readonly _isLoggedIn = signal<boolean>(false);
  private readonly _currentAliasName = signal<string | null>(null);
  private readonly _currentFetchData = signal<ProfileData | null>(null);
  private readonly _currentUserReview = signal<ReviewResponseDto | null>(null);

  public readonly currentUserReview = this._currentUserReview.asReadonly();
  public readonly hasCurrentUserReview = computed<boolean>(() => !!this._currentUserReview());
  public readonly data = this._data.asReadonly();
  public readonly isLoggedIn = this._isLoggedIn.asReadonly();
  public readonly isCurrentUser = computed<boolean>(() => {
    return this.isLoggedIn() && this._data() && this._currentAliasName() === this._data().aliasName;
  });
  public readonly followButtonText = computed<string>(() => {
    return this.isCurrentUser() ? 'Editar' : 'Seguir';
  });

  constructor() {
    this.sharedAccountService.user$.subscribe(user => {
      if (user) {
        this._isLoggedIn.set(true);
        this._currentAliasName.set(user.user.aliasName);
      } else {
        this._isLoggedIn.set(false);
        this._currentAliasName.set(null);
      }
    });
  }

  public loadProfile(aliasName: string, fetchData: ProfileData): void {
    this._currentAliasName.set(aliasName);
    this._currentFetchData.set(fetchData);

    this._internalLoadProfile(aliasName, fetchData);
  }


  public reloadProfile(): void {
    const alias = this._currentAliasName();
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

  public selectPanel(panel: Panel) {
    this.activePanel.set(this.activePanel() === panel ? null : panel);
  }

  private _internalLoadProfile(aliasName: string, fetchData: ProfileData): void {
    this._data.set(null);
    this._currentUserReview.set(null);

    fetchData.loadByAliasName(aliasName).pipe(
      tap(data => this.handleData(data)),
      catchError(() => {
        this.handleError();
        return EMPTY;
      })
    ).subscribe();

    if (this.isLoggedIn()) {
      this.placeService.getReviewForCurrentUser(aliasName).pipe(
        catchError(() => of(null))
      ).subscribe(review => {
        this._currentUserReview.set(review);
      });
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
