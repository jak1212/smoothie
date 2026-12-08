package com.philosophizer.smoothie.model.Smoothie;

import com.philosophizer.smoothie.model.KrogerItem;
import com.philosophizer.smoothie.model.OpenFoodFactsItem;

public record SmoothieResult(String rawInput, KrogerItem krogerItem, OpenFoodFactsItem offItem, SmoothieStatus status) {

}
