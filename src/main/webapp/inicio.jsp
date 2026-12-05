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
                <form action="${ctx}/corrida" method="get" autocomplete="off">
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

                    <ul class="list-group my-4">
                        <li class="list-group-item d-flex justify-content-between align-items-center">
                            <span>General <small class="text-muted">(12 a 59 años)</small></span>
                            <span class="stepper input-group w-auto">
                                <button type="button" class="btn btn-outline-secondary" data-d="-1">−</button>
                                <input type="number" name="adultos" value="1" min="0" max="9" class="form-control" readonly>
                                <button type="button" class="btn btn-outline-secondary" data-d="1">+</button>
                            </span>
                        </li>
                        <li class="list-group-item d-flex justify-content-between align-items-center">
                            <span>Niños <small class="text-muted">(hasta 12 años · 50%)</small></span>
                            <span class="stepper input-group w-auto">
                                <button type="button" class="btn btn-outline-secondary" data-d="-1">−</button>
                                <input type="number" name="ninos" value="0" min="0" max="9" class="form-control" readonly>
                                <button type="button" class="btn btn-outline-secondary" data-d="1">+</button>
                            </span>
                        </li>
                        <li class="list-group-item d-flex justify-content-between align-items-center">
                            <span>Tercera edad <small class="text-muted">(60+ · 50%)</small></span>
                            <span class="stepper input-group w-auto">
                                <button type="button" class="btn btn-outline-secondary" data-d="-1">−</button>
                                <input type="number" name="mayores" value="0" min="0" max="9" class="form-control" readonly>
                                <button type="button" class="btn btn-outline-secondary" data-d="1">+</button>
                            </span>
                        </li>
                    </ul>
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
                <a class="btn btn-outline-primary" href="${ctx}/boleto"><i class="bi bi-ticket-perforated me-1"></i>Consultar mi boleto</a>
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

    document.querySelectorAll('.stepper').forEach(function (s) {
        var input = s.querySelector('input');
        s.querySelectorAll('button').forEach(function (b) {
            b.addEventListener('click', function () {
                var v = parseInt(input.value, 10) + parseInt(b.dataset.d, 10);
                input.value = Math.max(0, Math.min(9, v));
            });
        });
    });
</script>
<jsp:include page="/layout/footer.jsp"/>