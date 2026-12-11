<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/layout/header.jsp">
    <jsp:param name="titulo" value="Corridas disponibles"/>
    <jsp:param name="activo" value="inicio"/>
</jsp:include>

<c:url var="urlHora" value="/corrida">
    <c:param name="action" value="buscar"/>
    <c:param name="origen" value="${param.origen}"/><c:param name="destino" value="${param.destino}"/>
    <c:param name="fecha" value="${param.fecha}"/>
    <c:param name="adultos" value="${adultos}"/><c:param name="estudiantes" value="${estudiantes}"/><c:param name="ninos" value="${ninos}"/><c:param name="mayores" value="${mayores}"/>
    <c:param name="orden" value="hora"/>
</c:url>
<c:url var="urlPrecio" value="/corrida">
    <c:param name="action" value="buscar"/>
    <c:param name="origen" value="${param.origen}"/><c:param name="destino" value="${param.destino}"/>
    <c:param name="fecha" value="${param.fecha}"/>
    <c:param name="adultos" value="${adultos}"/><c:param name="estudiantes" value="${estudiantes}"/><c:param name="ninos" value="${ninos}"/><c:param name="mayores" value="${mayores}"/>
    <c:param name="orden" value="precio"/>
</c:url>

<c:url var="urlCambiar" value="/corrida">
    <c:param name="origen" value="${param.origen}"/><c:param name="destino" value="${param.destino}"/>
    <c:param name="fecha" value="${param.fecha}"/>
    <c:param name="adultos" value="${adultos}"/><c:param name="estudiantes" value="${estudiantes}"/><c:param name="ninos" value="${ninos}"/><c:param name="mayores" value="${mayores}"/>
</c:url>
<jsp:include page="/layout/navegacion.jsp">
    <jsp:param name="regresar" value="${urlCambiar}"/>
    <jsp:param name="textoRegresar" value="Cambiar búsqueda"/>
</jsp:include>
<div class="card shadow-sm">
    <div class="card-body">
        <h1 class="h4">Corridas disponibles</h1>
        <p class="text-muted">
            <strong><c:out value="${empty param.origen ? 'Cualquier origen' : param.origen}"/></strong> →
            <strong><c:out value="${empty param.destino ? 'Cualquier destino' : param.destino}"/></strong>
            <c:if test="${not empty param.fecha}"> · <c:out value="${param.fecha}"/></c:if>
            · ${total} pasajero(s)
            <c:if test="${estudiantes > 0}">(${estudiantes} estudiante(s))</c:if>
        </p>
        <div class="mb-3">
            Ordenar por:
            <a href="${urlHora}" class="btn btn-sm ${orden != 'precio' ? 'btn-primary' : 'btn-outline-primary'}">Hora de salida</a>
            <a href="${urlPrecio}" class="btn btn-sm ${orden == 'precio' ? 'btn-primary' : 'btn-outline-primary'}">Precio</a>
        </div>

        <c:choose>
            <c:when test="${empty corridas}">
                <div class="text-center text-muted py-5">
                    <i class="bi bi-calendar-x fs-1 d-block mb-2"></i>
                    No encontramos corridas con esos datos. Prueba con otra fecha, otro horario u otra ciudad.
                    <div class="mt-3"><a class="btn btn-primary" href="<c:out value='${urlCambiar}'/>"><i class="bi bi-arrow-left me-1"></i>Cambiar búsqueda</a></div>
                </div>
            </c:when>
            <c:otherwise>
                <div class="list-group list-group-flush">
                    <c:forEach items="${corridas}" var="c">
                        <div class="list-group-item py-3">
                            <div class="row align-items-center g-3">
                                <div class="col-4 col-md-3">
                                    <div class="fs-4 fw-bold text-primary">${c.horaTexto} hrs.</div>
                                    <small class="text-muted d-block">${c.fechaTexto}</small>
                                    <small class="text-muted"><i class="bi bi-clock"></i> Duración: ${c.ruta.duracion}</small>
                                </div>
                                <div class="col-8 col-md-5">
                                    <strong><c:out value="${c.ruta.nombre}"/></strong><br>
                                    <small class="text-muted">Autobús ${c.autobus.numeroEconomico}</small><br>
                                    <span class="badge ${c.estado == 'Disponible' ? 'bg-success' : 'bg-warning text-dark'} mt-1">${c.estado}</span>
                                    <small class="text-muted ms-1">
                                        <c:choose>
                                            <c:when test="${c.llena}">Sin lugares · ${c.enEspera} en lista de espera</c:when>
                                            <c:otherwise>${c.libres} asientos disponibles</c:otherwise>
                                        </c:choose>
                                    </small>
                                </div>
                                <div class="col-12 col-md-4 text-md-end">
                                    <small class="text-muted d-block">Precio</small>
                                    <div class="fs-4 fw-bold text-dark mb-1"><fmt:formatNumber value="${c.ruta.precioBase}" pattern="$#,##0.00"/></div>
                                    <c:url var="urlAsientos" value="/corrida">
                                        <c:param name="action" value="asientos"/>
                                        <c:param name="idCorrida" value="${c.id}"/>
                                        <c:param name="adultos" value="${adultos}"/><c:param name="estudiantes" value="${estudiantes}"/><c:param name="ninos" value="${ninos}"/><c:param name="mayores" value="${mayores}"/>
                                    </c:url>
                                    <a class="btn ${c.llena ? 'btn-outline-secondary' : 'btn-primary'}" href="${urlAsientos}">
                                        ${c.llena ? 'Lista de espera' : 'Seleccionar'}
                                    </a>
                                </div>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>
<jsp:include page="/layout/footer.jsp"/>