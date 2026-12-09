<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="menuAtivo" value="inicio"/>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Loja Web</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<%@ include file="/WEB-INF/views/fragmentos/cabecalho.jspf" %>

<main>
    <section class="hero">
        <div class="container">
            <span class="badge">Projeto Java Web</span>
            <c:if test="${not empty sessionScope.usuarioLogado}">
                <p class="saudacao">Olá, <strong><c:out value="${sessionScope.usuarioLogado.nome}"/></strong></p>
            </c:if>
            <h2>Sua loja de equipamentos de informática</h2>
            <p>Projeto didático com Servlets, JSP/JSTL, HttpSession, PostgreSQL (JDBC + DAO), Filters e Listeners.</p>
            <div class="hero-acoes">
                <a class="btn btn-primario" href="${pageContext.request.contextPath}/produtos">Ver produtos</a>
                <a class="btn btn-secundario" href="${pageContext.request.contextPath}/carrinho">Meu carrinho</a>
            </div>
        </div>
    </section>

    <section class="container secao">
        <h2>Conheça a aplicação</h2>
        <div class="cards">
            <article class="card">
                <h3>Produtos</h3>
                <p>Consulte os equipamentos cadastrados no banco de dados.</p>
                <a href="${pageContext.request.contextPath}/produtos">Ver produtos →</a>
            </article>
            <article class="card">
                <h3>Carrinho</h3>
                <p>Adicione produtos, revise o carrinho e finalize sua compra.</p>
                <a href="${pageContext.request.contextPath}/carrinho">Ver carrinho →</a>
            </article>
            <article class="card">
                <h3>Autenticação</h3>
                <p>
                    <c:choose>
                        <c:when test="${not empty sessionScope.usuarioLogado}">
                            Conectado como <strong><c:out value="${sessionScope.usuarioLogado.nome}"/></strong>.
                        </c:when>
                        <c:otherwise>
                            Entre na sua conta para ver os produtos e fazer pedidos.
                        </c:otherwise>
                    </c:choose>
                </p>
                <c:choose>
                    <c:when test="${not empty sessionScope.usuarioLogado}">
                        <a href="${pageContext.request.contextPath}/pedidos">Meus pedidos →</a>
                    </c:when>
                    <c:otherwise>
                        <a href="${pageContext.request.contextPath}/login">Fazer login →</a>
                    </c:otherwise>
                </c:choose>
            </article>
        </div>
    </section>
</main>

<%@ include file="/WEB-INF/views/fragmentos/rodape.jspf" %>
</body>
</html>
