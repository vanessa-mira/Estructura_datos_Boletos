<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Aviso cuando algo no se puede hacer: explica que paso y deja botones para regresar --%>
<jsp:include page="/layout/header.jsp">
    <jsp:param name="titulo" value="Aviso"/>
    <jsp:param name="activo" value="inicio"/>
</jsp:include>

<div class="row justify-content-center">
    <div class="col-lg-7">
        <div class="card shadow-sm border-warning">
            <div class="card-body p-4 text-center">
                <i class="bi bi-exclamation-circle text-warning" style="font-size: 3rem;"></i>
                <h1 class="h4 mt-2"><c:out value="${avisoTitulo}"/></h1>
                <p class="text-muted"><c:out value="${avisoMensaje}"/></p>
                <div class="d-flex justify-content-center">
                    <jsp:include page="/layout/navegacion.jsp"/>
                </div>
            </div>
        </div>
    </div>
</div>
<jsp:include page="/layout/footer.jsp"/>
