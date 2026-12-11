<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%-- Historial de boletos (solo administrador). Cada boleto se ve igual que cuando se compra. --%>
<jsp:include page="/layout/header.jsp">
    <jsp:param name="titulo" value="Historial de boletos"/>
    <jsp:param name="activo" value="historial"/>
</jsp:include>

<jsp:include page="/layout/navegacion.jsp"/>

<div class="card shadow-sm mb-4">
    <div class="card-body">
        <h1 class="h4 mb-3">Administración</h1>
        <jsp:include page="/layout/adminTabs.jsp"><jsp:param name="seccion" value="historial"/></jsp:include>

        <%-- Resumen de todas las ventas --%>
        <div class="row g-2 mb-4 text-center">
            <div class="col-6 col-md-2"><div class="bg-light rounded p-2"><strong class="fs-5">${totalBoletos}</strong><br><small class="text-muted">boletos</small></div></div>
            <div class="col-6 col-md-2"><div class="bg-light rounded p-2"><strong class="fs-5 text-success">${activos}</strong><br><small class="text-muted">activos</small></div></div>
            <div class="col-6 col-md-2"><div class="bg-light rounded p-2"><strong class="fs-5 text-warning-emphasis">${modificados}</strong><br><small class="text-muted">modificados</small></div></div>
            <div class="col-6 col-md-2"><div class="bg-light rounded p-2"><strong class="fs-5 text-danger">${cancelados}</strong><br><small class="text-muted">cancelados</small></div></div>
            <div class="col-6 col-md-2"><div class="bg-light rounded p-2"><strong class="fs-6"><fmt:formatNumber value="${vendido}" pattern="$#,##0.00"/></strong><br><small class="text-muted">vendido</small></div></div>
            <div class="col-6 col-md-2"><div class="bg-light rounded p-2"><strong class="fs-6"><fmt:formatNumber value="${reembolsado}" pattern="$#,##0.00"/></strong><br><small class="text-muted">reembolsado</small></div></div>
        </div>

        <%-- Filtros --%>
        <form action="${ctx}/boleto" method="get" class="row g-3 align-items-end">
            <input type="hidden" name="action" value="historial">
            <div class="col-md-6">
                <label class="form-label fw-semibold" for="q">Buscar</label>
                <input type="text" id="q" name="q" class="form-control" placeholder="Folio, pasajero o ciudad"
                       value="<c:out value='${param.q}'/>">
            </div>
            <div class="col-md-3">
                <label class="form-label fw-semibold" for="estado">Estado</label>
                <select id="estado" name="estado" class="form-select">
                    <option value="">Todos</option>
                    <c:forEach items="${estados}" var="e">
                        <option value="${e.name()}" ${param.estado == e.name() ? 'selected' : ''}>${e.etiqueta}</option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-3 d-flex gap-2">
                <button class="btn btn-primary flex-fill" type="submit"><i class="bi bi-funnel me-1"></i>Filtrar</button>
                <a class="btn btn-outline-secondary" href="${ctx}/boleto?action=historial" title="Quitar filtros"><i class="bi bi-x-lg"></i></a>
            </div>
        </form>
    </div>
</div>

<p class="text-muted">${encontrados} boleto(s) encontrado(s) · del más reciente al más antiguo · página ${pagina} de ${paginas}</p>

<c:if test="${empty boletos}">
    <div class="alert alert-warning">No hay boletos con esos filtros.</div>
</c:if>

<%-- Mismo diseno de boleto que ve el cliente al comprar (layout/boleto.jsp) --%>
<c:url var="urlVolver" value="/boleto">
    <c:param name="action" value="historial"/>
    <c:param name="q" value="${param.q}"/>
    <c:param name="estado" value="${param.estado}"/>
    <c:param name="pagina" value="${pagina}"/>
</c:url>
<%-- c:url agrega el contexto; para "volver" solo se necesita la ruta dentro de la app --%>
<c:set var="volverHistorial" value="${urlVolver.substring(ctx.length())}"/>
<c:forEach items="${boletos}" var="b">
    <c:set var="boletoActual" value="${b}" scope="request"/>
    <jsp:include page="/layout/boleto.jsp">
        <jsp:param name="acciones" value="si"/>
        <jsp:param name="vendedor" value="si"/>
        <jsp:param name="volver" value="${volverHistorial}"/>
    </jsp:include>
</c:forEach>

<%-- Paginas --%>
<c:if test="${paginas > 1}">
    <nav aria-label="Páginas del historial" class="no-print">
        <ul class="pagination justify-content-center flex-wrap">
            <c:url var="urlAnterior" value="/boleto">
                <c:param name="action" value="historial"/><c:param name="q" value="${param.q}"/>
                <c:param name="estado" value="${param.estado}"/><c:param name="pagina" value="${pagina - 1}"/>
            </c:url>
            <c:url var="urlSiguiente" value="/boleto">
                <c:param name="action" value="historial"/><c:param name="q" value="${param.q}"/>
                <c:param name="estado" value="${param.estado}"/><c:param name="pagina" value="${pagina + 1}"/>
            </c:url>
            <li class="page-item ${pagina == 1 ? 'disabled' : ''}"><a class="page-link" href="${urlAnterior}">&laquo; Anterior</a></li>
            <li class="page-item disabled"><span class="page-link">Página ${pagina} de ${paginas}</span></li>
            <li class="page-item ${pagina == paginas ? 'disabled' : ''}"><a class="page-link" href="${urlSiguiente}">Siguiente &raquo;</a></li>
        </ul>
    </nav>
</c:if>
<jsp:include page="/layout/footer.jsp"/>
