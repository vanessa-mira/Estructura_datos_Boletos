<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%--
  Dibuja UN boleto con el mismo diseno en todas las pantallas
  (consultar, gracias, mis boletos e historial del administrador).
  Recibe en request: boletoActual (el Boleto a dibujar).
  Parametros (opcionales):
    acciones -> "si" para mostrar los botones de cambiar / cancelar
    volver   -> URL a donde regresar despues de cancelar
    vendedor -> "si" para mostrar quien lo vendio (administrador)
--%>
<c:set var="b" value="${requestScope.boletoActual}"/>
<div class="card shadow-sm mb-3 boleto ${b.estado.name() == 'CANCELADO' ? 'cancelado' : ''}">
    <div class="card-body">
        <div class="d-flex justify-content-between align-items-center">
            <span class="folio fs-5"><i class="bi bi-ticket-perforated me-1"></i>${b.folio}</span>
            <span class="badge ${b.estado.name() == 'ACTIVO' ? 'bg-success' : (b.estado.name() == 'MODIFICADO' ? 'bg-warning text-dark' : 'bg-danger')}">${b.estado.etiqueta}</span>
        </div>
        <h2 class="h5 mt-2 mb-3"><c:out value="${b.corrida.ruta.nombre}"/></h2>
        <div class="row g-3">
            <div class="col-6 col-md-3"><small class="text-muted d-block">Salida</small><strong>${b.corrida.fechaTexto} · ${b.corrida.horaTexto}</strong></div>
            <div class="col-6 col-md-3"><small class="text-muted d-block">Asiento</small><strong>${b.asiento}</strong></div>
            <div class="col-6 col-md-3"><small class="text-muted d-block">Autobús</small><strong>${b.corrida.autobus.numeroEconomico}</strong></div>
            <div class="col-6 col-md-3"><small class="text-muted d-block">Pasajero</small><strong><c:out value="${b.pasajero.nombre}"/></strong></div>
            <div class="col-6 col-md-3"><small class="text-muted d-block">Tipo</small><strong>${b.pasajero.tipo.etiqueta}, ${b.pasajero.edad} años</strong></div>
            <div class="col-6 col-md-3"><small class="text-muted d-block">Pagado</small><strong><fmt:formatNumber value="${b.precioPagado}" pattern="$#,##0.00"/></strong></div>
            <div class="col-6 col-md-3"><small class="text-muted d-block">Vendido</small><strong>${b.fechaVentaTexto}</strong></div>
            <c:if test="${b.estado.name() == 'CANCELADO'}">
                <div class="col-6 col-md-3"><small class="text-muted d-block">Reembolso</small><strong><fmt:formatNumber value="${b.reembolso}" pattern="$#,##0.00"/></strong></div>
            </c:if>
            <c:if test="${param.vendedor == 'si'}">
                <div class="col-6 col-md-3"><small class="text-muted d-block">Vendido por</small><strong><c:out value="${b.vendedor}"/></strong></div>
            </c:if>
        </div>
    </div>
    <c:if test="${param.acciones == 'si' and b.vigente and b.corrida.vendible}">
        <div class="card-footer d-flex flex-wrap gap-2 no-print">
            <a class="btn btn-outline-primary btn-sm" href="${ctx}/boleto?action=modificar&folio=${b.folio}"><i class="bi bi-pencil me-1"></i>Cambiar asiento / fecha</a>
            <form action="${ctx}/boleto" method="post" class="d-inline"
                  onsubmit="return confirm('¿Seguro que quieres cancelar el boleto ${b.folio}? El asiento quedará libre.');">
                <input type="hidden" name="action" value="cancelar">
                <input type="hidden" name="folio" value="${b.folio}">
                <input type="hidden" name="volver" value="<c:out value='${param.volver}'/>">
                <button class="btn btn-outline-danger btn-sm" type="submit"><i class="bi bi-x-circle me-1"></i>Cancelar boleto</button>
            </form>
        </div>
    </c:if>
</div>
