<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Erro - Loja Web</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<%@ include file="/WEB-INF/views/fragmentos/cabecalho.jspf" %>

<main class="container secao">
    <section class="card">
        <h3>Não foi possível concluir a operação</h3>
        <p>Ocorreu um erro ao acessar o banco de dados. Tente novamente em instantes.</p>
        <a class="btn btn-primario" href="${pageContext.request.contextPath}/">Voltar ao início</a>
    </section>
</main>

<%@ include file="/WEB-INF/views/fragmentos/rodape.jspf" %>
</body>
</html>
