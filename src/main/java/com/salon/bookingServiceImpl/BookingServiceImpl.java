package com.salon.bookingServiceImpl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.salon.bookingRepository.BookingRepository;
import com.salon.domain.BookingStatus;
import com.salon.dtos.BookingRequest;
import com.salon.dtos.SalonDTO;
import com.salon.dtos.ServiceDTO;
import com.salon.dtos.UserDTO;
import com.salon.models.Booking;
import com.salon.models.SalonReport;
import com.salon.services.BookingService;

@Service
public class BookingServiceImpl implements BookingService {

	@Autowired
	private BookingRepository bookingRepository;

	@Override
	public Booking createBooking(BookingRequest booking, UserDTO user, SalonDTO salon, Set<ServiceDTO> serviceDTOs)
			throws Exception {

		int totalDuration = serviceDTOs.stream().mapToInt(ServiceDTO::getDuration).sum();
		LocalDateTime bookingStartTime = booking.getStarTime();
		LocalDateTime bookingEnDateTime = bookingStartTime.plusMinutes(totalDuration);

		Boolean isSlotAvailable = isTimeSlotAvailable(salon, bookingStartTime, bookingEnDateTime);

		int totalPrice = serviceDTOs.stream().mapToInt(ServiceDTO::getPrice).sum();
		Set<Long> idList = serviceDTOs.stream().map(ServiceDTO::getId).collect(Collectors.toSet());
		Booking newBooking = new Booking();
		newBooking.setCustomerId(user.getId());
		newBooking.setSalonId(salon.getId());
		newBooking.setServiceIds(idList);
		newBooking.setStatus(BookingStatus.PENDING);
		newBooking.setStarTime(bookingStartTime);
		newBooking.setEndTime(bookingEnDateTime);
		newBooking.setTotalPrice(totalPrice);

		return bookingRepository.save(newBooking);
	}

	public Boolean isTimeSlotAvailable(SalonDTO salonDTO, LocalDateTime bookingStartTime, LocalDateTime bookingEndTime)
			throws Exception {
		List<Booking> existingBookings = getBookingBySalon(salonDTO.getId());
		if (bookingStartTime.isBefore(salonDTO.getOpenTime()) || bookingEndTime.isAfter(salonDTO.getCloseTime())) {
			throw new Exception("Booking time must be within salon's working hour");
		}

		for (Booking existingBooking : existingBookings) {
			LocalDateTime existingBookingStarTime = existingBooking.getStarTime();
			LocalDateTime existingBookingEndTime = existingBooking.getEndTime();

			if (bookingStartTime.isBefore(existingBookingEndTime) && bookingEndTime.isAfter(existingBookingStarTime)) {

				throw new Exception("Slot not available, choose different one");
			}

			if (bookingStartTime.isEqual(existingBookingStarTime) || bookingEndTime.isEqual(existingBookingEndTime)) {

				throw new Exception("Slot not available, choose different one");
			}

		}
		return true;
	}

	@Override
	public List<Booking> getBookingByCustomer(Long customerId) {

		return bookingRepository.findByCustomerId(customerId);
	}

	@Override
	public List<Booking> getBookingBySalon(Long salonId) {

		return bookingRepository.findBySalonId(salonId);
	}

	@Override
	public Booking getBookingById(Long id) throws Exception {
		Booking booking = bookingRepository.findById(id).get();

		if (booking == null) {

			throw new Exception("Booking not found");
		}
		return booking;
	}

	@Override
	public Booking updateBooking(Long bookingId, BookingStatus status) throws Exception {
		Booking booking = getBookingById(bookingId);
		booking.setStatus(status);

		return bookingRepository.save(booking);
	}

	@Override
	public List<Booking> getBookingsByDate(LocalDate date, Long salonId) {
		
	   List<Booking> allBooking = getBookingBySalon(salonId);
	   if (date==null) {
		   
		   return allBooking;
		
	}
		
		return allBooking.stream()
				.filter(booking->isSameDate(booking.getStarTime(),date) || isSameDate(booking.getEndTime(),date)).collect(Collectors.toList());
	}

	private boolean isSameDate(LocalDateTime dateTime, LocalDate date) {
		
		return dateTime.toLocalDate().equals(date);
	}

	@Override
	public SalonReport getSalonReport(Long salonId) {
		List<Booking> bookings = getBookingBySalon(salonId);
		Double totalEarning = (double) bookings.stream().mapToInt(Booking::getTotalPrice).sum();
		List<Booking> cancelledBookings = bookings.stream().filter(booking->booking.getStatus().equals(BookingStatus.CANCELLED)).collect(Collectors.toList());
		Double totalRefund = cancelledBookings.stream().mapToDouble(Booking::getTotalPrice).sum();
		
		SalonReport report=new SalonReport();
		report.setSalonId(salonId);
		report.setCancelledBooking(cancelledBookings.size());
		report.setTotalEarnings(totalEarning);
		report.setTotalRefund(totalRefund);
		report.setTotalBookings(totalEarning);
		
		
		
		return report;
	}

}
