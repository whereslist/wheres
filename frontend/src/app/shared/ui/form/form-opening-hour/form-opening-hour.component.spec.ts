import { ComponentFixture, TestBed } from '@angular/core/testing';

import { FormOpeningHourComponent } from './form-opening-hour.component';

describe('FormOpeningHourComponent', () => {
  let component: FormOpeningHourComponent;
  let fixture: ComponentFixture<FormOpeningHourComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [FormOpeningHourComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(FormOpeningHourComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
