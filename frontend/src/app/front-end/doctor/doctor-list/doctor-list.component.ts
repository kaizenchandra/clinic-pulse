import {Component, OnInit} from '@angular/core';
import {ActivatedRoute, Router} from '@angular/router';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {HomeService} from '../../shared/services/home.service';
import {AlertService} from '../../../shared/services/alert.service';
import {AppointmentService} from '../../shared/services/appointment.service';
import {InsuranceService} from '../../shared/services/insurance.service';
import {GeocoderService} from '../../shared/services/geocoder.service';
import {SearchService} from '../../shared/services/search.service';
import {NgxSpinnerService} from "ngx-spinner";

declare var $: any;

@Component({
  selector: 'app-doctor-list',
  templateUrl: './doctor-list.component.html',
  styleUrls: ['./doctor-list.component.css']
})
export class DoctorListComponent implements OnInit {

  doctorList = [];
  searchForm: FormGroup;
  doctor: any;
  dateArray = [];
  insurances = [];
  zoom: number = 13;
  zipCode = 452010;
  isOpen = true;
  length = 3;
  submitted = false;

  constructor(
    private activatedRoute: ActivatedRoute,
    private router: Router,
    private homeService: HomeService,
    private formBuilder: FormBuilder,
    private alertService: AlertService,
    private appointmentService: AppointmentService,
    private insuranceService: InsuranceService,
    private geoCoderService: GeocoderService,
    private searchService: SearchService,
    private spinnerService: NgxSpinnerService
  ) {
  }

  ngOnInit() {
    this.setDate();
    this.searchForm = this.formBuilder.group({
      field1: ['', Validators.pattern('[a-zA-Z][a-zA-Z ]+[a-zA-Z]$')],
      field2: [''],
      field3: [''],
      lat: [''],
      lng: ['']
    })
    this.activatedRoute.queryParams.subscribe(
      (params: any) => {
        let queryParams;
        try {
          queryParams = JSON.parse(window.atob(params.queryParams));
        } catch (err) {
          this.router.navigate(['/home']);
          return;
        }
        console.log(queryParams)
        if (queryParams.field1 != '') {
          this.searchForm.patchValue({
            field1: queryParams.field1,
          })
        }
        if (queryParams.field2 != '') {
          this.searchForm.patchValue({
            field2: queryParams.field2,
          })
        }
        if (queryParams.field3 != '') {
          this.searchForm.patchValue({
            field3: queryParams.field3,
          })
        }
        if (queryParams.lat != '') {
          this.searchForm.patchValue({
            lat: queryParams.lat,
          })
        }
        if (queryParams.lng != '') {
          this.searchForm.patchValue({
            lng: queryParams.lng,
          })
        }
        this.homeService.searchData(queryParams).subscribe(
          (res: any) => {
            this.doctorList = res;
          }
        )
      }
    )
    this.insuranceService.getInsurance().subscribe(
      (res: any) => {
        if (res.status == 200) {
          this.insurances = res.body;
        }
      }
    )

  }

  getDoctor(queryParams) {
    this.homeService.searchData(queryParams).subscribe(
      (res: any) => {
        this.doctorList = res;
      }
    )
  }

  ngAfterViewInit() {
    $.getScript("assets/front-end/js/custom.js", function () {
    });
  }

  //Search doctor
  onSearch() {
    this.submitted = true;
    if (this.searchForm.invalid) {
      return;
    }
    this.spinnerService.show();
    this.searchService.onSearch(this.searchForm.value);
    setTimeout(() => {
      var queryParams = this.searchService.getData();
      this.spinnerService.hide();
      if (queryParams && queryParams != 'e30=') {
        this.router.navigate(['/doctor/list'], {queryParams: {queryParams}});
      } else {
        this.spinnerService.hide();
      }
    }, 2500)
  }

  doctorDetail(doctor) {
    this.doctor = doctor;
  }

  doctorInfo(doctor) {
    this.router.navigate(['/doctor/info'], {queryParams: {id: doctor.doctorDto.doctorId}});
  }

  setDate() {
    for (let i = 0; i < 15; i++) {
      var todayDate = new Date();
      this.dateArray.push(new Date(todayDate.setDate(todayDate.getDate() + i)).toUTCString());
    }
  }

  showData(event, doctorTime, date) {
    for (let i = 0; i < doctorTime.appointments.length; i++) {
      if (doctorTime.appointments[i].address.isPrimary == true) {
        for (let y = 0; y < doctorTime.appointments[i].slots.length; y++) {
          if (doctorTime.appointments[i].slots[y].date == date.slice(0, 16)) {
            if (doctorTime.appointments[i].slots[y].slot_times[0].startTime == 'NA') {
              return;
            }
            this.length = doctorTime.appointments[i].slots[y].slot_times.length;
          }
        }
      }
    }
  }

  bookAppointment(time, doctorTime, date) {
    if (time.status == 'booked' || time.status == 'Not Available' || time.status == 'unavailable') {
      return;
    }
    var selectTime = new Date(date + ' ' + time.startTime);
    var currentTime = new Date();
    if (selectTime <= currentTime) {
      return;
    }
    $('#exampleModal').modal('hide');
    this.router.navigate(['/patient/review'], {
      queryParams: {
        id: doctorTime.doctorDto.doctorId,
        firstName: doctorTime.doctorDto.firstName,
        lastName: doctorTime.doctorDto.lastName,
        date: date,
        time: time.startTime,
        addressOne: doctorTime.address.addressLineOne,
        addressTwo: doctorTime.address.addressLineTwo,
        addressId: doctorTime.address.addressId,
        endTime: time.endTime
      }
    });
  }
}
