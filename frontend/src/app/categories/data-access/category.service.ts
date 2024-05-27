import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { CategoryResponse } from 'src/app/core/data-access/model/category-response';
import { environment } from 'src/environments/environment';

@Injectable({providedIn: 'root'})
export class CategoryService {
    private url = environment.BASE_URL;

    constructor(private httpClient: HttpClient) { }

    list(): Observable<CategoryResponse[]>{
        return this.httpClient.get<any>(`${this.url}/public/categories`);
    }

}