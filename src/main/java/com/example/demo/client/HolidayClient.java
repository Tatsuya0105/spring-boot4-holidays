package com.example.demo.client;

import java.time.LocalDate;
import java.util.List;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange
public interface HolidayClient {

	@GetExchange("/api/v3/PublicHolidays/{year}/{countryCode}")
	List<PublicHoliday> getPublicHolidays(@PathVariable int year,
										  @PathVariable String countryCode);

	// Nager.Date のレスポンスに合わせたレコード
	// https://date.nager.at/api/v3/PublicHolidays/2025/JP 参照
	record PublicHoliday(
			LocalDate date,
			String localName,
			String name,
			String countryCode,
			boolean global,
			List<String> types
	) {}
}