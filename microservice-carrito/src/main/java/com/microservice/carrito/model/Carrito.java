package com.microservice.carrito.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "carrito")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Carrito {

    @Id
    @Column(name = "id_usuario")
    private Long idUsuario;

    @Column(name = "subtotal_global")
    private Integer subtotalGlobal;

    @OneToMany(mappedBy = "carrito", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<ItemCarrito> items = new ArrayList<>();

    // --- Métodos Helper ---

    public void agregarItem(ItemCarrito item) {
        this.items.add(item);
        item.setCarrito(this);
        recalcularSubtotalGlobal();
    }

    public void removerItem(ItemCarrito item) {
        this.items.remove(item);
        item.setCarrito(null);
        recalcularSubtotalGlobal();
    }

    public void vaciarItems() {
        // Al limpiar la lista y usar orphanRemoval=true, Hibernate borra los hijos
        this.items.clear();
        this.subtotalGlobal = 0;
    }

    public void recalcularSubtotalGlobal() {
        this.subtotalGlobal = this.items.stream()
                .mapToInt(ItemCarrito::getMontoTotal)
                .sum();
    }
}