import {async, ComponentFixture, TestBed} from '@angular/core/testing';

import {AppointmentBookedComponent} from './appointment-booked.component';

describe('AppointmentBookedComponent', () => {
  let component: AppointmentBookedComponent;
  let fixture: ComponentFixture<AppointmentBookedComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [AppointmentBookedComponent]
    })
      .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AppointmentBookedComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
