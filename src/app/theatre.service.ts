import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { BookingConfirmation, BookingRequest, Seat, Show } from './models';

@Injectable({ providedIn: 'root' })
export class TheatreService {
  private readonly http = inject(HttpClient);
  private readonly api = 'http://localhost:8080/api';

  getShows() {
    return this.http.get<Show[]>(`${this.api}/shows`);
  }

  getSeats(showId: number) {
    return this.http.get<Seat[]>(`${this.api}/shows/${showId}/seats`);
  }

  book(request: BookingRequest) {
    return this.http.post<BookingConfirmation>(`${this.api}/bookings`, request);
  }
}
