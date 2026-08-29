import {Component, OnInit} from '@angular/core';
import {ActivatedRoute, Router} from '@angular/router';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {CustomValidators} from '../../shared/custom-validators/custom-validators';
import {AuthenticateService} from '../../shared/services/authenticate.service';
import {AlertService} from '../../../shared/services/alert.service';
import {AppointmentService} from '../../shared/services/appointment.service';
import {NgxSpinnerService} from "ngx-spinner";
import {AuthService, FacebookLoginProvider, GoogleLoginProvider} from 'angular-6-social-login';

@Component({
  selector: 'app-book-appointment',
  templateUrl: './book-appointment.component.html',
  styleUrls: ['./book-appointment.component.css']
})
export class BookAppointmentComponent implements OnInit {

  doctor_id: number;
  doctorFirstName: any;
  doctorLastName: any;
  date: any;
  addressOne: any;
  addressTwo: any;
  time: any;
  purpose: any;
  eInsuranceId: any;
  memberId: any;
  firstName: any;
  lastName: any;
  email: any;
  phoneNumber: any;
  password: any;
  confirmPassword: any;
  dob: any;
  gender: any;
  addressId: string;
  endTime: any;
  bookAppoinmentForm: FormGroup;
  submitted: boolean = false;

  constructor(
    private activatedRoute: ActivatedRoute,
    private formBuilder: FormBuilder,
    private authService: AuthenticateService,
    private alertService: AlertService,
    private appointmentService: AppointmentService,
    private router: Router,
    private spinnerService: NgxSpinnerService,
    private socialAuthService: AuthService
  ) {
  }

  ngOnInit() {
    this.activatedRoute.queryParams.subscribe(params => {
      this.doctor_id = params.id;
      this.doctorFirstName = params.firstName;
      this.doctorLastName = params.lastName;
      this.date = params.date;
      this.addressOne = params.addressOne;
      this.addressTwo = params.addressTwo;
      this.time = params.time;
      this.addressId = params.eaddressId;
      this.purpose = params.purpose;
      this.eInsuranceId = params.eInsuranceId;
      this.memberId = params.memberId;
      this.endTime = params.endTime;
    });

    this.bookAppoinmentForm = this.formBuilder.group({
      firstName: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.isWhitespace,
        Validators.pattern('[a-zA-Z]+'), Validators.maxLength(10)]],
      lastName: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.isWhitespace,
        Validators.pattern('[a-zA-Z]+'), Validators.maxLength(10)]],
      email: ['', [Validators.required, Validators.email, Validators.maxLength(50),
        Validators.pattern("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"), CustomValidators.removeSpaces, CustomValidators.isWhitespace]],
      phoneNumber: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.isWhitespace,
        Validators.minLength(10), Validators.maxLength(16), Validators.pattern('[0-9]+')]],
      password: ['', [Validators.required, Validators.minLength(6), Validators.pattern("^(?=.*?[A-Z])(?=.*?[a-z])(?=.*?[0-9])(?=.*?[#?!@$%^&*-]).{6,}$"), CustomValidators.removeSpaces,
        CustomValidators.isWhitespace, Validators.maxLength(16)]],
      confirmPassword: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.isWhitespace]],
      dob: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.validateDOB, CustomValidators.isWhitespace, Validators.pattern('^(0[1-9]|1[0-9]|2[0-9]|3[0-1])-(0[1-9]|1[0-2])-((19|20)\\d\\d)$')]],
      gender: [null, [Validators.required, CustomValidators.removeSpaces]],
      check: ['', [Validators.required, Validators.pattern('true')]]
    }, {
      validator: CustomValidators.passwordMatchValidator,
    });

  }

  // book appointment of patient
  onSubmit() {
    this.submitted = true;
    if (this.bookAppoinmentForm.invalid) {
      return;
    }
    let data = {
      'appointment': {
        appointmentDate: this.date,
        eAddressId: this.addressId,
        eInsuranceId: this.eInsuranceId,
        memberId: this.memberId,
        purpose: this.purpose,
        startTime: this.time
      },
      'guestPatient': {
        firstName: this.bookAppoinmentForm.value.firstName,
        lastName: this.bookAppoinmentForm.value.lastName,
        email: this.bookAppoinmentForm.value.email,
        phoneNumber: this.bookAppoinmentForm.value.phoneNumber,
        password: this.bookAppoinmentForm.value.password,
        confirmPassword: this.bookAppoinmentForm.value.confirmPassword,
        dob: this.bookAppoinmentForm.value.dob,
        gender: this.bookAppoinmentForm.value.gender
      }
    }
    this.spinnerService.show();
    this.authService.bookAppointment(data).subscribe((res: any) => {
      if (res.status == 200) {
        this.spinnerService.hide();
        this.router.navigate(['/patient/appointment/booked'], {
          queryParams: {
            firstName: this.doctorFirstName,
            lastName: this.doctorLastName,
            date: this.date,
            time: this.time,
            eBookingId: res.body.eBookingId,
            endTime: this.endTime
          }
        });
        this.submitted = false;
        this.bookAppoinmentForm.reset();
      }
    });
  }

  socialSignIn(socialPlatform: string) {
    let socialPlatformProvider;
    if (socialPlatform == "facebook") {
      socialPlatformProvider = FacebookLoginProvider.PROVIDER_ID;
    } else if (socialPlatform == "google") {
      socialPlatformProvider = GoogleLoginProvider.PROVIDER_ID;
    }
    this.socialAuthService.signIn(socialPlatformProvider).then((res) => {
      let data = {
        'appointment': {
          appointmentDate: this.date,
          eAddressId: this.addressId,
          eInsuranceId: this.eInsuranceId,
          memberId: this.memberId,
          purpose: this.purpose,
          startTime: this.time
        },
        name: res.name,
        email: res.email,
        imageUrl: res.image,
      }
      this.spinnerService.show();
      this.authService.socialBookAppointment(data).subscribe(
        (res: any) => {
          if (res.status == 200) {
            this.spinnerService.hide();
            this.router.navigate(['/patient/appointment/booked'], {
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
    })
  }
}
