package com.example.demo.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import feign.FeignException;

public final class FeignErrorHelper {

	private static final Pattern ERROR_FIELD = Pattern.compile("\"error\"\\s*:\\s*\"([^\"]+)\"");

	private FeignErrorHelper() {}

	public static String extractMessage(Exception ex, String serviceName) {
		if (ex instanceof FeignException fe) {
			String body = fe.contentUTF8();
			if (body != null && !body.isBlank()) {
				Matcher matcher = ERROR_FIELD.matcher(body);
				if (matcher.find()) {
					return matcher.group(1);
				}
				if (body.length() < 200 && !body.trim().startsWith("{") && !body.trim().startsWith("<")) {
					return body.trim();
				}
			}
			if (fe.status() == 404) {
				return "Requested record was not found in " + serviceName + ".";
			}
			if (fe.status() == 503 || fe.status() <= 0) {
				return serviceName + " is currently unavailable. Please make sure it is running and registered with Eureka.";
			}
			return serviceName + " returned HTTP " + fe.status() + ".";
		}
		return serviceName + " is currently unavailable: " + (ex.getMessage() != null ? ex.getMessage() : "Connection error");
	}
}
