package com.example.springlab01;

import java.io.Serializable;
import java.util.List;

public record ShelfLayoutDto(
        Long shelfId,
        String zoneCode,
        List<String> slots
) implements Serializable {
}