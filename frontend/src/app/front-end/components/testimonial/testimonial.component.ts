import {Component, OnInit} from '@angular/core';


@Component({
  selector: 'app-testimonial',
  templateUrl: './testimonial.component.html',
  styleUrls: ['./testimonial.component.css']
})

export class TestimonialComponent implements OnInit {

  items = [
    {
      id: 1,
      data: 'Sed ut perspiciatis unde omnis iste natus error sit voluptatem accusantium doloremque ipsam voluptatem quia voluptas sit aspernatur aut odit aut fugitv.',
      name: 'Nettie Cross'
    },
    {
      id: 2,
      data: 'Sed ut perspiciatis unde omnis iste natus error sit voluptatem accusantium doloremque ipsam voluptatem quia voluptas sit aspernatur aut odit aut fugitv.',
      name: 'Nettie Cross'
    },
    {
      id: 3,
      data: 'Sed ut perspiciatis unde omnis iste natus error sit voluptatem accusantium doloremque ipsam voluptatem quia voluptas sit aspernatur aut odit aut fugitv.',
      name: 'Nettie Cross'
    },
    {
      id: 4,
      data: 'Sed ut perspiciatis unde omnis iste natus error sit voluptatem accusantium doloremque ipsam voluptatem quia voluptas sit aspernatur aut odit aut fugitv.',
      name: 'Nettie Cross'
    },
    {
      id: 5,
      data: 'Sed ut perspiciatis unde omnis iste natus error sit voluptatem accusantium doloremque ipsam voluptatem quia voluptas sit aspernatur aut odit aut fugitv.',
      name: 'Nettie Cross'
    },
    {
      id: 6,
      data: 'Sed ut perspiciatis unde omnis iste natus error sit voluptatem accusantium doloremque ipsam voluptatem quia voluptas sit aspernatur aut odit aut fugitv.',
      name: 'Nettie Cross'
    }
  ]

  constructor() {
  }

  ngOnInit() {
  }
}
