<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%-- Resumen de los boletos que el cliente compro en este navegador --%>
<jsp:include page="/layout/header.jsp">
    <jsp:param name="titulo" value="Mis boletos"/>
    <jsp:param name="activo" value="mis"/>
</jsp:include>

<jsp:include page="/layout/navegacion.jsp"/>

<h1 class="h4 mb-3"><i class="bi bi-ticket-detailed me-2"></i>Mis boletos</h1>

<c:choose>
    <c:when test="${empty boletos}">
        <div class="card shadow-sm">
            <div class="card-body text-center py-5">
                <i class="bi bi-ticket-perforated fs-1 text-muted"></i>
                <p class="mt-2 mb-1">Todavía no tienes boletos comprados en este navegador.</p>
                <p class="text-muted small">Si compraste en otro lado, búscalo con tu folio en <a href="${ctx}/boleto">Consultar boleto</a>.</p>
                <a class="btn btn-warning fw-bold" href="${ctx}/corrida"><i class="bi bi-search me-1"></i>Buscar un viaje</a>
            </div>
        </div>
    </c:when>
    <c:otherwise>
        <%-- Resumen rapido --%>
        <div class="row g-3 mb-4">
            <div class="col-6 col-md-3"><div class="card shadow-sm h-100"><div class="card-body text-center">
                <div class="fs-3 fw-bold">${boletos.size()}</div><small class="text-muted">boletos comprados</small></div></div></div>
            <div class="col-6 col-md-3"><div class="card shadow-sm h-100"><div class="card-body text-center">
                <div class="fs-3 fw-bold text-success">${vigentes}</div><small class="text-muted">vigentes</small></div></div></div>
            <div class="col-6 col-md-3"><div class="card shadow-sm h-100"><div class="card-body text-center">
                <div class="fs-3 fw-bold text-danger">${cancelados}</div><small class="text-muted">cancelados</small></div></div></div>
            <div class="col-6 col-md-3"><div class="card shadow-sm h-100"><div class="card-body text-center">
                <div class="fs-3 fw-bold"><fmt:formatNumber value="${pagado}" pattern="$#,##0.00"/></div><small class="text-muted">total pagado</small></div></div></div>
        </div>

        <c:if test="${not empty proximo}">
            <div class="alert alert-info d-flex align-items-center gap-2">
                <i class="bi bi-bus-front fs-4"></i>
                <div>
                    <strong>Tu próximo viaje:</strong> <c:out value="${proximo.corrida.ruta.nombre}"/>,
                    el ${proximo.corrida.fechaTexto} a las ${proximo.corrida.horaTexto} hrs · asiento ${proximo.asiento}
                    (folio <span class="folio">${proximo.folio}</span>).
                </div>
            </div>
        </c:if>

        <%-- Tabla corta para ver todo de un vistazo --%>
        <div class="card shadow-sm mb-4">
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0">
                    <thead class="table-light">
                    <tr><th>Folio</th><th>Viaje</th><th>Salida</th><th>Asiento</th><th>Pasajero</th><th>Estado</th></tr>
                    </thead>
                    <tbody>
                    <c:forEach items="${boletos}" var="b">
                        <tr>
                            <td><a class="folio" href="#${b.folio}">${b.folio}</a></td>
                            <td><c:out value="${b.corrida.ruta.nombre}"/></td>
                            <td>${b.corrida.fechaTexto} ${b.corrida.horaTexto}</td>
                            <td>${b.asiento}</td>
                            <td><c:out value="${b.pasajero.nombre}"/></td>
                            <td><span class="badge ${b.estado.name() == 'ACTIVO' ? 'bg-success' : (b.estado.name() == 'MODIFICADO' ? 'bg-warning text-dark' : 'bg-danger')}">${b.estado.etiqueta}</span></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>

        <%-- Cada boleto completo, con el mismo diseno que al comprarlo --%>
        <c:forEach items="${boletos}" var="b">
            <div id="${b.folio}">
                <c:set var="boletoActual" value="${b}" scope="request"/>
                <jsp:include page="/layout/boleto.jsp">
                    <jsp:param name="acciones" value="si"/>
                    <jsp:param name="volver" value="/boleto?action=mis"/>
                </jsp:include>
            </div>
        </c:forEach>
        <p class="text-muted small">Reembolso al cancelar: 100% si faltan 24 h o más para la salida, 50% si faltan 2 h o más, y 0% si falta menos.</p>
    </c:otherwise>
</c:choose>
<jsp:include page="/layout/footer.jsp"/>
