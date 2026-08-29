import {Component, Input, OnInit} from '@angular/core';

@Component({
  selector: 'app-banner-section',
  templateUrl: './banner-section.component.html',
  styleUrls: ['./banner-section.component.css']
})
export class BannerSectionComponent implements OnInit {

  @Input() title: string;

  constructor() {
  }

  ngOnInit() {
    console.log(this.title);
  }

}
