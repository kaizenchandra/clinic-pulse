import {Component, Input, OnInit} from '@angular/core';
import {Router} from '@angular/router';
import {NgxSpinnerService} from "ngx-spinner";
import * as $ from 'jquery';

@Component({
  selector: 'app-doctor-time',
  templateUrl: './doctor-time.component.html',
  styleUrls: ['./doctor-time.component.css']
})
export class DoctorTimeComponent implements OnInit {

  @Input() doctorTime: any;
  @Input() date: any;
  @Input() index: any;
  show = false;
  length = 3;

  constructor(
    private router: Router,
    private spinnerService: NgxSpinnerService
  ) {
  }

  ngOnInit() {
  }

  showData(event, doctorTime, date) {
    this.spinnerService.show();
    for (let i = 0; i < doctorTime.appointments.length; i++) {
      if (doctorTime.appointments[i].address.isPrimary == true) {
        for (let y = 0; y < doctorTime.appointments[i].slots.length; y++) {
          if (doctorTime.appointments[i].slots[y].date == date.slice(0, 16)) {
            if (doctorTime.appointments[i].slots[y].slot_times[0].startTime == 'NA') {
              this.spinnerService.hide();
              return;
            }
            this.length = doctorTime.appointments[i].slots[y].slot_times.length;
          }
        }
        setTimeout(() => {
          let height = $('.' + 'increase' + (date.slice(5, 7))).height();
          $('#' + doctorTime.doctorDto.doctorId).css("height", height + 40);
          $('.' + 'increase' + doctorTime.doctorDto.doctorId).css("height", height);
          this.spinnerService.hide();
        }, 2000)
      }
    }
  }

  bookAppointment(time, doctorTime, date) {
    if (time.status == 'booked' || time.status == 'Not Available' || time.status == 'unavailable') {
      this.spinnerService.hide();
      return;
    }
    var selectTime = new Date(date + ' ' + time.startTime);
    var currentTime = new Date();
    if (selectTime <= currentTime) {
      return;
    }
    let data = {};
    Object.assign(data, {'id': doctorTime.doctorDto.doctorId});
    Object.assign(data, {'firstName': doctorTime.doctorDto.firstName});
    Object.assign(data, {'lastName': doctorTime.doctorDto.lastName});
    Object.assign(data, {'date': date});
    Object.assign(data, {'time': time.startTime});
    Object.assign(data, {'endTime': time.endTime});
    Object.assign(data, {'addressOne': doctorTime.address.addressLineOne});
    Object.assign(data, {'addressTwo': doctorTime.address.addressLineTwo});
    Object.assign(data, {'addressId': doctorTime.address.addressId});
    let queryParams = window.btoa(JSON.stringify(data));
    this.router.navigate(['/patient/review'], {queryParams: {queryParams}});
  }

  doctorInfo(doctor) {
    this.router.navigate(['/doctor/info'], {queryParams: {id: doctor.doctorDto.doctorId}});
  }
}
