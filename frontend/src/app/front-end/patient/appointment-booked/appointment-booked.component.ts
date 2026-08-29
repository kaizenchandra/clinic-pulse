import {Component, OnInit} from '@angular/core';
import {ActivatedRoute, Router} from '@angular/router';
import {AlertService} from '../../../shared/services/alert.service';
import Swal from 'sweetalert2/dist/sweetalert2.js';
import {AuthenticateService} from '../../shared/services/authenticate.service'
import {GoogleCalendarService} from '../../shared/services/google-calendar.service';

declare const loadPicker: any;

@Component({
  selector: 'app-appointment-booked',
  templateUrl: './appointment-booked.component.html',
  styleUrls: ['./appointment-booked.component.css']
})
export class AppointmentBookedComponent implements OnInit {

  doctorFirstName: any;
  doctorLastName: any;
  date: any;
  time: any;
  eBookingId: string;
  endTime: any;

  constructor(
    private activatedRoute: ActivatedRoute,
    private alertService: AlertService,
    private router: Router,
    private authenticateService: AuthenticateService,
    private service: GoogleCalendarService
  ) {
  }

  ngOnInit() {
    this.activatedRoute.queryParams.subscribe(
      params => {
        this.doctorFirstName = params.firstName;
        this.doctorLastName = params.lastName;
        this.date = params.date;
        this.time = params.time;
        this.eBookingId = params.eBookingId;
        this.endTime = params.endTime;
      }
    )
    this.getPatientInfo();
  }

  cancelAppointment() {
    Swal.fire({
      title: 'Are you want to cancel the appointment?',
      icon: 'warning',
      showCancelButton: true,
      confirmButtonText: 'Yes',
      cancelButtonText: 'Cancel'
    }).then((result) => {
      if (result.value) {
        this.router.navigate(['/patient/appointment/cancel'], {queryParams: {eBookingId: this.eBookingId}});
      }
    })
  }

  getPatientInfo() {
    this.authenticateService.getPatientInfo().subscribe(
      (res: any) => {
        if (res.status == 200) {
          this.authenticateService.patientDetails = res.body;
        }
      }
    )
  }

  addEvent() {
    let sendData = {
      client_id: '312456411033-i1lmlluqs0h747krkc0os5oal0hbjlcf.apps.googleusercontent.com',
      "end": {
        dateTime: new Date(this.date + ' ' + this.endTime).toISOString()
      },
      "start": {
        dateTime: new Date(this.date + ' ' + this.time).toISOString()
      },
      summary: "Appointment Booked",
      "description": "Your appointment is scheduled with Dr. " + this.doctorFirstName + ' ' + this.doctorLastName
    }
    loadPicker(sendData);
  }
}
