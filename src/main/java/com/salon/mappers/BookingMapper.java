package com.salon.mappers;

import com.salon.domain.BookingStatus;
import com.salon.dtos.BookingDTO;
import com.salon.models.Booking;

public class BookingMapper {

	public static BookingDTO toDTO(Booking booking) {
		
		BookingDTO bookingDTO=new BookingDTO();
		bookingDTO.setId(booking.getId());
		bookingDTO.setCustomerId(booking.getCustomerId());
		bookingDTO.setStatus(booking.getStatus());
		bookingDTO.setStarTime(booking.getStarTime());
		bookingDTO.setEndTime(booking.getEndTime());
		bookingDTO.setSalonId(booking.getSalonId());
		bookingDTO.setServiceIds(booking.getServiceIds());
		
		return bookingDTO;
		
	}
}
