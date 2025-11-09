import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class ReportService {
  private readonly apiUrl = '/api/reports';

  constructor(private http: HttpClient) {}

  createReport(aliasName: string, data: any): Observable<any> {
    return this.http.post(`${this.apiUrl}/${aliasName}`, data);
  }
}
