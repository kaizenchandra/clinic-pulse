import {NgModule} from '@angular/core';
import {RouterModule, Routes} from '@angular/router';
import {PatientComponent} from './patient.component';
import {PatientHomeComponent} from './patient-home/patient-home.component';
import {ReviewBookComponent} from './review-book/review-book.component';
import {PatientGuard} from '../shared/guard/patient.guard';
import {AppointmentBookedComponent} from './appointment-booked/appointment-booked.component';
import {BookAppointmentComponent} from './book-appointment/book-appointment.component';
import {CancelAppointmentComponent} from './cancel-appointment/cancel-appointment.component';
import {PatientProfileComponent} from './patient-profile/patient-profile.component';
import {GuestGuard} from '../shared/guard/guest.guard';

const routes: Routes = [
  {
    path: '', component: PatientComponent, children: [
      {path: 'home', component: PatientHomeComponent, canActivate: [PatientGuard]},
      {path: 'review', component: ReviewBookComponent, canActivate: [GuestGuard]},
      {path: 'appointment/booked', component: AppointmentBookedComponent, canActivate: [PatientGuard]},
      {path: 'book/appointment', component: BookAppointmentComponent},
      {path: 'appointment/cancel', component: CancelAppointmentComponent, canActivate: [PatientGuard]},
      {path: 'profile', component: PatientProfileComponent, canActivate: [PatientGuard]}
    ]
  }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class PatientRoutingModule {
}
