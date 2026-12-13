export interface Show {
  id: number;
  movieTitle: string;
  showTime: string;
  price: number;
  availableSeats: number;
}

export interface Seat {
  id: number;
  rowLabel: string;
  seatNumber: number;
  booked: boolean;
}

export interface BookingRequest {
  showId: number;
  customerName: string;
  customerEmail: string;
  seatIds: number[];
}

export interface BookingConfirmation {
  bookingId: number;
  movieTitle: string;
  showTime: string;
  customerName: string;
  seats: string[];
  totalAmount: number;
  bookedAt: string;
}
