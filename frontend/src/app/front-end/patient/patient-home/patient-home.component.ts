import {Component, OnInit} from '@angular/core';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {PatientAppointmentService} from '../../shared/services/patient-appointment.service';
import {AuthenticateService} from '../../shared/services/authenticate.service';
import {AlertService} from '../../../shared/services/alert.service';

declare var $: any;

@Component({
  selector: 'app-patient-home',
  templateUrl: './patient-home.component.html',
  styleUrls: ['./patient-home.component.css']
})

export class PatientHomeComponent implements OnInit {

  appointments = [];
  feedbackForm: FormGroup;
  appointmentId: string;
  submitted: boolean = false;
  appointmentType: string = 'UA';

  constructor(
    private appointmentService: PatientAppointmentService,
    private authService: AuthenticateService,
    private formBuilder: FormBuilder,
    private alertService: AlertService
  ) {
  }


  ngOnInit() {
    // Get Patient Details
    this.authService.getPatientInfo().subscribe(
      (res: any) => {
        if (res.status == 200) {
          this.authService.patientDetails = res.body;
        }
      }
    )

    // Call the Upcoming Appointments
    this.getAppointment(this.appointmentType);

    // Created a feedback form
    this.feedbackForm = this.formBuilder.group({
      feedback: ['', [Validators.required, Validators.pattern("[a-zA-Z][a-zA-Z '.,-]+[a-zA-Z.]$"), Validators.maxLength(150)]]
    })
  }

  // Get the Upcoming Appointments
  getAppointment(data) {
    this.appointmentType = data;
    this.appointments = [];
    this.appointmentService.getAppointment(data).subscribe(
      (res: any) => {
        if (res.status == 200) {
          this.appointments = res.body
        }
      }
    )
  }

  // Get the past appointments
  pastAppointment(data) {
    this.appointmentType = data;
    this.appointments = [];
    this.appointmentService.getAppointment(data).subscribe(
      (res: any) => {
        if (res.status == 200) {
          this.appointments = res.body
        }
      }
    )
  }

  // Submit the Rating of particular doctor
  onRate($event, appointmentId) {
    let ratingObj = {
      appointmentId: appointmentId,
      rating: event.target['title']
    }
    this.appointmentService.rating(ratingObj).subscribe(
      (res: any) => {
        if (res.status == 200) {
          this.alertService.getSuccessMessage('Rating added successfully');
        }
      }
    )
  }

  // Get the appointment Id
  getAppointmentId(id) {
    this.appointmentId = id;
  }

  // Submit the feedback of doctor
  onSubmit() {
    this.submitted = true;
    if (this.feedbackForm.invalid) {
      return;
    }
    let reviewObj = {
      feedback: this.feedbackForm.value.feedback,
      appointmentId: this.appointmentId
    }
    this.appointmentService.feedback(reviewObj).subscribe(
      (res: any) => {
        if (res.status == 200) {
          this.alertService.getSuccessMessage('Feedback added sucessfully');
          this.feedbackForm.reset();
          this.submitted = false;
          $('#feedbackModal').modal('hide');
          if (this.appointmentType == 'UA') {
            this.getAppointment(this.appointmentType);
          } else {
            this.pastAppointment(this.appointmentType);
          }
        }
      }
    )
  }
}
