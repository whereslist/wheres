import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { environment } from '../../../environments/environment';
import { Observable } from 'rxjs';

export interface IngestionStats {
  totalRecords: number;
  bySource: Record<string, number>;
  overtureByStatus: Record<string, number>;
  totalMetadataItems: number;
  placesCrawled: number;
}

export interface OvertureImportRequest {
  filePath: string;
  minLat: number;
  maxLat: number;
  minLon: number;
  maxLon: number;
}

export interface OvertureImportResult {
  imported: number;
  skipped: number;
  failed: number;
}

export interface OvertureDatasetItem {
  fileName: string;
  filePath: string;
  minLat: number | null;
  maxLat: number | null;
  minLon: number | null;
  maxLon: number | null;
  sizeBytes: number | null;
  lastRelease: string | null;
  lastRun: string | null;
}

export interface BatchCrawlResult {
  crawled: number;
  extracted: number;
  failed: number;
  skipped: number;
}

export interface EventbriteSyncRequest {
  centerLat: number;
  centerLon: number;
  within: string;
  pageSize: number;
  maxPages: number;
}

export interface EventbriteSyncResult {
  imported: number;
  skipped: number;
  failed: number;
}

export interface IngestedRecord {
  id: string;
  source: string;
  externalId: string;
  entityType: string;
  entityId: string;
  status: string;
  confidenceScore: number;
  ingestedAt: string;
  updatedAt: string;
}

export interface PagedRecords {
  content: IngestedRecord[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

@Injectable({ providedIn: 'root' })
export class IngestionService {

  private readonly url = environment.BASE_URL;
  private readonly http = inject(HttpClient);

  getStats(): Observable<IngestionStats> {
    return this.http.get<IngestionStats>(`${this.url}/admin/ingestion/stats`);
  }

  // Phase 0: Overture Maps
  listOvertureDatasets(): Observable<OvertureDatasetItem[]> {
    return this.http.get<OvertureDatasetItem[]>(`${this.url}/admin/ingestion/overture/datasets`);
  }

  triggerOvertureImport(request: OvertureImportRequest): Observable<OvertureImportResult> {
    return this.http.post<OvertureImportResult>(`${this.url}/admin/ingestion/overture/import`, request);
  }

  // Phase 1: Web Scraping
  triggerBatchCrawl(batchSize: number): Observable<BatchCrawlResult> {
    const params = new HttpParams().set('batchSize', batchSize.toString());
    return this.http.post<BatchCrawlResult>(`${this.url}/admin/ingestion/webcrawl/batch`, null, { params });
  }

  // Phase 2: Eventbrite
  triggerEventbriteSync(request: EventbriteSyncRequest): Observable<EventbriteSyncResult> {
    return this.http.post<EventbriteSyncResult>(`${this.url}/admin/ingestion/eventbrite/sync`, request);
  }

  listRecords(page: number, size: number, source?: string): Observable<PagedRecords> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());
    if (source) {
      params = params.set('source', source);
    }
    return this.http.get<PagedRecords>(`${this.url}/admin/ingestion/records`, { params });
  }

  listRejections(page: number, size: number, reason?: string): Observable<PagedRecords> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());
    if (reason && reason.trim().length > 0) {
      params = params.set('reason', reason.trim());
    }
    return this.http.get<PagedRecords>(`${this.url}/admin/ingestion/rejections`, { params });
  }
}
