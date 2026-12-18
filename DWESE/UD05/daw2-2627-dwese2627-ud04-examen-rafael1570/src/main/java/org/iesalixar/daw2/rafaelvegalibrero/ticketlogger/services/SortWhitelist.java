package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.services;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

/**
 * Valida la ordenación recibida por URL antes de pasarla a Spring Data
 * y añade el id como último criterio para que la paginación sea estable.
 */
final class SortWhitelist {

    private SortWhitelist() {
    }

    static Pageable apply(Pageable pageable, String... allowed) {
        Set<String> allowedProperties = Set.of(allowed);
        for (Sort.Order order : pageable.getSort()) {
            if (!allowedProperties.contains(order.getProperty())) {
                throw new IllegalArgumentException("Invalid sorting property: " + order.getProperty());
            }
        }
        Sort sort = pageable.getSort();
        if (sort.getOrderFor("id") == null) {
            sort = sort.and(Sort.by("id"));
        }
        return pageable.isPaged() ? PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort) : pageable;
    }
}
