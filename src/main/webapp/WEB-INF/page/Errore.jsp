<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="l" tagdir="/WEB-INF/tags" %>

<l:page titolo="Qualcosa è andato storto" interna="true"
        descrizione="Si è verificato un problema durante il caricamento della pagina.">

  <div class="errore">
    <h1>Qualcosa è andato storto</h1>
    <p>Non siamo riusciti a mostrarti questa pagina. Riprova fra poco: se il
       problema continua, segnalalo alla biblioteca.</p>

    <div class="azioni">
      <a class="bottone" href="${pageContext.request.contextPath}/" title="Torna alla home">Torna alla home</a>
    </div>
  </div>
</l:page>
