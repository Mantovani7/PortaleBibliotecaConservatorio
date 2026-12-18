<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="l" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<l:page titolo="Cambio password" interna="true">

  <div class="accesso">
    <div class="riquadro">

      <img class="incisione" src="${pageContext.request.contextPath}/img/logo.png"
           alt="Biblioteca del Conservatorio" width="200" height="69">

      <c:choose>
        <c:when test="${obbligatorio}">
          <h1>Scegli la tua password</h1>
          <p class="sotto">Stai entrando per la prima volta: sostituisci la
             password che ti e&#768; stata assegnata.</p>
        </c:when>
        <c:otherwise>
          <h1>Cambio password</h1>
          <p class="sotto">Scegli una nuova password per il tuo account.</p>
        </c:otherwise>
      </c:choose>

      <form action="${pageContext.request.contextPath}/Password" method="POST">

        <label class="campo" for="attuale">
          <span>${obbligatorio ? 'Password ricevuta' : 'Password attuale'}</span>
          <input id="attuale" name="attuale" type="password" title="${obbligatorio ? 'Password ricevuta' : 'Password attuale'}"
                 required autocomplete="current-password" autofocus>
        </label>

        <label class="campo" for="nuova">
          <span>Nuova password</span>
          <input id="nuova" name="nuova" type="password" title="Nuova password"
                 required minlength="8" autocomplete="new-password">

          <span class="aiuto">Almeno 8 caratteri.</span>
        </label>

        <label class="campo" for="conferma">
          <span>Ripeti la nuova password</span>
          <input id="conferma" name="conferma" type="password" title="Ripeti la nuova password"
                 required minlength="8" autocomplete="new-password">
        </label>

        <c:if test="${not empty errore}">
          <p class="errore-accesso" role="alert"><c:out value="${errore}"/></p>
        </c:if>

        <button class="bottone" type="submit" title="Salva la nuova password">Salva la nuova password</button>
      </form>

      <p class="fondo">
        <c:choose>
          <c:when test="${obbligatorio}">
            <a href="${pageContext.request.contextPath}/Logout" title="Esci senza cambiarla">Esci senza cambiarla</a>
          </c:when>
          <c:otherwise>
            <a href="${pageContext.request.contextPath}/Home" title="Torna alla gestione">Torna alla gestione</a>
          </c:otherwise>
        </c:choose>
      </p>

    </div>
  </div>

</l:page>
