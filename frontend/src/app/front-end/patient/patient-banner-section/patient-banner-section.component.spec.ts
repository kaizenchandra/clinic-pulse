import {async, ComponentFixture, TestBed} from '@angular/core/testing';

import {PatientBannerSectionComponent} from './patient-banner-section.component';

describe('PatientBannerSectionComponent', () => {
  let component: PatientBannerSectionComponent;
  let fixture: ComponentFixture<PatientBannerSectionComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [PatientBannerSectionComponent]
    })
      .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PatientBannerSectionComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
