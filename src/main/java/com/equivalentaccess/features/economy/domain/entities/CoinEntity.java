package com.equivalentaccess.features.economy.domain.entities;

import java.util.Optional;

/**
 * One coin of the pack's money, shown as a picture or as text.
 *
 * @param name its name or a language key, for the narrator
 * @param icon the picture's name, empty when {@code symbol} stands for it
 * @param symbol the text beside the number, empty when a picture stands for it
 * @param before whether the text comes before the number
 * @param value how much of the lowest coin one of these is
 */
public record CoinEntity(
        String name, Optional<String> icon, String symbol, boolean before, long value) {}
