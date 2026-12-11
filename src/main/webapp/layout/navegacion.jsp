<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
  Botones para moverse entre pantallas: "Regresar" e "Ir al inicio".
  Parametros (opcionales):
    regresar      -> URL a la que regresa. Si no viene, regresa a la pagina anterior del navegador.
    textoRegresar -> texto del boton (por defecto "Regresar").
    sinInicio     -> "si" para no mostrar el boton de inicio.
--%>
<nav class="navegacion d-flex flex-wrap gap-2 mb-3 no-print" aria-label="Navegación">
    <c:choose>
        <c:when test="${not empty param.regresar}">
            <a class="btn btn-outline-secondary btn-sm" href="<c:out value='${param.regresar}'/>">
                <i class="bi bi-arrow-left me-1"></i><c:out value="${empty param.textoRegresar ? 'Regresar' : param.textoRegresar}"/>
            </a>
        </c:when>
        <c:otherwise>
            <button type="button" class="btn btn-outline-secondary btn-sm" onclick="history.back()">
                <i class="bi bi-arrow-left me-1"></i><c:out value="${empty param.textoRegresar ? 'Regresar' : param.textoRegresar}"/>
            </button>
        </c:otherwise>
    </c:choose>
    <c:if test="${param.sinInicio != 'si'}">
        <a class="btn btn-outline-primary btn-sm" href="${ctx}/corrida"><i class="bi bi-house-door me-1"></i>Ir al inicio</a>
    </c:if>
</nav>
