import {Component, OnInit} from '@angular/core';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {Router} from '@angular/router';
import {HomeService} from '../shared/services/home.service';
import {SpecialityService} from '../shared/services/speciality.service';
import {InsuranceService} from '../shared/services/insurance.service';
import {SearchService} from '../shared/services/search.service';
import {NgxSpinnerService} from "ngx-spinner";
import * as $ from 'jquery';

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.css']
})
export class HomeComponent implements OnInit {

  searchForm: FormGroup;
  insurances = [];
  submitted = false;

  constructor(
    private formBuilder: FormBuilder,
    private homeService: HomeService,
    private router: Router,
    private specialityService: SpecialityService,
    private insuranceService: InsuranceService,
    private searchService: SearchService,
    private spinnerService: NgxSpinnerService
  ) {
  }

  ngOnInit() {
    this.searchForm = this.formBuilder.group({
      field1: ['', Validators.pattern('[a-zA-Z][a-zA-Z ]+[a-zA-Z]$')],
      field2: [''],
      field3: ['']
    })
    this.insuranceService.getInsurance().subscribe(
      (res: any) => {
        if (res.status == 200) {
          this.insurances = res.body;
        }
      }
    )
  }

  //Search doctor by Specialities, doctor name, ZipCode and Insurance
  onSearch() {
    this.submitted = true;
    if (this.searchForm.invalid) {
      return;
    }
    this.spinnerService.show();
    this.searchService.onSearch(this.searchForm.value);
    setTimeout(() => {
      var queryParams = this.searchService.getData();
      if (queryParams && queryParams != 'e30=') {
        this.spinnerService.hide();
        this.router.navigate(['/doctor/list'], {queryParams: {queryParams}});
      } else {
        this.spinnerService.hide();
      }
    }, 2500)
  }

  ngAfterViewInit() {
    $.getScript("assets/front-end/js/custom.js", function () {
    });
  }
}
