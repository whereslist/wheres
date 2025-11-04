import {Observable} from "rxjs";

export interface ProfileData {
  getCurrent?: () => Observable<any>;
  loadByAliasName: (aliasName: string) => Observable<any>;
}
