$(document).ready(function () {

  // fixed header js
  $(window).scroll(function () {
    if ($(this).scrollTop() > 5) {
      $(".header-section").addClass("schrink");
    } else {
      $(".header-section").removeClass("schrink");
    }
  });
  /*----------------------------------------------------*/

  /*    mobile menu
  /*----------------------------------------------------*/

  function Mainbx() {
    var menu = $('.header-right');
    $('#mobile-menu').click(function (e) {
      $('.header-right').css({"opacity": "1", "visibility": "visible"});
      $("body").addClass("overflowHidden");
    });

    $('#close-menu').click(function (e) {
      $('.header-right').css({"opacity": "0", "visibility": "hidden"});
      $("body").removeClass("overflowHidden");
    });
    $(window).resize(function (e) {
      var width = $(window).width();
      if (width >= 767) {
        menu.removeAttr('style');
      }
    });

  }//mainbx

  Mainbx();
  $(window).resize(function (e) {
    Mainbx();
  });

  /*----------------------------------------------------*/
  /*    JQUERY UI WIDGET FUNCTION
  /*----------------------------------------------------*/

  $(function () {
    $("#datepicker").datepicker({minDate: 0});
    $("#datepicker2").datepicker({minDate: 0});
    $("#datepicker3").datepicker({minDate: 0});
    $("#datepicker4").datepicker({minDate: 0});
    $("#datepicker5").datepicker({minDate: 0});
    $("#datepicker6").datepicker({minDate: 0});
  });

  $("#select-visitors").selectmenu();
  $("#select-visitors2").selectmenu();
  $("#select-visitors3").selectmenu();
  $("#select-visitors4").selectmenu();
  $("#select-visitors5").selectmenu();
  $("#select-visitors6").selectmenu();
  $("#select-visitors7").selectmenu();
  $("#select-visitors8").selectmenu();
  $("#select-visitors9").selectmenu();
  $("#select-visitors10").selectmenu();
  $("#select-visitors11").selectmenu();
  $("#select-visitors12").selectmenu();
  $("#select-visitors13").selectmenu();
  $("#select-visitors14").selectmenu();
  $("#select-visitors18").selectmenu();


  $(".testimonial-slider .owl-carousel").owlCarousel({
    loop: true,
    margin: 30,
    dots: true,
    nav: false,
    navText: ["<i class='fa fa-angle-left'></i>", "<i class='fa fa-angle-right'></i>"],
    autoplay: false,
    autoPlaySpeed: 2000,
    responsive: {
      0: {
        items: 1,
        nav: false,
        margin: 15,
      },
      481: {
        items: 1,
        margin: 15,
      },
      600: {
        items: 2,
        margin: 15,
      },
      768: {
        items: 2
      },
      980: {
        items: 2
      },
      1200: {
        items: 2
      }
    }
  });

  $(".calendar1").owlCarousel({
    loop: true,
    margin: 0,
    dots: true,
    nav: true,
    navText: ["<i class='fa fa-angle-left'></i>", "<i class='fa fa-angle-right'></i>"],
    autoplay: false,
    autoPlaySpeed: 2000,
    responsive: {
      0: {
        items: 3,
        nav: true,
        margin: 0,
      },
      481: {
        items: 3,
        margin: 0,
      },
      600: {
        items: 3,
        margin: 0,
      },
      768: {
        items: 3
      },
      980: {
        items: 3
      },
      1200: {
        items: 3
      }
    }
  });

  $(".calendar2").owlCarousel({
    loop: true,
    margin: 0,
    dots: true,
    nav: true,
    navText: ["<i class='fa fa-angle-left'></i>", "<i class='fa fa-angle-right'></i>"],
    autoplay: false,
    autoPlaySpeed: 2000,
    responsive: {
      0: {
        items: 3,
        nav: true,
        margin: 0,
      },
      481: {
        items: 3,
        margin: 0,
      },
      600: {
        items: 3,
        margin: 0,
      },
      768: {
        items: 3
      },
      980: {
        items: 3
      },
      1200: {
        items: 3
      }
    }
  });

  $(".calendar3").owlCarousel({
    loop: true,
    margin: 0,
    dots: true,
    nav: true,
    navText: ["<i class='fa fa-angle-left'></i>", "<i class='fa fa-angle-right'></i>"],
    autoplay: false,
    autoPlaySpeed: 2000,
    responsive: {
      0: {
        items: 3,
        nav: true,
        margin: 0,
      },
      481: {
        items: 3,
        margin: 0,
      },
      600: {
        items: 3,
        margin: 0,
      },
      768: {
        items: 3
      },
      980: {
        items: 3
      },
      1200: {
        items: 3
      }
    }
  });

  /* testimonial owl js */


  /* add class on body */

  $('.carousel').carousel({
    interval: 8000
  })


  /* add class on body */
});

/* testimonial owl js */
