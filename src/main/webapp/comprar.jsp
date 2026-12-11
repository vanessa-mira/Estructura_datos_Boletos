<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/layout/header.jsp">
    <jsp:param name="titulo" value="Datos del pasajero"/>
    <jsp:param name="activo" value="inicio"/>
</jsp:include>

<c:url var="urlAtras" value="/corrida">
    <c:param name="action" value="asientos"/>
    <c:param name="idCorrida" value="${corrida.id}"/>
    <c:param name="adultos" value="${adultos}"/><c:param name="estudiantes" value="${estudiantes}"/><c:param name="ninos" value="${ninos}"/><c:param name="mayores" value="${mayores}"/>
</c:url>
<jsp:include page="/layout/navegacion.jsp">
    <jsp:param name="regresar" value="${urlAtras}"/>
    <jsp:param name="textoRegresar" value="Cambiar asientos"/>
</jsp:include>

<div class="card shadow-sm">
    <div class="card-body">
        <h1 class="h4">Datos de los pasajeros</h1>
        <p class="text-muted">
            <strong><c:out value="${corrida.ruta.nombre}"/></strong> · ${corrida.fechaTexto} · ${corrida.horaTexto}
            · Precio base <fmt:formatNumber value="${corrida.ruta.precioBase}" pattern="$#,##0.00"/>
        </p>
        <p class="small text-muted mb-3">
            <i class="bi bi-info-circle me-1"></i>El tipo de cada pasajero ya lo elegiste en el inicio.
            Si necesitas cambiarlo, <a href="${ctx}/corrida">vuelve al inicio</a>.
        </p>

        <form action="${ctx}/boleto" method="post" novalidate>
            <input type="hidden" name="action" value="comprar">
            <input type="hidden" name="idCorrida" value="${corrida.id}">
            <input type="hidden" name="adultos" value="${adultos}">
            <input type="hidden" name="estudiantes" value="${estudiantes}">
            <input type="hidden" name="ninos" value="${ninos}">
            <input type="hidden" name="mayores" value="${mayores}">
            <c:forEach items="${filas}" var="f" varStatus="st">
                <input type="hidden" name="asientos" value="${f.asiento}">
                <fieldset class="border rounded p-3 mb-3 ${f.conError ? 'border-danger' : ''}">
                    <legend class="float-none w-auto px-2 fs-6 fw-bold text-primary">
                        Asiento ${f.asiento}
                        <%-- El tipo ya no se elige aqui: viene del inicio --%>
                        <span class="badge bg-primary-subtle text-primary-emphasis ms-1">${f.tipo.etiqueta}<c:if test="${f.tipo.porcentaje > 0}"> −${f.tipo.porcentaje}%</c:if></span>
                    </legend>
                    <div class="row g-3 align-items-start">
                        <div class="col-md-6">
                            <label class="form-label fw-semibold" for="nombre_${st.index}">Nombre completo</label>
                            <input type="text" id="nombre_${st.index}" name="nombre_${st.index}"
                                   class="form-control ${not empty f.errorNombre ? 'is-invalid' : ''}"
                                   value="<c:out value='${f.nombre}'/>" maxlength="80" placeholder="Nombre y apellido">
                            <c:if test="${not empty f.errorNombre}"><div class="invalid-feedback"><c:out value="${f.errorNombre}"/></div></c:if>
                        </div>
                        <div class="col-md-3">
                            <label class="form-label fw-semibold" for="edad_${st.index}">Edad</label>
                            <input type="number" id="edad_${st.index}" name="edad_${st.index}"
                                   class="form-control ${not empty f.errorEdad ? 'is-invalid' : ''}"
                                   value="<c:out value='${f.edad}'/>" min="0" max="120">
                            <c:choose>
                                <c:when test="${not empty f.errorEdad}"><div class="invalid-feedback"><c:out value="${f.errorEdad}"/></div></c:when>
                                <c:when test="${f.tipo.nombre == 'NINO'}"><div class="form-text">De 0 a 12 años.</div></c:when>
                                <c:when test="${f.tipo.nombre == 'ADULTO_MAYOR'}"><div class="form-text">60 años o más.</div></c:when>
                                <c:when test="${f.tipo.nombre == 'ESTUDIANTE'}"><div class="form-text">6 años o más.</div></c:when>
                                <c:otherwise><div class="form-text">13 años o más.</div></c:otherwise>
                            </c:choose>
                        </div>
                        <div class="col-md-3">
                            <span class="form-label fw-semibold d-block">Precio</span>
                            <span class="fs-5 fw-bold"><fmt:formatNumber value="${f.precio}" pattern="$#,##0.00"/></span>
                        </div>
                    </div>
                </fieldset>
            </c:forEach>

            <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 border-top pt-3">
                <span class="fs-5">Total a pagar: <strong><fmt:formatNumber value="${totalPagar}" pattern="$#,##0.00"/></strong></span>
                <button class="btn btn-success btn-lg" type="submit"><i class="bi bi-check2-circle me-1"></i>Confirmar compra</button>
            </div>
        </form>
    </div>
</div>
<jsp:include page="/layout/footer.jsp"/>
