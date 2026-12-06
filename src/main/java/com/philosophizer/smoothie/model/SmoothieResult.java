package com.philosophizer.smoothie.model;

public record SmoothieResult(String rawInput, KrogerItem krogerItem, OpenFoodFactsItem offItem, SmoothieStatus status) {
}
