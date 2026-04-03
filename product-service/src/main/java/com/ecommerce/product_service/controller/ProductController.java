package com.ecommerce.product_service.controller;
import com.ecommerce.product_service.model.Product;
import com.ecommerce.product_service.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;
    @GetMapping public List < Product > getAllProducts() {
        return productService.getAllProducts();
    }
    @GetMapping("/{id}") public ResponseEntity < Product > getProductById(@PathVariable Long id) {
        return productService.getProductById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    @PostMapping public Product createProduct(@RequestBody Product product) {
        return productService.createProduct(product);
    }
    @DeleteMapping("/{id}") public ResponseEntity < Void > deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
    @PutMapping("/{id}/reduce-stock")
    public ResponseEntity<Void> reduceStock(@PathVariable Long id, @RequestParam Integer quantity) {
        try {
            productService.reduceStock(id, quantity);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            // Retourne une erreur 400 si le stock est insuffisant ou produit non trouvé
            return ResponseEntity.badRequest().build();
        }
    }

}