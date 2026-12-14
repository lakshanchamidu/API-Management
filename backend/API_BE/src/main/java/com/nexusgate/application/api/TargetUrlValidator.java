package com.nexusgate.application.api;

import java.net.URI;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class TargetUrlValidator {

	public void validate(String targetUrl) {
		try {
			URI uri = URI.create(targetUrl.trim());
			String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
			String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);

			if (!(scheme.equals("http") || scheme.equals("https"))
					|| host.isBlank()
					|| uri.getUserInfo() != null
					|| isBlockedHost(host)) {
				throw new InvalidTargetUrlException();
			}
		} catch (IllegalArgumentException exception) {
			throw new InvalidTargetUrlException();
		}
	}

	private boolean isBlockedHost(String host) {
		return host.equals("localhost")
				|| host.equals("localhost.localdomain")
				|| host.equals("metadata.google.internal")
				|| host.equals("169.254.169.254")
				|| host.equals("::1")
				|| host.equals("0.0.0.0")
				|| host.startsWith("127.")
				|| host.startsWith("10.")
				|| host.startsWith("192.168.")
				|| is172PrivateRange(host)
				|| host.startsWith("169.254.");
	}

	private boolean is172PrivateRange(String host) {
		if (!host.startsWith("172.")) {
			return false;
		}
		String[] parts = host.split("\\.");
		if (parts.length < 2) {
			return false;
		}
		try {
			int secondOctet = Integer.parseInt(parts[1]);
			return secondOctet >= 16 && secondOctet <= 31;
		} catch (NumberFormatException exception) {
			return false;
		}
	}
}
