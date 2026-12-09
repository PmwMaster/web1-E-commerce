<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="menuAtivo" value="pedidos"/>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Meus pedidos - Loja Web</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<%@ include file="/WEB-INF/views/fragmentos/cabecalho.jspf" %>

<main class="container secao">
    <div class="titulo-pagina">
        <div>
            <h2>Meus pedidos</h2>
            <p>Pedidos gravados no banco de dados para <c:out value="${sessionScope.usuarioLogado.email}"/>.</p>
        </div>
    </div>

    <c:choose>
        <c:when test="${empty pedidos}">
            <section class="card">
                <h3>Você ainda não fez pedidos</h3>
                <p>Escolha seus produtos e finalize a compra pelo carrinho.</p>
                <a class="btn btn-primario" href="${pageContext.request.contextPath}/produtos">Ver produtos</a>
            </section>
        </c:when>
        <c:otherwise>
            <section class="card">
                <table class="tabela">
                    <thead>
                    <tr>
                        <th>Pedido</th>
                        <th>Data/hora</th>
                        <th>Itens</th>
                        <th>Total</th>
                        <th></th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="resumo" items="${pedidos}">
                        <tr>
                            <td>#<c:out value="${resumo.pedido.id}"/></td>
                            <td><c:out value="${resumo.pedido.dataHoraFormatada}"/></td>
                            <td><c:out value="${resumo.quantidadeItens}"/></td>
                            <td><fmt:formatNumber value="${resumo.pedido.total}" type="currency" currencyCode="BRL"/></td>
                            <td><a href="${pageContext.request.contextPath}/pedidos?id=${resumo.pedido.id}">Detalhes →</a></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </section>
        </c:otherwise>
    </c:choose>
</main>

<%@ include file="/WEB-INF/views/fragmentos/rodape.jspf" %>
</body>
</html>
