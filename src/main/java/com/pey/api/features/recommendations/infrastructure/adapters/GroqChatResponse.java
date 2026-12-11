package com.pey.api.features.recommendations.infrastructure.adapters;

import java.util.List;

public record GroqChatResponse(List<GroqChoice> choices) {
}
