package com.example.demo.controller;

import java.util.List;

import com.example.demo.client.HolidayClient.PublicHoliday;
import com.example.demo.service.HolidayService;
import com.example.demo.service.HolidayService.HolidayComparison;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/holidays")
public class HolidayController {

	private final HolidayService holidayService;

	public HolidayController(HolidayService holidayService) {
		this.holidayService = holidayService;
	}

	// 汎用：どの国でも取れる
	// 例: /holidays/2025?country=JP
	//     /holidays/2025?country=VN
	@GetMapping("/{year}")
	public List<PublicHoliday> getHolidays(
			@PathVariable int year,
			@RequestParam(defaultValue = "JP") String country
	) {
		return holidayService.getHolidays(year, country);
	}

	// 比較API：日本×ベトナムとか
	// 例: /holidays/compare/2025?country1=JP&country2=VN
	@GetMapping("/compare/{year}")
	public HolidayComparison compare(
			@PathVariable int year,
			@RequestParam(defaultValue = "JP") String country1,
			@RequestParam(defaultValue = "VN") String country2
	) {
		return holidayService.compare(year, country1, country2);
	}
}
