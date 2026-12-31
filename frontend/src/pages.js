import BookingForm from './BookingForm.jsx';
import RoomsPanel from './RoomsPanel.jsx';

export const pages = {
  Rooms: { component: RoomsPanel },
  Bookings: {
    path: '/bookings', id: 'bookingId', cancel: true, custom: BookingForm,
    columns: ['bookingId', 'customer.customerName', 'customer.mobileNumber', 'room.roomType',
      'bookedAt', 'checkInDate', 'checkOutDate', 'totalAmount', 'bookingStatus'],
  },
  Customers: {
    path: '/customers', id: 'customerId',
    search: ['customerName', 'email', 'mobileNumber'],
    columns: ['customerId', 'customerName', 'email', 'mobileNumber'],
  },
  Payments: {
    path: '/payments', id: 'paymentId', confirm: true,
    columns: ['paymentId', 'booking.bookingId', 'amount', 'paymentMode', 'paymentStatus'],
  },
};