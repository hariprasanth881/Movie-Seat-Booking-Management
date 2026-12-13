import { Component, signal } from '@angular/core';
import { Confirmation } from './confirmation';
import { BookingConfirmation, Show } from './models';
import { SeatPicker } from './seat-picker';
import { ShowList } from './show-list';

type Step = 'shows' | 'seats' | 'done';

@Component({
  imports: [ShowList, SeatPicker, Confirmation],
  selector: 'app-root',
  templateUrl: './app.html',
})
export class App {
  protected readonly step = signal<Step>('shows');
  protected readonly show = signal<Show | null>(null);
  protected readonly ticket = signal<BookingConfirmation | null>(null);

  protected chooseShow(show: Show) {
    this.show.set(show);
    this.step.set('seats');
  }

  protected onBooked(ticket: BookingConfirmation) {
    this.ticket.set(ticket);
    this.step.set('done');
  }

  protected reset() {
    this.show.set(null);
    this.ticket.set(null);
    this.step.set('shows');
  }
}
