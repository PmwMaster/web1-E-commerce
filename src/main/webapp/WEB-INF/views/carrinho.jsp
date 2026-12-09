<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="menuAtivo" value="carrinho"/>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Carrinho - Loja Web</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<%@ include file="/WEB-INF/views/fragmentos/cabecalho.jspf" %>

<main class="container secao">
    <div class="titulo-pagina">
        <div>
            <h2>Meu carrinho</h2>
            <p>Seu carrinho fica salvo na sessão atual do navegador.</p>
        </div>
    </div>

    <c:choose>
        <c:when test="${empty itens}">
            <section class="card">
                <h3>Seu carrinho está vazio</h3>
                <p>Adicione produtos para vê-los aqui.</p>
                <a class="btn btn-primario" href="${pageContext.request.contextPath}/produtos">Ver produtos</a>
            </section>
        </c:when>
        <c:otherwise>
            <div class="carrinho-layout">
                <section class="carrinho-produtos">
                    <c:forEach var="item" items="${itens}">
                        <article class="item-carrinho">
                            <div class="item-icone">
                                <c:set var="iconeId" value="${item.produto.id}"/>
                                <c:set var="iconeTamanho" value="28"/>
                                <%@ include file="/WEB-INF/views/fragmentos/icone-produto.jspf" %>
                            </div>
                            <div class="item-info">
                                <h3><c:out value="${item.produto.nome}"/></h3>
                                <span><fmt:formatNumber value="${item.produto.preco}" type="currency" currencyCode="BRL"/></span>
                            </div>
                            <div class="quantidade">
                                <span>Quantidade</span>
                                <strong><c:out value="${item.quantidade}"/></strong>
                            </div>
                            <div class="subtotal">
                                <span>Subtotal</span>
                                <strong><fmt:formatNumber value="${item.subtotal}" type="currency" currencyCode="BRL"/></strong>
                            </div>
                            <button class="btn-remover" type="button" data-id="${item.produto.id}">Remover</button>
                        </article>
                    </c:forEach>
                </section>

                <aside class="resumo">
                    <h3>Resumo do pedido</h3>
                    <div class="resumo-linha">
                        <span>Quantidade total</span>
                        <strong><c:out value="${quantidadeTotal}"/></strong>
                    </div>
                    <div class="resumo-linha total">
                        <span>Total</span>
                        <strong><fmt:formatNumber value="${valorTotal}" type="currency" currencyCode="BRL"/></strong>
                    </div>
                    <a class="btn btn-primario btn-bloco" href="${pageContext.request.contextPath}/checkout">Finalizar compra</a>
                    <a class="btn btn-secundario btn-bloco" href="${pageContext.request.contextPath}/produtos">Continuar comprando</a>
                    <button id="limpar-carrinho" class="btn btn-perigo btn-bloco" type="button">Limpar carrinho</button>
                </aside>
            </div>
        </c:otherwise>
    </c:choose>
</main>

<%@ include file="/WEB-INF/views/fragmentos/rodape.jspf" %>

<script>
(() => {
    const context = '${pageContext.request.contextPath}';
    document.querySelectorAll('.btn-remover').forEach(button => {
        button.addEventListener('click', async () => {
            button.disabled = true;
            try {
                const response = await fetch(context + '/carrinho/itens?id=' + encodeURIComponent(button.dataset.id), { method: 'DELETE' });
                if (!response.ok) throw new Error('Não foi possível remover o produto.');
                window.location.reload();
            } catch (error) {
                alert(error.message);
                button.disabled = false;
            }
        });
    });

    const limpar = document.getElementById('limpar-carrinho');
    if (limpar) {
        limpar.addEventListener('click', async () => {
            if (!confirm('Deseja realmente limpar o carrinho?')) return;
            limpar.disabled = true;
            try {
                const response = await fetch(context + '/carrinho', { method: 'DELETE' });
                if (!response.ok) throw new Error('Não foi possível limpar o carrinho.');
                window.location.reload();
            } catch (error) {
                alert(error.message);
                limpar.disabled = false;
            }
        });
    }
})();
</script>
</body>
</html>
