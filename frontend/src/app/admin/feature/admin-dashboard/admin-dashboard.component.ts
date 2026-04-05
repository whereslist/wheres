import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatTableModule } from '@angular/material/table';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatChipsModule } from '@angular/material/chips';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatDividerModule } from '@angular/material/divider';
import { MatTooltipModule } from '@angular/material/tooltip';
import {
  IngestionService,
  IngestionStats,
  IngestedRecord,
  OvertureDatasetItem,
  OvertureImportResult,
  BatchCrawlResult,
  EventbriteSyncResult
} from '../../data-access/ingestion.service';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatInputModule,
    MatFormFieldModule,
    MatTableModule,
    MatPaginatorModule,
    MatProgressBarModule,
    MatChipsModule,
    MatSelectModule,
    MatSnackBarModule,
    MatDividerModule,
    MatTooltipModule
  ],
  templateUrl: './admin-dashboard.component.html',
  styleUrl: './admin-dashboard.component.css'
})
export class AdminDashboardComponent implements OnInit {

  private ingestionService = inject(IngestionService);
  private snackBar = inject(MatSnackBar);

  stats = signal<IngestionStats | null>(null);
  records = signal<IngestedRecord[]>([]);
  rejections = signal<IngestedRecord[]>([]);
  totalRecords = signal(0);
  totalRejections = signal(0);
  pageSize = signal(10);
  pageIndex = signal(0);
  rejectionPageSize = signal(10);
  rejectionPageIndex = signal(0);
  sourceFilter = signal<string>('');
  rejectionReasonFilter = signal<string>('');

  importing = signal(false);
  lastImportResult = signal<OvertureImportResult | null>(null);
  crawling = signal(false);
  lastCrawlResult = signal<BatchCrawlResult | null>(null);
  syncingEventbrite = signal(false);
  lastEventbriteResult = signal<EventbriteSyncResult | null>(null);
  loadingStats = signal(true);
  loadingRecords = signal(true);
  loadingRejections = signal(true);
  loadingOvertureDatasets = signal(false);
  overtureDatasets = signal<OvertureDatasetItem[]>([]);

  // Overture import form
  importForm = {
    filePath: 'data/overture/aspen_places.geojson',
    minLat: 39.17,
    maxLat: 39.22,
    minLon: -106.85,
    maxLon: -106.75
  };

  // Web crawl form
  crawlBatchSize = 50;

  // Eventbrite sync form
  eventbriteForm = {
    centerLat: -23.5505,
    centerLon: -46.6333,
    within: '50km',
    pageSize: 50,
    maxPages: 5
  };

  displayedColumns = ['source', 'externalId', 'entityType', 'status', 'ingestedAt'];
  rejectionColumns = ['reason', 'entityType', 'status', 'confidenceScore', 'ingestedAt'];

  ngOnInit() {
    this.loadOvertureDatasets();
    this.loadStats();
    this.loadRecords();
    this.loadRejections();
  }

  loadOvertureDatasets() {
    this.loadingOvertureDatasets.set(true);
    this.ingestionService.listOvertureDatasets().subscribe({
      next: (datasets) => {
        this.overtureDatasets.set(datasets);
        this.loadingOvertureDatasets.set(false);

        const current = datasets.find(d => d.filePath === this.importForm.filePath);
        if (current) {
          this.applyDatasetBBox(current);
        } else if (datasets.length > 0) {
          this.selectOvertureDataset(datasets[0].filePath);
        }
      },
      error: () => {
        this.loadingOvertureDatasets.set(false);
        this.snackBar.open('Failed to load Overture datasets', 'OK', { duration: 3000 });
      }
    });
  }

  selectOvertureDataset(filePath: string) {
    const selected = this.overtureDatasets().find(d => d.filePath === filePath);
    if (!selected) {
      return;
    }
    this.importForm.filePath = selected.filePath;
    this.applyDatasetBBox(selected);
  }

  private applyDatasetBBox(dataset: OvertureDatasetItem) {
    if (dataset.minLat != null) this.importForm.minLat = dataset.minLat;
    if (dataset.maxLat != null) this.importForm.maxLat = dataset.maxLat;
    if (dataset.minLon != null) this.importForm.minLon = dataset.minLon;
    if (dataset.maxLon != null) this.importForm.maxLon = dataset.maxLon;
  }

  getSelectedOvertureDataset(): OvertureDatasetItem | undefined {
    return this.overtureDatasets().find(d => d.filePath === this.importForm.filePath);
  }

  loadStats() {
    this.loadingStats.set(true);
    this.ingestionService.getStats().subscribe({
      next: (stats) => {
        this.stats.set(stats);
        this.loadingStats.set(false);
      },
      error: () => {
        this.loadingStats.set(false);
        this.snackBar.open('Failed to load stats', 'OK', { duration: 3000 });
      }
    });
  }

