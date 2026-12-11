<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/layout/header.jsp">
    <jsp:param name="titulo" value="Consultar boleto"/>
    <jsp:param name="activo" value="boleto"/>
</jsp:include>

<jsp:include page="/layout/navegacion.jsp"/>

<div class="card shadow-sm mb-4 no-print">
    <div class="card-body">
        <h1 class="h4">Consultar boleto</h1>
        <p class="text-muted">Busca tu compra con el número de folio o con el nombre del pasajero.
            ¿Compraste en este navegador? Revisa <a href="${ctx}/boleto?action=mis">Mis boletos</a>.</p>
        <form action="${ctx}/boleto" method="get" class="row g-3 align-items-end">
            <div class="col-md-5">
                <label class="form-label fw-semibold">Folio</label>
                <input type="text" name="folio" class="form-control" placeholder="BUS-000001" value="<c:out value='${param.folio}'/>">
            </div>
            <div class="col-md-5">
                <label class="form-label fw-semibold">o nombre del pasajero</label>
                <input type="text" name="nombre" class="form-control" placeholder="Juan Pérez" value="<c:out value='${param.nombre}'/>">
            </div>
            <div class="col-md-2 d-grid">
                <button class="btn btn-primary" type="submit"><i class="bi bi-search me-1"></i>Buscar</button>
            </div>
        </form>
    </div>
</div>

<c:if test="${busco and empty boletos}">
    <div class="alert alert-warning">No encontramos ningún boleto con esos datos. Revisa el folio o el nombre.</div>
</c:if>

<c:forEach items="${boletos}" var="b">
    <%-- Mismo diseno de boleto en toda la app (layout/boleto.jsp) --%>
    <c:set var="boletoActual" value="${b}" scope="request"/>
    <jsp:include page="/layout/boleto.jsp">
        <jsp:param name="acciones" value="si"/>
    </jsp:include>
</c:forEach>

<c:if test="${not empty boletos}">
    <p class="text-muted small no-print">Reembolso al cancelar: 100% si faltan 24 h o más para la salida, 50% si faltan 2 h o más, y 0% si falta menos.</p>
</c:if>
<jsp:include page="/layout/footer.jsp"/>
