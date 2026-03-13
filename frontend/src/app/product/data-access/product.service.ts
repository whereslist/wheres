import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from 'src/environments/environment';
import { PageModel } from '../../shared/data-access/page.model';
import { HttpParams } from '@angular/common/http';
import { CreateProductDto, ProductResponse, ProductSummary, UpdateProductDto } from './model/product.model';

@Injectable({ providedIn: 'root' })
export class ProductService {

  private readonly url = environment.BASE_URL;
  private readonly http = inject(HttpClient);

  getBySlug(slug: string): Observable<ProductResponse> {
    return this.http.get<ProductResponse>(`${this.url}/public/products/${slug}`);
  }

  getByOwner(ownerAlias: string, page: number, size: number, filters?: any): Observable<PageModel<ProductSummary>> {
    let params = new HttpParams()
      .set('ownerAlias', ownerAlias)
      .set('page', String(page))
      .set('size', String(size));
    if (filters) {
      Object.keys(filters).forEach(key => {
        const val = filters[key];
        if (val !== undefined && val !== null && val !== '') {
          params = params.set(key, String(val));
        }
      });
    }
    return this.http.get<PageModel<ProductSummary>>(`${this.url}/public/products`, { params });
  }

  getMyProducts(page: number, size: number): Observable<PageModel<ProductResponse>> {
    return this.http.get<PageModel<ProductResponse>>(
      `${this.url}/auth/products/mine?page=${page}&size=${size}`
    );
  }

  search(query: string, page: number, size: number): Observable<PageModel<ProductSummary>> {
    const q = query ? `&q=${encodeURIComponent(query)}` : '';
    return this.http.get<PageModel<ProductSummary>>(
      `${this.url}/public/products?page=${page}&size=${size}${q}`
    );
  }

  create(dto: CreateProductDto): Observable<ProductResponse> {
    return this.http.post<ProductResponse>(`${this.url}/auth/products`, dto);
  }

  update(slug: string, dto: UpdateProductDto): Observable<ProductResponse> {
    return this.http.put<ProductResponse>(`${this.url}/auth/products/${slug}`, dto);
  }

  delete(slug: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/auth/products/${slug}`);
  }

  changeStatus(slug: string, status: 'ACTIVE' | 'SOLD' | 'PAUSED'): Observable<ProductResponse> {
    return this.http.patch<ProductResponse>(`${this.url}/auth/products/${slug}/status`, { status });
  }

  uploadPhoto(slug: string, file: File): Observable<ProductResponse> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post<ProductResponse>(`${this.url}/auth/products/${slug}/photos`, formData);
  }

  reorderPhotos(slug: string, order: number[]): Observable<ProductResponse> {
    return this.http.patch<ProductResponse>(`${this.url}/auth/products/${slug}/photos/reorder`, { order });
  }

  removePhotoByIndex(slug: string, index: number): Observable<ProductResponse> {
    return this.http.delete<ProductResponse>(`${this.url}/auth/products/${slug}/photos/${index}`);
  }

  incrementView(slug: string): Observable<void> {
    return this.http.post<void>(`${this.url}/public/products/${slug}/view`, null);
  }
}
