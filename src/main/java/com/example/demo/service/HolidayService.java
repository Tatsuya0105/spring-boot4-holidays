package com.example.demo.service;

import java.util.*;
import java.util.stream.Collectors;

import com.example.demo.client.HolidayClient;
import com.example.demo.client.HolidayClient.PublicHoliday;
import org.springframework.stereotype.Service;

@Service
public class HolidayService {

	private final HolidayClient holidayClient;

	public HolidayService(HolidayClient holidayClient) {
		this.holidayClient = holidayClient;
	}

	public List<PublicHoliday> getHolidays(int year, String countryCode) {
		return holidayClient.getPublicHolidays(year, countryCode.toUpperCase());
	}

	public HolidayComparison compare(int year, String country1, String country2) {
		var c1 = country1.toUpperCase();
		var c2 = country2.toUpperCase();

		List<PublicHoliday> list1 = holidayClient.getPublicHolidays(year, c1);
		List<PublicHoliday> list2 = holidayClient.getPublicHolidays(year, c2);

		// date で比較する
		Map<String, PublicHoliday> byDate1 = list1.stream()
				.collect(Collectors.toMap(h -> h.date().toString(), h -> h));
		Map<String, PublicHoliday> byDate2 = list2.stream()
				.collect(Collectors.toMap(h -> h.date().toString(), h -> h));

		List<PublicHoliday> shared = byDate1.keySet().stream()
				.filter(byDate2::containsKey)
				.map(byDate1::get)
				.collect(Collectors.toList());

		List<PublicHoliday> only1 = byDate1.keySet().stream()
				.filter(k -> !byDate2.containsKey(k))
				.map(byDate1::get)
				.collect(Collectors.toList());

		List<PublicHoliday> only2 = byDate2.keySet().stream()
				.filter(k -> !byDate1.containsKey(k))
				.map(byDate2::get)
				.collect(Collectors.toList());
		return new HolidayComparison(c1, c2, only1, only2, shared);
	}

	public record HolidayComparison(
			String country1,
			String country2,
			List<PublicHoliday> onlyInCountry1,
			List<PublicHoliday> onlyInCountry2,
			List<PublicHoliday> sharedHolidays
	) {}
}
