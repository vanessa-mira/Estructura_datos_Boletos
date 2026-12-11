<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/layout/header.jsp">
    <jsp:param name="titulo" value="Compra tus boletos"/>
    <jsp:param name="activo" value="inicio"/>
</jsp:include>

<div class="text-center mb-4">
    <h1 class="display-6 fw-bold text-primary-emphasis">Compra tu boleto sin filas</h1>
    <p class="text-muted mb-0">Elige tu viaje, escoge tu asiento en el mapa del camión y listo.</p>
</div>

<div class="row justify-content-center">
    <div class="col-lg-7">
        <div class="card shadow-sm mb-4">
            <div class="card-body p-4">
                <h2 class="h5 mb-3"><i class="bi bi-geo-alt me-2"></i>Escoge tu destino</h2>
                <form id="formBuscar" action="${ctx}/corrida" method="get" autocomplete="off" novalidate
                      data-origen="<c:out value='${param.origen}'/>" data-destino="<c:out value='${param.destino}'/>"
                      data-fecha="<c:out value='${param.fecha}'/>" data-hora="<c:out value='${param.hora}'/>">
                    <input type="hidden" name="action" value="buscar">
                    <div class="row g-3">
                        <div class="col-md-6">
                            <label class="form-label fw-semibold">De</label>
                            <select name="origen" id="origen" class="form-select" required>
                                <option value="">Elige el origen</option>
                            </select>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label fw-semibold">A</label>
                            <select name="destino" id="destino" class="form-select" required disabled>
                                <option value="">Primero elige el origen</option>
                            </select>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label fw-semibold">Fecha de salida</label>
                            <select name="fecha" id="fecha" class="form-select" required disabled>
                                <option value="">Primero elige el destino</option>
                            </select>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label fw-semibold">Horario</label>
                            <select name="hora" id="hora" class="form-select" disabled>
                                <option value="">Primero elige la fecha</option>
                            </select>
                        </div>
                    </div>

                    <%-- Tipo de pasajeros: se elige aqui una sola vez y ya no se vuelve a pedir en la compra --%>
                    <h2 class="h6 fw-semibold mt-4 mb-2"><i class="bi bi-people me-2"></i>¿Quiénes viajan?</h2>
                    <ul class="list-group mb-2">
                        <li class="list-group-item d-flex justify-content-between align-items-center">
                            <span>General <small class="text-muted">(13 años en adelante)</small></span>
                            <span class="stepper input-group w-auto">
                                <button type="button" class="btn btn-outline-secondary" data-d="-1" aria-label="Quitar general">−</button>
                                <input type="number" name="adultos" value="<c:out value='${empty param.adultos ? 1 : param.adultos}'/>" min="0" max="9" class="form-control" readonly>
                                <button type="button" class="btn btn-outline-secondary" data-d="1" aria-label="Agregar general">+</button>
                            </span>
                        </li>
                        <li class="list-group-item d-flex justify-content-between align-items-center">
                            <span>Estudiante <small class="text-muted">(con credencial · 20%)</small></span>
                            <span class="stepper input-group w-auto">
                                <button type="button" class="btn btn-outline-secondary" data-d="-1" aria-label="Quitar estudiante">−</button>
                                <input type="number" name="estudiantes" value="<c:out value='${empty param.estudiantes ? 0 : param.estudiantes}'/>" min="0" max="9" class="form-control" readonly>
                                <button type="button" class="btn btn-outline-secondary" data-d="1" aria-label="Agregar estudiante">+</button>
                            </span>
                        </li>
                        <li class="list-group-item d-flex justify-content-between align-items-center">
                            <span>Niños <small class="text-muted">(hasta 12 años · 50%)</small></span>
                            <span class="stepper input-group w-auto">
                                <button type="button" class="btn btn-outline-secondary" data-d="-1" aria-label="Quitar niño">−</button>
                                <input type="number" name="ninos" value="<c:out value='${empty param.ninos ? 0 : param.ninos}'/>" min="0" max="9" class="form-control" readonly>
                                <button type="button" class="btn btn-outline-secondary" data-d="1" aria-label="Agregar niño">+</button>
                            </span>
                        </li>
                        <li class="list-group-item d-flex justify-content-between align-items-center">
                            <span>Tercera edad <small class="text-muted">(60+ · 50%)</small></span>
                            <span class="stepper input-group w-auto">
                                <button type="button" class="btn btn-outline-secondary" data-d="-1" aria-label="Quitar tercera edad">−</button>
                                <input type="number" name="mayores" value="<c:out value='${empty param.mayores ? 0 : param.mayores}'/>" min="0" max="9" class="form-control" readonly>
                                <button type="button" class="btn btn-outline-secondary" data-d="1" aria-label="Agregar tercera edad">+</button>
                            </span>
                        </li>
                    </ul>
                    <div class="d-flex justify-content-between small mb-3">
                        <span class="text-muted">Máximo 9 boletos por compra.</span>
                        <strong id="totalPasajeros">1 pasajero(s)</strong>
                    </div>
                    <%-- Aqui se explica que esta mal antes de enviar --%>
                    <div id="avisoPasajeros" class="alert alert-danger py-2 d-none" role="alert"></div>
                    <button class="btn btn-warning btn-lg w-100 fw-bold" type="submit"><i class="bi bi-search me-2"></i>Buscar</button>
                </form>
            </div>
        </div>

        <div class="card shadow-sm">
            <div class="card-body d-flex justify-content-between align-items-center flex-wrap gap-2">
                <div>
                    <h2 class="h6 mb-1">¿Ya compraste?</h2>
                    <small class="text-muted">Consulta, modifica o cancela tu boleto con tu folio o tu nombre.</small>
                </div>
                <div class="d-flex flex-wrap gap-2">
                    <a class="btn btn-primary" href="${ctx}/boleto?action=mis"><i class="bi bi-ticket-detailed me-1"></i>Mis boletos<c:if test="${numMisBoletos > 0}"> (${numMisBoletos})</c:if></a>
                    <a class="btn btn-outline-primary" href="${ctx}/boleto"><i class="bi bi-search me-1"></i>Consultar por folio</a>
                </div>
            </div>
        </div>
    </div>
