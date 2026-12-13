import { HttpErrorResponse } from '@angular/common/http';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, input, output, signal } from '@angular/core';
import { BookingConfirmation, Seat, Show } from './models';
import { TheatreService } from './theatre.service';

const MAX_SEATS = 6;
const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

@Component({
  selector: 'app-seat-picker',
  imports: [DatePipe, CurrencyPipe],
  template: `
    <button class="link" (click)="back.emit()">← All shows</button>
    <h2>{{ show().movieTitle }}</h2>
    <p class="muted">{{ show().showTime | date: 'EEEE, d MMMM · h:mm a' }}</p>

    <div class="layout">
      <section class="card">
        <div class="screen">SCREEN</div>
        <div class="seat-map">
          @for (row of rows(); track row.label) {
            <div class="seat-row">
              <span class="row-label">{{ row.label }}</span>
              @for (seat of row.seats; track seat.id) {
                <button
                  type="button"
                  class="seat"
                  [class.booked]="seat.booked"
                  [class.selected]="isSelected(seat)"
                  [class.aisle]="seat.seatNumber === 5"
                  [disabled]="seat.booked"
                  [attr.aria-label]="'Seat ' + label(seat)"
                  (click)="toggle(seat)">
                  {{ seat.seatNumber }}
                </button>
              }
            </div>
          }
        </div>
        <div class="legend">
          <span><i class="seat mini"></i> Available</span>
          <span><i class="seat mini selected"></i> Your pick</span>
          <span><i class="seat mini booked"></i> Taken</span>
        </div>
      </section>

      <aside class="card summary">
        <h3>Your booking</h3>
        @if (selectedSeats().length === 0) {
          <p class="muted">Tap seats on the map (max {{ maxSeats }}).</p>
        } @else {
          <p class="chosen">
            @for (seat of selectedSeats(); track seat.id) {
              <span class="chip">{{ label(seat) }}</span>
            }
          </p>
          <p class="total">{{ total() | currency: 'INR' : 'symbol' : '1.0-0' }}</p>
        }

        <label>Your name
          <input #nameInput type="text" maxlength="80" placeholder="e.g. Priya Sharma"
                 [value]="name()" (input)="name.set(nameInput.value)">
        </label>
        <label>Email
          <input #emailInput type="email" placeholder="you@example.com"
                 [value]="email()" (input)="email.set(emailInput.value)">
        </label>

        @if (error()) {
          <p class="error">{{ error() }}</p>
        }
        <button class="btn primary wide" [disabled]="!canSubmit()" (click)="submit()">
          {{ busy() ? 'Booking…' : 'Confirm booking' }}
        </button>
      </aside>
    </div>
  `,
})
export class SeatPicker implements OnInit {
  private readonly api = inject(TheatreService);

  readonly show = input.required<Show>();
  readonly booked = output<BookingConfirmation>();
  readonly back = output<void>();

  protected readonly maxSeats = MAX_SEATS;
  protected readonly seats = signal<Seat[]>([]);
  protected readonly selectedIds = signal<number[]>([]);
  protected readonly name = signal('');
  protected readonly email = signal('');
  protected readonly busy = signal(false);
  protected readonly error = signal('');

  /** Groups the flat seat list into rows: [{label: 'A', seats: [...]}, ...] */
  protected readonly rows = computed(() => {
    const byRow = new Map<string, Seat[]>();
    for (const seat of this.seats()) {
      const list = byRow.get(seat.rowLabel) ?? [];
      list.push(seat);
      byRow.set(seat.rowLabel, list);
    }
    return [...byRow].map(([label, seats]) => ({ label, seats }));
  });

  protected readonly selectedSeats = computed(() =>
    this.seats().filter((s) => this.selectedIds().includes(s.id)),
  );
  protected readonly total = computed(() => this.selectedSeats().length * this.show().price);
  protected readonly canSubmit = computed(
    () =>
      !this.busy() &&
      this.selectedIds().length > 0 &&
      this.name().trim().length > 0 &&
      EMAIL_PATTERN.test(this.email().trim()),
  );

  ngOnInit() {
    this.loadSeats();
  }

  protected label(seat: Seat) {
    return `${seat.rowLabel}${seat.seatNumber}`;
  }

  protected isSelected(seat: Seat) {
    return this.selectedIds().includes(seat.id);
  }

  protected toggle(seat: Seat) {
    if (seat.booked) return;
    this.selectedIds.update((ids) => {
      if (ids.includes(seat.id)) return ids.filter((id) => id !== seat.id);
      return ids.length < MAX_SEATS ? [...ids, seat.id] : ids;
    });
  }

  protected submit() {
    this.busy.set(true);
    this.error.set('');
    this.api
      .book({
        showId: this.show().id,
        customerName: this.name().trim(),
        customerEmail: this.email().trim(),
        seatIds: this.selectedIds(),
      })
      .subscribe({
        next: (confirmation) => this.booked.emit(confirmation),
        error: (e: HttpErrorResponse) => {
          this.busy.set(false);
          this.error.set(e.error?.message ?? 'Booking failed. Please try again.');
          this.selectedIds.set([]);
          this.loadSeats(); // somebody else may have taken a seat - refresh the map
        },
      });
  }

  private loadSeats() {
    this.api.getSeats(this.show().id).subscribe((seats) => this.seats.set(seats));
  }
}
