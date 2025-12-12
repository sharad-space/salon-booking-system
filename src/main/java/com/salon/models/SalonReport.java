package com.salon.models;

import lombok.Data;

@Data
public class SalonReport {

	private Long salonId;
	private String salonName;
	private Double totalEarnings;
	private Integer cancelledBooking;
	private Double totalRefund;
	private Double totalBookings;
}
