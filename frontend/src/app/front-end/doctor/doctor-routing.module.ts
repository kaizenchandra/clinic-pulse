import {NgModule} from '@angular/core';
import {RouterModule, Routes} from '@angular/router';
import {DoctorComponent} from './doctor.component';
import {DoctorHomeComponent} from './doctor-home/doctor-home.component';
import {DoctorListComponent} from './doctor-list/doctor-list.component';
import {DoctorInfoComponent} from './doctor-info/doctor-info.component';
import {AuthGuard} from '../shared/guard/auth-guard';
import {DoctorAppointmentComponent} from './doctor-appointment/doctor-appointment.component';
import {DoctorAvailabilityComponent} from './doctor-availability/doctor-availability.component';

const routes: Routes = [
  {
    path: '', component: DoctorComponent, children: [
      {path: 'doctor/home', component: DoctorHomeComponent, canActivate: [AuthGuard]},
      {path: 'doctor/list', component: DoctorListComponent},
      {path: 'doctor/info', component: DoctorInfoComponent},
      {path: 'doctor/availability/add', component: DoctorAvailabilityComponent, canActivate: [AuthGuard]},
      {path: 'doctor/appointment/view', component: DoctorAppointmentComponent, canActivate: [AuthGuard]}
    ]
  }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class DoctorRoutingModule {
}
