import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject, output, signal } from '@angular/core';
import { Show } from './models';
import { TheatreService } from './theatre.service';

@Component({
  selector: 'app-show-list',
  imports: [DatePipe, CurrencyPipe],
  template: `
    <h2>Now showing</h2>
    <p class="muted">Pick a show to see the seat map.</p>

    @if (error()) {
      <p class="error">{{ error() }}</p>
    } @else if (loading()) {
      <p class="muted">Loading shows…</p>
    } @else {
      <div class="grid">
        @for (show of shows(); track show.id) {
          <article class="card show-card">
            <div class="poster">🎬</div>
            <h3>{{ show.movieTitle }}</h3>
            <p class="muted">{{ show.showTime | date: 'EEE, d MMM · h:mm a' }}</p>
            <p class="price">{{ show.price | currency: 'INR' : 'symbol' : '1.0-0' }} <small>per seat</small></p>
            <p class="seats-left" [class.low]="show.availableSeats < 15">{{ show.availableSeats }} seats left</p>
            <button class="btn primary" [disabled]="show.availableSeats === 0" (click)="selected.emit(show)">
              {{ show.availableSeats === 0 ? 'Sold out' : 'Select seats' }}
            </button>
          </article>
        }
      </div>
    }
  `,
})
export class ShowList {
  private readonly api = inject(TheatreService);

  readonly selected = output<Show>();
  protected readonly shows = signal<Show[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal('');

  constructor() {
    this.api.getShows().subscribe({
      next: (shows) => {
        this.shows.set(shows);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Cannot reach the server. Please start the backend on http://localhost:8080.');
        this.loading.set(false);
      },
    });
  }
}
