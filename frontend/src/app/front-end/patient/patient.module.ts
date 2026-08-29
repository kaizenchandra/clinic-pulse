import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';

import {PatientRoutingModule} from './patient-routing.module';
import {PatientComponent} from './patient.component';
import {OwlModule} from 'ngx-owl-carousel';
import {PatientHomeComponent} from './patient-home/patient-home.component';
import {ReviewBookComponent} from './review-book/review-book.component';
import {AppointmentBookedComponent} from './appointment-booked/appointment-booked.component';
import {BookAppointmentComponent} from './book-appointment/book-appointment.component';
import {CancelAppointmentComponent} from './cancel-appointment/cancel-appointment.component';
import {PatientProfileComponent} from './patient-profile/patient-profile.component';
import {PatientBannerSectionComponent} from './patient-banner-section/patient-banner-section.component';
import {AppointmentBannerSectionComponent} from './appointment-banner-section/appointment-banner-section.component';
import {RatingModule} from 'ng-starrating';
import {SpinnerModule} from '../spinner/spinner.module';

@NgModule({
  declarations: [
    PatientComponent,
    PatientHomeComponent,
    ReviewBookComponent,
    AppointmentBookedComponent,
    BookAppointmentComponent,
    CancelAppointmentComponent,
    PatientProfileComponent,
    PatientBannerSectionComponent,
    AppointmentBannerSectionComponent
  ],
  imports: [
    CommonModule,
    PatientRoutingModule,
    OwlModule,
    FormsModule,
    ReactiveFormsModule,
    RatingModule,
    SpinnerModule
  ],
  providers: []
})
export class PatientModule {
}
