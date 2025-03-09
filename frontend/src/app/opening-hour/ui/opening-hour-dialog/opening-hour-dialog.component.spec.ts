import { ComponentFixture, TestBed } from '@angular/core/testing';

import { OpeningHourDialogComponent } from './opening-hour-dialog.component';

describe('OpeningHourDialogComponent', () => {
  let component: OpeningHourDialogComponent;
  let fixture: ComponentFixture<OpeningHourDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [OpeningHourDialogComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(OpeningHourDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
