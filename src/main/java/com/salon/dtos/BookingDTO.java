package com.salon.dtos;

import java.time.LocalDateTime;
import java.util.Set;

import com.salon.domain.BookingStatus;

import lombok.Data;

@Data
public class BookingDTO {
	
	private Long id;

	private Long salonId;
	private Long customerId;

	private LocalDateTime starTime;
	private LocalDateTime endTime;

	
	private Set<Long> serviceIds;

	private BookingStatus status = BookingStatus.PENDING;

}
