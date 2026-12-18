<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="l"  tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c"  uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<l:page titolo="Accesso bibliotecari" interna="true">

  <div class="accesso">
    <div class="riquadro">

      <img class="incisione" src="${pageContext.request.contextPath}/img/logo.png"
           alt="Biblioteca del Conservatorio" width="200" height="69">

      <h1>Accesso area amministrativa</h1>
      <p class="sotto">Accedi alla tua area riservata</p>

      <form action="${pageContext.request.contextPath}/Login" method="POST">

        <label class="campo" for="username">
          <span>Nome utente</span>

          <input id="username" name="username" type="text"
                 value="${fn:escapeXml(param.username)}" title="Nome utente"
                 required autocomplete="username" autofocus>
        </label>

        <label class="campo" for="password">
          <span>Password</span>
          <input id="password" name="password" type="password" title="Password"
                 required autocomplete="current-password">
        </label>

        <c:if test="${not empty errore}">
          <p class="errore-accesso" role="alert">Nome utente o password non validi.</p>
        </c:if>

        <button class="bottone" type="submit" title="Accedi">Accedi</button>
      </form>
    </div>
  </div>

</l:page>
