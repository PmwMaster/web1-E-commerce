<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="menuAtivo" value="carrinho"/>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Finalizar Pedido - Loja Web</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<%@ include file="/WEB-INF/views/fragmentos/cabecalho.jspf" %>

<main class="container secao">
    <h2>Finalizar pedido</h2>
    <p>Confira os dados antes de confirmar a compra.</p>

    <c:if test="${not empty erro}">
        <div class="mensagem erro"><c:out value="${erro}"/></div>
    </c:if>

    <section class="card">
        <h3>Cliente</h3>
        <p><strong>Nome:</strong> <c:out value="${sessionScope.usuarioLogado.nome}"/></p>
        <p><strong>E-mail:</strong> <c:out value="${sessionScope.usuarioLogado.email}"/></p>
    </section>

    <section class="card">
        <h3>Itens do pedido</h3>
        <table class="tabela">
            <thead>
            <tr>
                <th>Produto</th>
                <th>Quantidade</th>
                <th>Preço</th>
                <th>Subtotal</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="item" items="${itens}">
                <tr>
                    <td><c:out value="${item.produto.nome}"/></td>
                    <td><c:out value="${item.quantidade}"/></td>
                    <td><fmt:formatNumber value="${item.produto.preco}" type="currency" currencyCode="BRL"/></td>
                    <td><fmt:formatNumber value="${item.subtotal}" type="currency" currencyCode="BRL"/></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
        <p class="total-pedido">
            <strong>Total do pedido:</strong>
            <fmt:formatNumber value="${valorTotal}" type="currency" currencyCode="BRL"/>
        </p>
    </section>

    <div class="checkout-acoes">
        <form action="${pageContext.request.contextPath}/pedidos" method="post" class="form-confirmar">
            <button class="btn btn-primario" type="submit">
                Confirmar pedido
            </button>
        </form>
        <a class="btn btn-secundario" href="${pageContext.request.contextPath}/carrinho">Voltar ao carrinho</a>
    </div>
</main>

<%@ include file="/WEB-INF/views/fragmentos/rodape.jspf" %>

<script>
// Evita envio duplicado do pedido por duplo clique.
document.querySelector('.form-confirmar').addEventListener('submit', e => {
    e.target.querySelector('button').disabled = true;
});
</script>
</body>
</html>
