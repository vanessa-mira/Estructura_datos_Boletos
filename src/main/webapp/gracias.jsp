<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%-- Se muestra al terminar la compra: mensaje de agradecimiento y los boletos comprados --%>
<jsp:include page="/layout/header.jsp">
    <jsp:param name="titulo" value="¡Gracias por tu compra!"/>
    <jsp:param name="activo" value="mis"/>
</jsp:include>

<div class="card shadow-sm mb-4 border-success no-print">
    <div class="card-body p-4 text-center">
        <i class="bi bi-check-circle-fill gracias-icono"></i>
        <h1 class="h3 fw-bold mt-3">¡Gracias por tu compra!</h1>
        <p class="lead mb-1">Tu compra se realizó con éxito. ¡Que tengas un excelente viaje!</p>
        <p class="text-muted mb-3">
            Compraste <strong>${boletos.size()}</strong> boleto(s) por un total de
            <strong><fmt:formatNumber value="${totalPagado}" pattern="$#,##0.00"/></strong>.
            Guarda tu folio: con él puedes consultar, cambiar o cancelar tu boleto.
            También los encuentras siempre en <strong>Mis boletos</strong>.
        </p>
        <div class="d-flex flex-wrap justify-content-center gap-2">
            <a class="btn btn-primary" href="${ctx}/boleto?action=mis"><i class="bi bi-ticket-detailed me-1"></i>Ver mis boletos</a>
            <button class="btn btn-outline-secondary" type="button" onclick="window.print()"><i class="bi bi-printer me-1"></i>Imprimir boletos</button>
            <a class="btn btn-outline-primary" href="${ctx}/corrida"><i class="bi bi-house-door me-1"></i>Comprar otro viaje</a>
        </div>
    </div>
</div>

<h2 class="h5 mb-3">Tus boletos</h2>
<c:forEach items="${boletos}" var="b">
    <c:set var="boletoActual" value="${b}" scope="request"/>
    <jsp:include page="/layout/boleto.jsp"/>
</c:forEach>
<jsp:include page="/layout/footer.jsp"/>
