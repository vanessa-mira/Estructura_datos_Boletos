<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/layout/header.jsp">
    <jsp:param name="titulo" value="Elige tu asiento"/>
    <jsp:param name="activo" value="inicio"/>
</jsp:include>

<jsp:include page="/layout/navegacion.jsp">
    <jsp:param name="textoRegresar" value="Volver a los resultados"/>
</jsp:include>
<div class="card shadow-sm">
    <div class="card-body">
        <h1 class="h4">Elige tu asiento</h1>
        <p class="text-muted">
            <strong><c:out value="${corrida.ruta.nombre}"/></strong> · ${corrida.fechaTexto} · ${corrida.horaTexto}
            · Autobús ${corrida.autobus.numeroEconomico}
        </p>
        <div class="row g-2 mb-3 text-center">
            <div class="col-6 col-md-3"><div class="bg-light rounded p-2"><strong class="fs-5">${corrida.libres}</strong><br><small class="text-muted">libres</small></div></div>
            <div class="col-6 col-md-3"><div class="bg-light rounded p-2"><strong class="fs-5">${corrida.ocupados}</strong><br><small class="text-muted">ocupados</small></div></div>
            <div class="col-6 col-md-3"><div class="bg-light rounded p-2"><strong class="fs-5">${corrida.porcentajeOcupacion}%</strong><br><small class="text-muted">ocupación</small></div></div>
            <div class="col-6 col-md-3"><div class="bg-light rounded p-2"><strong class="fs-5">${corrida.enEspera}</strong><br><small class="text-muted">en espera</small></div></div>
        </div>

        <c:choose>
            <c:when test="${corrida.llena}">
                <div class="alert alert-warning">
                    Esta corrida está <strong>llena</strong>. Puedes anotarte en la lista de espera: si alguien cancela,
                    el asiento se asigna al primero de la fila (cola).
                </div>
                <form action="${ctx}/espera" method="post">
                    <input type="hidden" name="idCorrida" value="${corrida.id}">
                    <input type="hidden" name="adultos" value="${adultos}">
                    <input type="hidden" name="estudiantes" value="${estudiantes}">
                    <input type="hidden" name="ninos" value="${ninos}">
                    <input type="hidden" name="mayores" value="${mayores}">
                    <%-- Tipo sugerido: el primero que se eligio en el inicio (o el que ya se habia enviado) --%>
                    <c:choose>
                        <c:when test="${not empty param.tipo}"><c:set var="tipoEspera" value="${param.tipo}"/></c:when>
                        <c:when test="${adultos > 0}"><c:set var="tipoEspera" value="GENERAL"/></c:when>
                        <c:when test="${estudiantes > 0}"><c:set var="tipoEspera" value="ESTUDIANTE"/></c:when>
                        <c:when test="${mayores > 0}"><c:set var="tipoEspera" value="ADULTO_MAYOR"/></c:when>
                        <c:otherwise><c:set var="tipoEspera" value="NINO"/></c:otherwise>
                    </c:choose>
                    <div class="row g-3">
                        <div class="col-md-5">
                            <label class="form-label fw-semibold" for="esperaNombre">Nombre completo</label>
                            <input type="text" id="esperaNombre" name="nombre" class="form-control ${not empty errorNombre ? 'is-invalid' : ''}"
                                   value="<c:out value='${param.nombre}'/>" required minlength="3" maxlength="80" placeholder="Nombre y apellido">
                            <c:if test="${not empty errorNombre}"><div class="invalid-feedback"><c:out value="${errorNombre}"/></div></c:if>
                        </div>
                        <div class="col-md-3">
                            <label class="form-label fw-semibold" for="esperaEdad">Edad</label>
                            <input type="number" id="esperaEdad" name="edad" class="form-control ${not empty errorEdad ? 'is-invalid' : ''}"
                                   value="<c:out value='${param.edad}'/>" min="0" max="120" required>
                            <c:if test="${not empty errorEdad}"><div class="invalid-feedback"><c:out value="${errorEdad}"/></div></c:if>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label fw-semibold" for="esperaTipo">Tipo de pasajero</label>
                            <select id="esperaTipo" name="tipo" class="form-select">
                                <option value="GENERAL" ${tipoEspera == 'GENERAL' ? 'selected' : ''}>General</option>
                                <option value="ESTUDIANTE" ${tipoEspera == 'ESTUDIANTE' ? 'selected' : ''}>Estudiante</option>
                                <option value="NINO" ${tipoEspera == 'NINO' ? 'selected' : ''}>Niño</option>
                                <option value="ADULTO_MAYOR" ${tipoEspera == 'ADULTO_MAYOR' ? 'selected' : ''}>Tercera edad</option>
                            </select>
                        </div>
                    </div>
                    <button class="btn btn-primary mt-3" type="submit"><i class="bi bi-people me-1"></i>Anotarme en la lista de espera</button>
                </form>
            </c:when>
            <c:otherwise>
                <c:if test="${corrida.libres < total}">
                    <%-- No alcanzan los asientos: avisar en lugar de dejar al usuario atorado --%>
                    <div class="alert alert-warning">
                        <i class="bi bi-exclamation-triangle me-1"></i>
                        Solo quedan <strong>${corrida.libres}</strong> asiento(s) libre(s) y son <strong>${total}</strong> pasajero(s).
                        Regresa y elige otro horario, o cambia la cantidad de pasajeros en el inicio.
                    </div>
                </c:if>
                <p>Selecciona <strong>${total}</strong> asiento(s), uno por cada pasajero.</p>
                <form id="formAsientos" action="${ctx}/boleto" method="get">
                    <input type="hidden" name="action" value="comprar">
                    <input type="hidden" name="idCorrida" value="${corrida.id}">
                    <input type="hidden" name="adultos" value="${adultos}">
                    <input type="hidden" name="estudiantes" value="${estudiantes}">
                    <input type="hidden" name="ninos" value="${ninos}">
                    <input type="hidden" name="mayores" value="${mayores}">
                    <c:set var="tipoInput" value="checkbox" scope="request"/>
                    <c:set var="nombreInput" value="asientos" scope="request"/>
                    <jsp:include page="/layout/mapa.jsp"/>
                    <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 border-top pt-3 mt-3">
                        <span id="contador" class="fw-semibold">0 de ${total} seleccionado(s)</span>
                        <button id="btnContinuar" class="btn btn-primary" type="submit" disabled>Continuar con la compra</button>
                    </div>
                </form>
                <script>
                    (function () {
                        var total = ${total};
                        var form = document.getElementById('formAsientos');
                        var cont = document.getElementById('contador');
                        var btn = document.getElementById('btnContinuar');
                        function marcados() { return form.querySelectorAll('input[name=asientos]:checked').length; }
                        function actualizar() {
                            cont.textContent = marcados() + ' de ' + total + ' seleccionado(s)';
                            btn.disabled = marcados() !== total;
                        }
                        form.querySelectorAll('input[name=asientos]').forEach(function (b) {
                            b.addEventListener('change', function () {
                                if (marcados() > total) { b.checked = false; }
                                actualizar();
                            });
                        });
                        actualizar();
                    })();
                </script>
            </c:otherwise>
        </c:choose>
    </div>
</div>
<jsp:include page="/layout/footer.jsp"/>
