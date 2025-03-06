import { ComponentFixture, TestBed } from '@angular/core/testing';

import { OpeningHourListComponent } from './opening-hour-list.component';

describe('OpeningHourListComponent', () => {
  let component: OpeningHourListComponent;
  let fixture: ComponentFixture<OpeningHourListComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [OpeningHourListComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(OpeningHourListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
