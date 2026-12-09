<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="menuAtivo" value="pedidos"/>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Pedido #${pedido.id} - Loja Web</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<%@ include file="/WEB-INF/views/fragmentos/cabecalho.jspf" %>

<main class="container secao">
    <c:choose>
        <c:when test="${novo}">
            <div class="mensagem sucesso">
                Pedido <strong>#<c:out value="${pedido.id}"/></strong> confirmado com sucesso! Obrigado pela compra.
            </div>
            <h2>Pedido confirmado</h2>
        </c:when>
        <c:otherwise>
            <h2>Pedido #<c:out value="${pedido.id}"/></h2>
        </c:otherwise>
    </c:choose>

    <section class="card">
        <h3>Dados do pedido</h3>
        <p><strong>Número:</strong> #<c:out value="${pedido.id}"/></p>
        <p><strong>Data/hora:</strong> <c:out value="${pedido.dataHoraFormatada}"/></p>
        <p><strong>Cliente:</strong> <c:out value="${sessionScope.usuarioLogado.nome}"/> (<c:out value="${sessionScope.usuarioLogado.email}"/>)</p>
    </section>

    <section class="card">
        <h3>Itens</h3>
        <table class="tabela">
            <thead>
            <tr>
                <th>Produto</th>
                <th>Quantidade</th>
                <th>Preço unitário</th>
                <th>Subtotal</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="item" items="${pedido.itens}">
                <tr>
                    <td><c:out value="${item.produto.nome}"/></td>
                    <td><c:out value="${item.quantidade}"/></td>
                    <td><fmt:formatNumber value="${item.precoUnitario}" type="currency" currencyCode="BRL"/></td>
                    <td><fmt:formatNumber value="${item.subtotal}" type="currency" currencyCode="BRL"/></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
        <p class="total-pedido">
            <strong>Total do pedido:</strong>
            <fmt:formatNumber value="${pedido.total}" type="currency" currencyCode="BRL"/>
        </p>
    </section>

    <div class="hero-acoes">
        <a class="btn btn-primario" href="${pageContext.request.contextPath}/produtos">Continuar comprando</a>
        <a class="btn btn-secundario" href="${pageContext.request.contextPath}/pedidos">Meus pedidos</a>
    </div>
</main>

<%@ include file="/WEB-INF/views/fragmentos/rodape.jspf" %>
</body>
</html>
