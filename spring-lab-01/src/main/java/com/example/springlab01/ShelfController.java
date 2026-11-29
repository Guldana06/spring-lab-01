package com.example.springlab01;

import com.example.springlab01.ShelfService.ShelfLayoutDto;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/shelf")
public class ShelfController {

    private final ShelfService shelfService;

    public ShelfController(ShelfService shelfService) {
        this.shelfService = shelfService;
    }

    @GetMapping("/{id}/layout")
    public ShelfLayoutDto getLayout(@PathVariable Long id) {
        return shelfService.layout(id);
    }

    @PutMapping("/{id}/layout")
    public ShelfLayoutDto updateLayout(@PathVariable Long id, @RequestBody UpdateLayoutRequest request) {
        return shelfService.updateLayout(id, request.zoneCode(), request.slots());
    }

    @PostMapping("/{id}/stock")
    public String updateStock(@PathVariable Long id, @RequestBody StockUpdateRequest request) {
        shelfService.updateStock(id, request.itemCode(), request.quantity());
        return "Stock updated";
    }

    public record UpdateLayoutRequest(String zoneCode, List<String> slots) {
    }

    public record StockUpdateRequest(String itemCode, int quantity) {
    }
}
