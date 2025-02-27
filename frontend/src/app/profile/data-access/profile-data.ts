import {Observable} from "rxjs";

export interface ProfileData {
  getCurrent?: () => Observable<any>;
  loadByAliasName: (aliasName: string) => Observable<any>;
  posts: {
    getPosts: (aliasName: string) => Observable<any> | null;
    getResponses: (aliasName: string) => Observable<any> | null;
    getShared: (aliasName: string) => Observable<any> | null;
  };
}
