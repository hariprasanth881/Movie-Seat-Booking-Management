import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, input, output } from '@angular/core';
import { BookingConfirmation } from './models';

@Component({
  selector: 'app-confirmation',
  imports: [DatePipe, CurrencyPipe],
  template: `
    <div class="ticket">
      <div class="ticket-head">
        <span class="tick">✓</span>
        <h2>Booking confirmed!</h2>
        <p class="muted">Thank you, {{ ticket().customerName }}. Show this ticket at the entrance.</p>
      </div>
      <div class="ticket-body">
        <div><small>Movie</small><strong>{{ ticket().movieTitle }}</strong></div>
        <div><small>Date &amp; time</small><strong>{{ ticket().showTime | date: 'EEE, d MMM · h:mm a' }}</strong></div>
        <div>
          <small>Seats</small>
          <strong>
            @for (seat of ticket().seats; track seat) {
              <span class="chip">{{ seat }}</span>
            }
          </strong>
        </div>
        <div><small>Amount paid</small><strong>{{ ticket().totalAmount | currency: 'INR' : 'symbol' : '1.0-0' }}</strong></div>
        <div><small>Booking ID</small><strong>#{{ ticket().bookingId }}</strong></div>
      </div>
    </div>
    <p class="center"><button class="btn primary" (click)="again.emit()">Book more tickets</button></p>
  `,
})
export class Confirmation {
  readonly ticket = input.required<BookingConfirmation>();
  readonly again = output<void>();
}
