import {Component, OnInit} from '@angular/core';
import {ActivatedRoute, Router} from '@angular/router';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {InsuranceService} from '../../shared/services/insurance.service';
import {AlertService} from '../../../shared/services/alert.service';
import {AuthenticateService} from '../../shared/services/authenticate.service';
import {AppointmentService} from '../../shared/services/appointment.service';
import {NgxSpinnerService} from "ngx-spinner";

@Component({
  selector: 'app-review-book',
  templateUrl: './review-book.component.html',
  styleUrls: ['./review-book.component.css']
})
export class ReviewBookComponent implements OnInit {

  reviewForm: FormGroup;
  insurances = [];
  doctor_id: number;
  doctorFirstName: any;
  doctorLastName: any;
  date: any;
  addressOne: any;
  addressTwo: any;
  submitted: boolean = false;
  time: any;
  addressId: string;
  endTime: any;

  constructor(
    private insuranceService: InsuranceService,
    private activatedRoute: ActivatedRoute,
    private router: Router,
    private formBuilder: FormBuilder,
    private alertService: AlertService,
    public authService: AuthenticateService,
    private appointmentService: AppointmentService,
    private spinnerService: NgxSpinnerService
  ) {
  }

  ngOnInit() {
    this.insuranceService.getInsurance().subscribe(
      (res: any) => {
        if (res.status == 200) {
          this.insurances = res.body;
        }
      }
    )
    this.activatedRoute.queryParams.subscribe(
      params => {
        let queryParams;
        try {
          queryParams = JSON.parse(window.atob(params.queryParams));
        } catch (err) {
          this.router.navigate(['/home']);
          return;
        }
        this.doctor_id = queryParams.id;
        this.doctorFirstName = queryParams.firstName;
        this.doctorLastName = queryParams.lastName;
        this.date = queryParams.date;
        this.addressOne = queryParams.addressOne;
        this.addressTwo = queryParams.addressTwo;
        this.time = queryParams.time;
        this.addressId = queryParams.addressId;
        this.endTime = queryParams.endTime;
      }
    )
    this.reviewForm = this.formBuilder.group({
      eInsuranceId: ['', Validators.required],
      memberId: [''],
      purpose: ['', Validators.required],
      startTime: [this.time],
      appointmentDate: [this.date],
      eAddressId: [this.addressId]
    })
  }

  doctorPage() {
    this.router.navigate(['/doctor/info'], {queryParams: {id: this.doctor_id}});
  }

  onSubmit() {
    this.submitted = true;
    if (this.reviewForm.invalid) {
      return;
    }
    let userRole = JSON.parse(localStorage.getItem('role'));
    if (localStorage.getItem('currentUser') && userRole.role == 'PATIENT') {
      this.spinnerService.show();
      this.appointmentService.bookAppointment(this.reviewForm.value).subscribe(
        (res: any) => {
          if (res.status == 200) {
            this.spinnerService.hide();
            this.router.navigate(['patient/appointment/booked'], {
              queryParams: {
                firstName: this.doctorFirstName,
                lastName: this.doctorLastName,
                date: this.date,
                time: this.time,
                eBookingId: res.body.eBookingId,
                endTime: this.endTime
              }
            });
          }
        }
      )
    } else {
      this.alertService.getErrorMessage('Please login to book an appointment');
    }
  }

  signIn() {
    this.submitted = true;
    if (this.reviewForm.invalid) {
      return;
    }
    this.router.navigate(['/patient/book/appointment'], {
      queryParams: {
        firstName: this.doctorFirstName,
        lastName: this.doctorLastName,
        date: this.date,
        time: this.time,
        eInsuranceId: this.reviewForm.value.eInsuranceId,
        memberId: this.reviewForm.value.memberId,
        purpose: this.reviewForm.value.purpose,
        eaddressId: this.addressId,
        addressOne: this.addressOne,
        addressTwo: this.addressTwo,
        endTime: this.endTime
      }
    });
  }
}
