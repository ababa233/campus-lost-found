package com.campus.lostfound.dto;

import com.campus.lostfound.service.MatchResult;

import java.util.List;

public record MatchPairView(ItemView item, List<MatchResult> matches) {
}
