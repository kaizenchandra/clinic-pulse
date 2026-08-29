import {Component, OnInit} from '@angular/core';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {ActivatedRoute, Router} from '@angular/router';
import {PatientService} from '../../shared/services/patient.service';
import {AlertService} from '../../../shared/services/alert.service';
import * as $ from 'jquery';

@Component({
  selector: 'app-cancel-appointment',
  templateUrl: './cancel-appointment.component.html',
  styleUrls: ['./cancel-appointment.component.css']
})

export class CancelAppointmentComponent implements OnInit {

  check: boolean = false;
  cancelAppoinmentForm: FormGroup;
  submitted: boolean = false;
  eBookingId: any;
  checkReason: boolean = false;

  constructor(
    private patientService: PatientService,
    private alertService: AlertService,
    private formBuilder: FormBuilder,
    private activatedRoute: ActivatedRoute,
    private router: Router
  ) {
  }

  ngOnInit() {
    this.activatedRoute.queryParams.subscribe(
      params => {
        this.eBookingId = params.eBookingId;
      }
    )
    this.cancelAppoinmentForm = this.formBuilder.group({
      eBookingId: [this.eBookingId],
      purpose: ['', Validators.required],
      otherReason: ['']
    })
  }

  checkTrue() {

    this.check = true;
  }

  checkFalse() {
    this.cancelAppoinmentForm.patchValue({
      otherReason: ''
    })
    this.check = false;
  }

  //cancel patient appointment
  cancelAppoinment() {
    this.submitted = true;
    if (this.cancelAppoinmentForm.invalid) {
      return;
    }
    if (this.cancelAppoinmentForm.value.otherReason == '' && this.check == true) {
      return;
    }
    this.patientService.cancelAppoinment(this.cancelAppoinmentForm.value).subscribe((res: any) => {
      if (res.status == 200) {
        this.alertService.getSuccessMessage('Appointment cancel successfully');
        this.router.navigate(['/doctor/list']);
        this.submitted = false;
        this.cancelAppoinmentForm.reset();
      }
    })
  }

  ngAfterViewInit() {
    $.getScript("assets/front-end/js/custom.js", function () {
    });
  }
}