  loadRecords() {
    this.loadingRecords.set(true);
    const source = this.sourceFilter() || undefined;
    this.ingestionService.listRecords(this.pageIndex(), this.pageSize(), source).subscribe({
      next: (page) => {
        this.records.set(page.content);
        this.totalRecords.set(page.totalElements);
        this.loadingRecords.set(false);
      },
      error: () => {
        this.loadingRecords.set(false);
        this.snackBar.open('Failed to load records', 'OK', { duration: 3000 });
      }
    });
  }

  onPageChange(event: PageEvent) {
    this.pageIndex.set(event.pageIndex);
    this.pageSize.set(event.pageSize);
    this.loadRecords();
  }

  onSourceFilterChange(source: string) {
    this.sourceFilter.set(source);
    this.pageIndex.set(0);
    this.loadRecords();
  }

  loadRejections() {
    this.loadingRejections.set(true);
    const reason = this.rejectionReasonFilter() || undefined;
    this.ingestionService.listRejections(this.rejectionPageIndex(), this.rejectionPageSize(), reason).subscribe({
      next: (page) => {
        this.rejections.set(page.content);
        this.totalRejections.set(page.totalElements);
        this.loadingRejections.set(false);
      },
      error: () => {
        this.loadingRejections.set(false);
        this.snackBar.open('Failed to load rejections', 'OK', { duration: 3000 });
      }
    });
  }

  onRejectionPageChange(event: PageEvent) {
    this.rejectionPageIndex.set(event.pageIndex);
    this.rejectionPageSize.set(event.pageSize);
    this.loadRejections();
  }

  onRejectionReasonChange(reason: string) {
    this.rejectionReasonFilter.set(reason);
    this.rejectionPageIndex.set(0);
    this.loadRejections();
  }

  extractRejectionReason(externalId: string): string {
    const match = externalId?.match(/reason=([a-zA-Z0-9_\-]+)/);
    return match?.[1] ?? 'unknown';
  }

  triggerImport() {
    this.importing.set(true);
    this.lastImportResult.set(null);

    this.ingestionService.triggerOvertureImport({
      filePath: this.importForm.filePath,
      minLat: this.importForm.minLat,
      maxLat: this.importForm.maxLat,
      minLon: this.importForm.minLon,
      maxLon: this.importForm.maxLon
    }).subscribe({
      next: (result) => {
        this.lastImportResult.set(result);
        this.importing.set(false);
        this.snackBar.open(
          `Import complete: ${result.imported} imported, ${result.skipped} skipped, ${result.failed} failed`,
          'OK',
          { duration: 5000 }
        );
        this.loadStats();
        this.loadRecords();
      },
      error: (err) => {
        this.importing.set(false);
        this.snackBar.open('Import failed: ' + (err.error?.message || err.message), 'OK', { duration: 5000 });
      }
    });
  }

  triggerBatchCrawl() {
    this.crawling.set(true);
    this.lastCrawlResult.set(null);

    this.ingestionService.triggerBatchCrawl(this.crawlBatchSize).subscribe({
      next: (result) => {
        this.lastCrawlResult.set(result);
        this.crawling.set(false);
        this.snackBar.open(
          `Crawl complete: ${result.crawled} crawled, ${result.extracted} extracted, ${result.failed} failed`,
          'OK',
          { duration: 5000 }
        );
        this.loadStats();
      },
      error: (err) => {
        this.crawling.set(false);
        this.snackBar.open('Crawl failed: ' + (err.error?.message || err.message), 'OK', { duration: 5000 });
      }
    });
  }

  triggerEventbriteSync() {
    this.syncingEventbrite.set(true);
    this.lastEventbriteResult.set(null);

    this.ingestionService.triggerEventbriteSync({
      centerLat: this.eventbriteForm.centerLat,
      centerLon: this.eventbriteForm.centerLon,
      within: this.eventbriteForm.within,
      pageSize: this.eventbriteForm.pageSize,
      maxPages: this.eventbriteForm.maxPages
    }).subscribe({
      next: (result) => {
        this.lastEventbriteResult.set(result);
        this.syncingEventbrite.set(false);
        this.snackBar.open(
          `Eventbrite sync complete: ${result.imported} imported, ${result.skipped} skipped, ${result.failed} failed`,
          'OK',
          { duration: 5000 }
        );
        this.loadStats();
        this.loadRecords();
      },
      error: (err) => {
        this.syncingEventbrite.set(false);
        this.snackBar.open('Eventbrite sync failed: ' + (err.error?.message || err.message), 'OK', { duration: 5000 });
      }
    });
  }

  getSourceKeys(): string[] {
    const s = this.stats();
    return s ? Object.keys(s.bySource) : [];
  }

  getStatusKeys(): string[] {
    const s = this.stats();
    return s ? Object.keys(s.overtureByStatus) : [];
  }
}
