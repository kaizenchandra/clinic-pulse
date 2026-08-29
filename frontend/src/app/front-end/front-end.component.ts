import {Component, OnInit} from '@angular/core';
import {SpecialityService} from './shared/services/speciality.service';
import {InsuranceService} from './shared/services/insurance.service';
import * as $ from 'jquery';

@Component({
  selector: 'app-front-end',
  templateUrl: './front-end.component.html',
  styleUrls: ['./front-end.component.css']
})
export class FrontEndComponent implements OnInit {

  constructor(
    private specialityService: SpecialityService,
    private insuranceService: InsuranceService
  ) {
  }

  ngOnInit() {
    this.specialityService.getSpeciality().subscribe(
      (res: any) => {
        if (res.status == 200) {
          this.specialityService.specialities = res.body;
        }
      }
    )
  }

  ngAfterViewInit() {
    $.getScript("assets/front-end/js/custom.js", function () {
    });
  }

}
