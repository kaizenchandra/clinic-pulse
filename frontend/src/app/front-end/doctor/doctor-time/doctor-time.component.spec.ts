import {async, ComponentFixture, TestBed} from '@angular/core/testing';

import {DoctorTimeComponent} from './doctor-time.component';

describe('DoctorTimeComponent', () => {
  let component: DoctorTimeComponent;
  let fixture: ComponentFixture<DoctorTimeComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [DoctorTimeComponent]
    })
      .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DoctorTimeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
