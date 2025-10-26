import {HttpClient} from '@angular/common/http';
import {Injectable} from '@angular/core';
import {Observable} from 'rxjs';
import {CategoryDto} from './model/category.dto';
import {environment} from 'src/environments/environment';

@Injectable({providedIn: 'root'})
export class CategoryService {
  private url = environment.BASE_URL;

  constructor(private httpClient: HttpClient) {
  }

  list(): Observable<CategoryDto[]> {
    return this.httpClient.get<any>(`${this.url}/public/categories`);
  }

  search(query: string): Observable<CategoryDto[]> {
    return this.httpClient.get<CategoryDto[]>(`${this.url}/public/categories/search`, {params: {query}});
  }

}
