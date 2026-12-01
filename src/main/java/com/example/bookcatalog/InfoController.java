package com.example.bookcatalog;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * GET /api/info - basic information about the application.
 * No authentication is needed.
 */
@RestController
public class InfoController {

	public record AppInfo(String studentId, String applicationName, String version) {
	}

	@GetMapping("/api/info")
	public AppInfo info() {
		return new AppInfo("79731", "Book Catalog REST", "1.0.0");
	}

}
