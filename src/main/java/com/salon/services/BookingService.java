package com.salon.services;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import com.salon.domain.BookingStatus;
import com.salon.dtos.BookingRequest;
import com.salon.dtos.SalonDTO;
import com.salon.dtos.ServiceDTO;
import com.salon.dtos.UserDTO;
import com.salon.models.Booking;
import com.salon.models.SalonReport;

public interface BookingService {

	Booking createBooking(BookingRequest booking, UserDTO userDTO, SalonDTO salonDTO, Set<ServiceDTO> serviceDTOs)
			throws Exception;

	List<Booking> getBookingByCustomer(Long customerId);

	List<Booking> getBookingBySalon(Long salonId);

	Booking getBookingById(Long id) throws Exception;

	Booking updateBooking(Long bookingId, BookingStatus status) throws Exception;

	List<Booking> getBookingsByDate(LocalDate date, Long salonId);

	SalonReport getSalonReport(Long salonId);

}
