import {Component, OnInit} from '@angular/core';
import {ActivatedRoute, Router} from "@angular/router";
import {DoctorService} from '../../shared/services/doctor.service';
import {AlertService} from '../../../shared/services/alert.service';
import * as $ from 'jquery';

@Component({
  selector: 'app-doctor-info',
  templateUrl: './doctor-info.component.html',
  styleUrls: ['./doctor-info.component.css']
})
export class DoctorInfoComponent implements OnInit {

  id: number;
  doctorInfo: any;
  dateArray = [];
  length: number = 3;
  length2: number = 3;
  isDataAvailable: boolean = false;

  constructor(
    private route: ActivatedRoute,
    private doctorService: DoctorService,
    private alertService: AlertService,
    private router: Router
  ) {
  }

  ngOnInit() {
    this.setDate();
    this.route.queryParams.subscribe(
      params => {
        this.id = params.id
      }
    )

    this.doctorService.getDoctorById(this.id).subscribe(
      (res: any) => {
        if (res.status == 200) {
          this.doctorInfo = res.body;
          this.isDataAvailable = true;
          this.ngAfterViewInit();
        } else {
          this.alertService.getErrorMessage('Doctor details not found');
        }
      },
      (err: any) => {
        this.router.navigate(['/doctor/list'], {queryParams: {field1: 'surgeon', field2: '', field3: ''}});
      }
    )
  }

  ngAfterViewInit() {
    $.getScript("assets/front-end/js/custom.js", function () {
    });
  }

  setDate() {
    for (let i = 0; i < 15; i++) {
      var todayDate = new Date();
      this.dateArray.push(new Date(todayDate.setDate(todayDate.getDate() + i)).toUTCString());
    }
  }

  showData(event, doctorTime, date, addressType) {
    for (let i = 0; i < doctorTime.appointments.length; i++) {
      if (doctorTime.appointments[i].address.isPrimary == true) {
        for (let y = 0; y < doctorTime.appointments[i].slots.length; y++) {
          if (doctorTime.appointments[i].slots[y].date == date.slice(0, 16)) {
            if (doctorTime.appointments[i].slots[y].slot_times[0].startTime == 'NA') {
              return;
            }
            if (addressType == 0) {
              this.length = doctorTime.appointments[i].slots[y].slot_times.length;
            } else {
              this.length2 = doctorTime.appointments[i].slots[y].slot_times.length;
            }
          }
        }
        setTimeout(() => {
          let height = $('.' + date.slice(5, 8)).height();
          // $('#'+date.slice(5, 8)).css("height",height + 44);
          $('.' + date.slice(5, 8)).css("height", height);
          // this.spinnerService.hide();
        }, 2000)
      }
    }
  }

  bookAppointment(time, doctorTime, date, addressType) {
    if (time.status == 'booked' || time.status == 'Not Available' || time.status == 'unavailable') {
      // this.spinnerService.hide();
      return;
    }
    var selectTime = new Date(date + ' ' + time.startTime);
    var currentTime = new Date();
    if (selectTime <= currentTime) {
      return;
    }
    let data = {};
    Object.assign(data, {'id': doctorTime.doctorId});
    Object.assign(data, {'firstName': doctorTime.firstName});
    Object.assign(data, {'lastName': doctorTime.lastName});
    Object.assign(data, {'date': date});
    Object.assign(data, {'time': time.startTime});
    Object.assign(data, {'endTime': time.endTime});
    Object.assign(data, {'addressOne': doctorTime.appointments[addressType].address.addressLine1});
    Object.assign(data, {'addressTwo': doctorTime.appointments[addressType].address.addressLine2});
    Object.assign(data, {'addressId': doctorTime.appointments[addressType].address.addressId});
    let queryParams = window.btoa(JSON.stringify(data));
    this.router.navigate(['/patient/review'], {queryParams: {queryParams}});
  }

}
