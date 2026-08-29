import {Component, OnInit} from '@angular/core';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {DoctorService} from '../../shared/services/doctor.service';
import {AuthenticateService} from '../../shared/services/authenticate.service';
import {AlertService} from '../../../shared/services/alert.service';
import {CustomValidators} from '../../shared/custom-validators/custom-validators';
import * as $ from 'jquery';


@Component({
  selector: 'app-doctor-availability',
  templateUrl: './doctor-availability.component.html',
  styleUrls: ['./doctor-availability.component.css']
})

export class DoctorAvailabilityComponent implements OnInit {

  // weeek name array
  dates = [
    {id: 7, name: 'Sun'},
    {id: 1, name: 'Mon'},
    {id: 2, name: 'Tue'},
    {id: 3, name: 'Wed'},
    {id: 4, name: 'Thu'},
    {id: 5, name: 'Fri'},
    {id: 6, name: 'Sat'},
  ];
  showWeeks = [];
  availabilityForm: FormGroup;
  submitted: boolean = false;

  constructor(
    private formBuilder: FormBuilder,
    private doctorService: DoctorService,
    public authservice: AuthenticateService,
    private alertService: AlertService,
  ) {
  }

  ngOnInit() {
    this.availabilityForm = this.formBuilder.group({
      eAddressId: ['', Validators.required],
      firstDayOfWeek: ['', Validators.required],
      interval: ['', Validators.required],
      availableDays: ['', Validators.required],
      startDate: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.date, CustomValidators.isWhitespace, Validators.pattern('^(0[1-9]|1[0-9]|2[0-9]|3[0-1])-(0[1-9]|1[0-2])-((19|20)\\d\\d)$')]],
      endDate: ['', [Validators.required, CustomValidators.removeSpaces, CustomValidators.date, CustomValidators.isWhitespace, Validators.pattern('^(0[1-9]|1[0-9]|2[0-9]|3[0-1])-(0[1-9]|1[0-2])-((19|20)\\d\\d)$')]],
      startTime: ['', Validators.required],
      endTime: ['', Validators.required],
      breakStartTime: ['', Validators.required],
      breakEndTime: ['', Validators.required]
    });

  }

  ngAfterViewInit() {
    $.getScript("assets/front-end/js/custom.js", function () {
    });
  }

  // select available days
  onChange(id: any, isChecked: boolean) {
    if (isChecked) {
      this.showWeeks.push(id);
    } else {
      const index = this.showWeeks.indexOf(id);
      if (index > -1) {
        this.showWeeks.splice(index, 1);
      }
    }
    console.log(this.showWeeks);
  }

  isDateExist(id) {
    if (id) {
      return (this.showWeeks || []).includes(id);
    } else {
      return false;
    }
  }

  // add doctor availability
  onSubmit() {
    this.availabilityForm.value['availableDays'] = this.showWeeks;
    this.submitted = true;
    if (this.availabilityForm.invalid) {
      return;
    }
    this.doctorService.doctorAvailability(this.availabilityForm.value).subscribe((res: any) => {
      console.log(res);
      if (res.status == 200) {
        this.alertService.getSuccessMessage('Availability details added successfully');
        this.availabilityForm.reset();
        this.submitted = false;
      } else {
        this.alertService.getErrorMessage('Availability details not updated');
      }
    })
  }

  // reset the availability form
  onDiscard() {
    this.availabilityForm.reset();
  }
}
