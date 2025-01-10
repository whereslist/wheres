import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ProfilePostListComponent } from './profile-post-list.component';

describe('ProfilePostListComponent', () => {
  let component: ProfilePostListComponent;
  let fixture: ComponentFixture<ProfilePostListComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ProfilePostListComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ProfilePostListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
