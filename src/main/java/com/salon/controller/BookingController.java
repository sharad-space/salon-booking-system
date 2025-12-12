package com.salon.controller;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.salon.dtos.BookingDTO;
import com.salon.dtos.BookingRequest;
import com.salon.dtos.SalonDTO;
import com.salon.dtos.ServiceDTO;
import com.salon.dtos.UserDTO;
import com.salon.mappers.BookingMapper;
import com.salon.models.Booking;
import com.salon.models.SalonReport;
import com.salon.services.BookingService;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

	@Autowired
	private BookingService bookingService;

	@PostMapping
	public ResponseEntity<Booking> createBooking(@RequestParam Long salonId, @RequestBody BookingRequest bookingRequest)
			throws Exception {

		UserDTO user = new UserDTO();
		user.setId(1L);
		SalonDTO salon = new SalonDTO();
		salon.setId(salonId);
		salon.setOpenTime(LocalDateTime.now());
		salon.setCloseTime(LocalDateTime.now().plusHours(12));
		Set<ServiceDTO> serviceDTOs = new HashSet<>();

		ServiceDTO serviceDTO = new ServiceDTO();

		serviceDTO.setId(1L);
		serviceDTO.setPrice(999);
		serviceDTO.setName("Hair Cut for men");
		serviceDTO.setDuration(45);

		serviceDTOs.add(serviceDTO);

		Booking booking = bookingService.createBooking(bookingRequest, user, salon, serviceDTOs);

		return ResponseEntity.ok(booking);

	}

	@GetMapping("/customer")
	public ResponseEntity<Set<BookingDTO>> getBookingByCustomer() {

		List<Booking> bookings = bookingService.getBookingByCustomer(1L);

		return ResponseEntity.ok(getBookingDTOs(bookings));

	}

	@GetMapping("/salon")
	public ResponseEntity<Set<BookingDTO>> getBookingBySalon() {

		List<Booking> bookings = bookingService.getBookingBySalon(1L);

		return ResponseEntity.ok(getBookingDTOs(bookings));

	}

	private Set<BookingDTO> getBookingDTOs(List<Booking> bookings) {
		return bookings.stream().map(booking -> {
			return BookingMapper.toDTO(booking);
		}).collect(Collectors.toSet());
	}

	@GetMapping("/{bookingId}")
	public ResponseEntity<BookingDTO> getBookingById(@PathVariable Long bookingId) throws Exception {
		Booking booking = bookingService.getBookingById(bookingId);

		if (booking == null) {
			throw new Exception("Booking Not Found");
		}

		return ResponseEntity.ok(BookingMapper.toDTO(booking));
	}
	
	@GetMapping("/report")
	public ResponseEntity<SalonReport> getSalonReport() {
		SalonReport report = bookingService.getSalonReport(1L);
		
		return ResponseEntity.ok(report);
		
	}

}
