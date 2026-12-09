package br.edu.ifto.web.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Pedido implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DATA_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private int id;
    private Usuario usuario;
    private LocalDateTime dataHora;
    private BigDecimal total = BigDecimal.ZERO;
    private final List<PedidoItem> itens = new ArrayList<>();

    public static Pedido doCarrinho(Usuario usuario, Carrinho carrinho) {
        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        for (ItemCarrinho item : carrinho.getItens()) {
            PedidoItem pedidoItem = new PedidoItem(
                item.getProduto(),
                item.getQuantidade(),
                item.getProduto().getPreco()
            );
            pedido.adicionarItem(pedidoItem);
        }
        return pedido;
    }

    public void adicionarItem(PedidoItem item) {
        itens.add(item);
        total = total.add(item.getSubtotal());
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public String getDataHoraFormatada() {
        if (dataHora == null) {
            return "";
        }
        return dataHora.format(DATA_FMT);
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public List<PedidoItem> getItens() {
        return itens;
    }

    public int getQuantidadeTotal() {
        int soma = 0;
        for (PedidoItem item : itens) {
            soma += item.getQuantidade();
        }
        return soma;
    }
}