</div>

<script>
    // Corridas que todavia se pueden vender (vienen del servidor, ya ordenadas por salida)
    var salidas = [
            <c:forEach items="${salidas}" var="s">{o: "<c:out value='${s.ruta.origen}'/>", d: "<c:out value='${s.ruta.destino}'/>", f: "${s.fechaIso}", ft: "${s.fechaTexto}", h: "${s.horaTexto}", libres: ${s.libres}},
        </c:forEach>
    ];

    var origen = document.getElementById('origen');
    var destino = document.getElementById('destino');
    var fecha = document.getElementById('fecha');
    var hora = document.getElementById('hora');

    // Convierte entidades HTML (por ejemplo &#039;) de vuelta a texto normal
    function texto(t) {
        var tmp = document.createElement('textarea');
        tmp.innerHTML = t;
        return tmp.value;
    }
    salidas.forEach(function (s) { s.o = texto(s.o); s.d = texto(s.d); });

    // Llena un select con opciones [valor, etiqueta] sin repetir
    function llenar(select, inicial, opciones) {
        select.innerHTML = '';
        select.appendChild(new Option(inicial, ''));
        var vistos = [];
        opciones.forEach(function (op) {
            if (vistos.indexOf(op[0]) !== -1) return;
            vistos.push(op[0]);
            select.appendChild(new Option(op[1], op[0]));
        });
        select.disabled = vistos.length === 0;
    }

    function delaRuta(s) { return s.o === origen.value && s.d === destino.value; }

    // 1) Origenes que tienen corridas
    llenar(origen, 'Elige el origen',
        salidas.map(function (s) { return [s.o, s.o]; }).sort());

    // 2) Al elegir origen: solo los destinos a los que hay viajes desde ahi
    origen.addEventListener('change', function () {
        llenar(destino, 'Elige el destino', salidas
            .filter(function (s) { return s.o === origen.value; })
            .map(function (s) { return [s.d, s.d]; }).sort());
        llenar(fecha, 'Primero elige el destino', []);
        llenar(hora, 'Primero elige la fecha', []);
    });

    // 3) Al elegir destino: solo las fechas con salidas de esa ruta
    destino.addEventListener('change', function () {
        llenar(fecha, 'Elige la fecha', salidas.filter(delaRuta)
            .map(function (s) { return [s.f, s.ft]; }));
        llenar(hora, 'Primero elige la fecha', []);
    });

    // 4) Al elegir fecha: solo los horarios guardados para esa ruta y ese dia
    fecha.addEventListener('change', function () {
        llenar(hora, 'Todos los horarios', salidas
            .filter(function (s) { return delaRuta(s) && s.f === fecha.value; })
            .map(function (s) {
                return [s.h, s.h + ' hrs · ' + (s.libres > 0 ? s.libres + ' lugares' : 'llena (lista de espera)')];
            }));
    });

    // ---- Pasajeros: botones + / − y validacion antes de buscar ----
    var form = document.getElementById('formBuscar');
    var aviso = document.getElementById('avisoPasajeros');
    function cantidad(nombre) { return parseInt(form.elements[nombre].value, 10) || 0; }
    function totalPasajeros() {
        return cantidad('adultos') + cantidad('estudiantes') + cantidad('ninos') + cantidad('mayores');
    }
    function mostrarTotal() {
        document.getElementById('totalPasajeros').textContent = totalPasajeros() + ' pasajero(s)';
    }
    document.querySelectorAll('.stepper').forEach(function (s) {
        var input = s.querySelector('input');
        s.querySelectorAll('button').forEach(function (b) {
            b.addEventListener('click', function () {
                var d = parseInt(b.dataset.d, 10);
                if (d > 0 && totalPasajeros() >= 9) {           // no pasar de 9 boletos
                    aviso.textContent = 'Puedes comprar máximo 9 boletos por compra.';
                    aviso.classList.remove('d-none');
                    return;
                }
                input.value = Math.max(0, Math.min(9, parseInt(input.value, 10) + d));
                aviso.classList.add('d-none');
                mostrarTotal();
            });
        });
    });
    mostrarTotal();

    // Antes de enviar: decir exactamente que falta (el servidor vuelve a revisar todo)
    form.addEventListener('submit', function (e) {
        var errores = [];
        if (!origen.value) errores.push('Elige la ciudad de origen.');
        if (!destino.value) errores.push('Elige la ciudad de destino.');
        if (!fecha.value) errores.push('Elige la fecha de salida.');
        if (totalPasajeros() === 0) errores.push('Agrega al menos un pasajero.');
        if (cantidad('ninos') > 0 && cantidad('adultos') + cantidad('estudiantes') + cantidad('mayores') === 0) {
            errores.push('Los niños no pueden viajar solos: agrega al menos un pasajero General, Estudiante o Tercera edad.');
        }
        if (errores.length > 0) {
            e.preventDefault();
            aviso.innerHTML = '<strong>Revisa tu búsqueda:</strong><ul class="mb-0"></ul>';
            errores.forEach(function (t) {
                var li = document.createElement('li');
                li.textContent = t;
                aviso.querySelector('ul').appendChild(li);
            });
            aviso.classList.remove('d-none');
            aviso.scrollIntoView({behavior: 'smooth', block: 'center'});
        }
    });

    // Si el servidor regreso un error, volver a dejar elegido lo que ya se habia escogido
    function elegir(select, valor) {
        if (!valor) return;
        for (var i = 0; i < select.options.length; i++) {
            if (select.options[i].value === valor) {
                select.value = valor;
                select.dispatchEvent(new Event('change'));
                return;
            }
        }
    }
    elegir(origen, form.dataset.origen);
    elegir(destino, form.dataset.destino);
    elegir(fecha, form.dataset.fecha);
    elegir(hora, form.dataset.hora);
</script>
<jsp:include page="/layout/footer.jsp"/>