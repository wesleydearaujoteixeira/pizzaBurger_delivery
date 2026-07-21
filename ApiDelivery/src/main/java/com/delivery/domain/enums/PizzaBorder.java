package com.delivery.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

/**
 * Borda recheada da pizza. O acrescimo e cobrado por pizza,
 * somado ao preco do(s) sabor(es) no momento do pedido.
 *
 * IMPORTANTE: estes nomes devem bater com o catalogo do front
 * (BORDER_CATALOG em utils/pizza.ts). O front so exibe; aqui e a
 * fonte de verdade do preco cobrado no pedido.
 */
@Getter
@RequiredArgsConstructor
public enum PizzaBorder {
    NONE(BigDecimal.ZERO),
    REQUEIJAO(BigDecimal.ZERO),
    CATUPIRY(new BigDecimal("14.99")),
    CREAM_CHEESE(new BigDecimal("14.99")),
    CHEDDAR(new BigDecimal("14.99")),
    CHOCOLATE(new BigDecimal("14.99")),
    AVELA(new BigDecimal("14.99"));

    private final BigDecimal price;
}
