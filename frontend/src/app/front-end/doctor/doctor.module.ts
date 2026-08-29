import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {AgmCoreModule} from '@agm/core';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
// import { FullCalendarModule } from '@fullcalendar/angular';
import {DoctorRoutingModule} from './doctor-routing.module';
import {DoctorComponent} from './doctor.component';
import {DoctorHomeComponent} from './doctor-home/doctor-home.component';
import {AuthGuard} from '../shared/guard/auth-guard';
import {DoctorListComponent} from './doctor-list/doctor-list.component';
import {DoctorInfoComponent} from './doctor-info/doctor-info.component';
import {DoctorModalComponent} from './doctor-modal/doctor-modal.component';
import {DoctorAppointmentComponent} from './doctor-appointment/doctor-appointment.component';
import {DoctorAvailabilityComponent} from './doctor-availability/doctor-availability.component';
import {environment} from '../../../environments/environment';
import {Select2Module} from "ng-select2-component";
import {DoctorTimeComponent} from './doctor-time/doctor-time.component';
import {RatingModule} from 'ng-starrating';
import {SpinnerModule} from '../spinner/spinner.module';
import {FullCalendarModule} from 'ng-fullcalendar';

@NgModule({
  declarations: [
    DoctorComponent,
    DoctorHomeComponent,
    DoctorListComponent,
    DoctorInfoComponent,
    DoctorModalComponent,
    DoctorAppointmentComponent,
    DoctorAvailabilityComponent,
    DoctorTimeComponent,
  ],
  imports: [
    CommonModule,
    DoctorRoutingModule,
    FormsModule,
    ReactiveFormsModule,
    FullCalendarModule,
    Select2Module,
    RatingModule,
    SpinnerModule,
    AgmCoreModule.forRoot({
      apiKey: environment.mapAPI
    })
  ],
  providers: [AuthGuard]
})
export class DoctorModule {
}
