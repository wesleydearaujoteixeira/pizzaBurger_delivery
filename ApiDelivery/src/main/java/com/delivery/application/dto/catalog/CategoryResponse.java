package com.delivery.application.dto.catalog;

import java.util.UUID;

public record CategoryResponse(UUID uuid, String name, String slug, String iconName) {}
