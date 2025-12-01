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

		List<PublicHoliday> shared = new ArrayList<>();
		List<PublicHoliday> only1 = new ArrayList<>();
		List<PublicHoliday> only2 = new ArrayList<>();

		// country1 側基準
		for (var entry : byDate1.entrySet()) {
			var date = entry.getKey();
			var h1 = entry.getValue();
			var h2 = byDate2.get(date);
			if (h2 != null) {
				shared.add(h1);
			} else {
				only1.add(h1);
			}
		}
		// country2 にしかないもの
		for (var entry : byDate2.entrySet()) {
			if (!byDate1.containsKey(entry.getKey())) {
				only2.add(entry.getValue());
			}
		}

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
