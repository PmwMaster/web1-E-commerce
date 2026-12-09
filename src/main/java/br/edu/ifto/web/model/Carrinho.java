package br.edu.ifto.web.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Carrinho de compras mantido na HttpSession (atributo "carrinho").
 */
public class Carrinho implements Serializable {
    private static final long serialVersionUID = 1L;

    private final List<ItemCarrinho> itens = new ArrayList<>();

    public List<ItemCarrinho> getItens() {
        return Collections.unmodifiableList(itens);
    }

    public void adicionar(Produto produto) {
        Optional<ItemCarrinho> existente = itens.stream()
            .filter(item -> item.getProduto().getId() == produto.getId())
            .findFirst();
        if (existente.isPresent()) {
            existente.get().incrementar();
        } else {
            itens.add(new ItemCarrinho(produto, 1));
        }
    }

    public void remover(int idProduto) {
        itens.removeIf(item -> item.getProduto().getId() == idProduto);
    }

    public void limpar() {
        itens.clear();
    }

    public boolean isVazio() {
        return itens.isEmpty();
    }

    public int getQuantidadeTotal() {
        return itens.stream().mapToInt(ItemCarrinho::getQuantidade).sum();
    }

    public BigDecimal getValorTotal() {
        return itens.stream()
            .map(ItemCarrinho::getSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
