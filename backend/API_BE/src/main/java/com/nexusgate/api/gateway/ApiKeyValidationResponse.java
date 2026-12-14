package com.nexusgate.api.gateway;

import java.util.UUID;

public record ApiKeyValidationResponse(UUID keyId, UUID apiId, String keyPrefix) {
}
