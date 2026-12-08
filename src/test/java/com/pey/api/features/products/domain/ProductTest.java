package com.pey.api.features.products.domain;

import com.pey.api.features.products.domain.entities.Product;
import com.pey.api.features.products.domain.exceptions.ProductNotFoundException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductTest {

    @Test
    void creaActivoYNormalizaTextos() {
        Product product = Product.create(1L, "  Gomitas ", "  ", null);
        assertEquals("Gomitas", product.getName());
        assertNull(product.getDescription());
        assertTrue(product.isActive());
    }

    @Test
    void desactivarYActivar() {
        Product product = Product.create(1L, "Gomitas", null, null);
        product.deactivate();
        assertFalse(product.isActive());
        product.activate();
        assertTrue(product.isActive());
    }

    @Test
    void otroDuenoRecibeNoEncontrado() {
        Product product = Product.create(1L, "Gomitas", null, null);
        assertThrows(ProductNotFoundException.class, () -> product.ensureOwnedBy(2L));
    }
}
