import {Component, OnInit, ViewChild} from '@angular/core';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import timeGrigPlugin from '@fullcalendar/timegrid';
import {OptionsInput} from '@fullcalendar/core';
import dayGridPlugin from '@fullcalendar/daygrid';
import interactionPlugin from '@fullcalendar/interaction';
import {CalendarComponent} from 'ng-fullcalendar';
import {AuthenticateService} from '../../shared/services/authenticate.service';
import {DoctorAppointmentService} from '../../shared/services/doctor-appointment.service';
import {AlertService} from '../../../shared/services/alert.service';
import {CustomValidators} from '../../shared/custom-validators/custom-validators';
import Swal from 'sweetalert2/dist/sweetalert2.js';

declare var $: any;

@Component({
  selector: 'app-doctor-appointment',
  templateUrl: './doctor-appointment.component.html',
  styleUrls: ['./doctor-appointment.component.css']
})
export class DoctorAppointmentComponent implements OnInit {

  calendarEvents = [];
  eventLimit = true;
  removeAppointment = {};
  bookedDetailForm: FormGroup;
  addressId: any;
  options: OptionsInput;
  eventsModel: any;
  @ViewChild('fullcalendar', {static: false}) fullcalendar: CalendarComponent;

  constructor(
    public authService: AuthenticateService,
    private appointmentService: DoctorAppointmentService,
    private alertService: AlertService,
    private formBuilder: FormBuilder
  ) {
  }

  ngOnInit() {
    this.options = {
      editable: true,
      eventLimit: 5,
      header: {
        left: 'prev,next today myCustomButton',
        center: 'title',
        right: 'dayGridMonth,timeGridWeek,timeGridDay'
      },
      plugins: [dayGridPlugin, timeGrigPlugin, interactionPlugin]
    };
    this.bookedDetailForm = this.formBuilder.group({
      bookingId: [''],
      patientName: [''],
      date: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.date, CustomValidators.isWhitespace, Validators.pattern('^(0[1-9]|1[0-9]|2[0-9]|3[0-1])-(0[1-9]|1[0-2])-((19|20)\\d\\d)$')]],
      insurancePlan: [''],
      reason: [''],
      startTime: ['', [Validators.required, Validators.pattern('(([0-1][0-9]):([0-5][0-9]) ([AaPp][Mm]))')]],
    })
  }

  ngAfterViewInit() {
    $.getScript("assets/front-end/js/custom.js", function () {
    });
  }

  getAppointment(event) {
    if (event.target != undefined) {
      this.addressId = event.target.value;
    }
    this.appointmentService.getAppointments(this.addressId).subscribe(
      (res: any) => {
        this.calendarEvents = [];
        for (let i = 0; i < res.body.length; i++) {
          for (let z = 0; z < res.body[i].slot_times.length; z++) {
            this.calendarEvents.push({
              title: res.body[i].slot_times[z].status,
              start: res.body[i].slot_times[z].startTime,
              end: res.body[i].slot_times[z].endTime,
              booking_id: res.body[i].slot_times[z].booking_id
            });
          }
        }
        this.calendarEvents = this.calendarEvents.map((oneAppointment) => {
          if (oneAppointment.title == 'booked' || oneAppointment.title == "lunch") {
            return Object.assign({
              title: oneAppointment.title,
              start: oneAppointment.start,
              end: oneAppointment.end,
              color: 'red',
              booking_id: oneAppointment.booking_id
            })
          } else {
            return Object.assign({title: oneAppointment.title, start: oneAppointment.start, end: oneAppointment.end})
          }
        });
      }
    )
  }

  handleDateClick(event) {
    console.log(event);
  }

  handleEventDrop(event) {
    console.log(event);
  }

  eventClick(event) {
    if (event.event._def.title == 'available') {
      let startDate = new Date(event.event.start);
      let date = startDate.getDate() + "-" + startDate.getMonth() + 1 + "-" + startDate.getFullYear();
      let startTime = this.pad(startDate.getHours()) + ':' + this.pad(startDate.getMinutes());
      let endDate = new Date(event.event.end);
      let endTime = this.pad(endDate.getHours()) + ':' + this.pad(endDate.getMinutes());
      Object.assign(this.removeAppointment, {
        'date': date,
        'startTime': startTime,
        'endTime': endTime,
        'eAddressId': this.addressId
      });
      $('#delete').modal('show');
    } else if (event.event._def.title == 'booked') {
      this.appointmentService.getDetails(event.event.extendedProps.booking_id).subscribe(
        (res: any) => {
          if (res.status == 200) {
            this.bookedDetailForm.patchValue({
              patientName: res.body.patientName,
              date: res.body.date,
              insurancePlan: res.body.insurancePlan,
              reason: res.body.reason,
              startTime: res.body.startTime,
              bookingId: event.event.extendedProps.booking_id
            })
            $('#appointmentModal').modal('show');
          }
        }
      )

    }
  }

  deleteAvailability() {
    this.appointmentService.deleteAvailability(this.removeAppointment).subscribe(
      (res: any) => {
        if (res.status == 200) {
          this.getAppointment(this.addressId);
          this.alertService.getSuccessMessage('Availability deleted successfully');
        }
      }
    )
  }

  pad(data) {
    return (data < 10) ? '0' + data : data;
  }

  deleteBookedAppointment() {
    Swal.fire({
      title: 'Are you sure, you want to delete this appointment?',
      icon: 'warning',
      showCancelButton: true,
      confirmButtonText: 'Delete',
      cancelButtonText: 'Cancel'
    }).then((result) => {
      if (result.value) {
        this.appointmentService.deleteBooked(this.bookedDetailForm.value.bookingId).subscribe(
          (res: any) => {
            // console.log(res);
            // if(res.status == 200) {
            $('#appointmentModal').modal('hide');
            this.alertService.getSuccessMessage('Appointment Deleted Successfully');
            this.getAppointment(this.addressId);
            // }
          }
        )
      } else {
        $('#appointmentModal').modal('hide');
      }
    })

  }

  updateBookedAppointment() {
    if (this.bookedDetailForm.invalid) {
      return;
    }
    let data = this.bookedDetailForm.value.startTime.slice(0, 2);
    if (String(data) == '00') {
      this.alertService.getErrorMessage('Hour must be greater than 00');
      return;
    }
    Swal.fire({
      title: 'Are you sure, you want to update this appointment?',
      icon: 'warning',
      showCancelButton: true,
      confirmButtonText: 'Update',
      cancelButtonText: 'Cancel'
    }).then((result) => {
      if (result.value) {
        this.bookedDetailForm.value['eAddressId'] = this.addressId;
        this.appointmentService.updateBooked(this.bookedDetailForm.value).subscribe(
          (res: any) => {
            if (res.status == 200) {
              $('#appointmentModal').modal('hide');
              this.alertService.getSuccessMessage('Appointment updated successfully');
              this.getAppointment(this.addressId);
            }
          }
        )
      } else {
        $('#appointmentModal').modal('hide');
      }
    })
  }
}
