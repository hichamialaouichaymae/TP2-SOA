package com.ecommerce.order_service.service;

import com.ecommerce.order_service.client.ProductClient;
import com.ecommerce.order_service.dto.ProductDTO;
import com.ecommerce.order_service.exception.OrderProcessingException;
import com.ecommerce.order_service.model.Order;
import com.ecommerce.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List; // Ne pas oublier cet import

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductClient productClient;

    // --- AJOUTEZ CETTE MÉTHODE POUR CORRIGER L'ERREUR DU CONTROLLER ---
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order createOrder(Long productId, Integer quantity) {
        ProductDTO product;

        // 1. Gérer le cas où le produit n'existe pas ou le service est DOWN
        try {
            product = productClient.getProductById(productId);
            if (product == null) {
                throw new OrderProcessingException("Erreur : Le produit ID " + productId + " n'existe pas dans le catalogue.");
            }

        } catch (feign.FeignException.NotFound e) {
            // CAS : Le Product-Service a répondu avec une erreur 404
            throw new OrderProcessingException("Erreur : Le produit ID " + productId + " n'existe pas dans le catalogue.");

        } catch (feign.FeignException e) {
            // CAS : Le service a répondu avec une autre erreur (ex: 500 ou 403)
            throw new OrderProcessingException("Le Service Produit a rencontré une erreur technique.");

        } catch (Exception e) {
            // CAS : Le service est éteint (Connexion refusée / Timeout)
            throw new OrderProcessingException("Impossible de contacter le Service Produit. Vérifiez qu'il est bien démarré.");
        }

        // 2. Gérer la réduction de stock (Exercice 1)
        try {
            productClient.reduceStock(productId, quantity);
        } catch (Exception e) {
            throw new OrderProcessingException("Commande refusée : Stock insuffisant pour ce produit.");
        }

        // 3. Si tout est OK, on enregistre
        Order order = new Order();
        order.setProductId(productId);
        order.setProductName(product.getName());
        order.setQuantity(quantity);
        order.setTotalPrice(product.getPrice() * quantity);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("CREATED");

        return orderRepository.save(order);
    }
}