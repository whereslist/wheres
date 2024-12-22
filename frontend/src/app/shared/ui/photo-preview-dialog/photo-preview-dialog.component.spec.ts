import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PhotoPreviewDialogComponent } from './photo-preview-dialog.component';

describe('PhotoPreviewDialogComponent', () => {
  let component: PhotoPreviewDialogComponent;
  let fixture: ComponentFixture<PhotoPreviewDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PhotoPreviewDialogComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(PhotoPreviewDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
