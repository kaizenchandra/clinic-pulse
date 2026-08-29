import {async, ComponentFixture, TestBed} from '@angular/core/testing';

import {AppointmentBannerSectionComponent} from './appointment-banner-section.component';

describe('AppointmentBannerSectionComponent', () => {
  let component: AppointmentBannerSectionComponent;
  let fixture: ComponentFixture<AppointmentBannerSectionComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [AppointmentBannerSectionComponent]
    })
      .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AppointmentBannerSectionComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
