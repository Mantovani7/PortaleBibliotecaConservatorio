<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ attribute name="scelta" required="false"
              description="Id della persona gia' scelta, oppure 'nuovo'" %>
<%@ attribute name="ruolo" required="false"
              description="Etichetta del ruolo gia' scelto" %>
<%@ attribute name="nome" required="false" %>
<%@ attribute name="cognome" required="false" %>

<c:set var="sceltaId"
       value="${not empty scelta and scelta ne 'nuovo' ? scelta : 0}"/>

<div class="contrib ${scelta eq 'nuovo' ? 'aperta' : ''}">

  <div class="riga">
    <select name="personaId" aria-label="Persona" title="Persona">
      <option value="">&mdash; scegli una persona &mdash;</option>
      <c:forEach var="p" items="${requestScope.persone}">
        <option value="${p.id}" ${sceltaId eq p.id ? 'selected' : ''}>
          <c:out value="${p.etichetta}"/></option>
      </c:forEach>
      <option value="nuovo" ${scelta eq 'nuovo' ? 'selected' : ''}>Non &egrave;
        in elenco: la scrivo io&#8230;</option>
    </select>

    <select name="ruolo" aria-label="Ruolo" title="Ruolo">
      <option value="">&mdash; ruolo &mdash;</option>
      <c:forEach var="r" items="${requestScope.ruoli}">
        <option value="${r.etichetta}" ${ruolo eq r.etichetta ? 'selected' : ''}>
          <c:out value="${r.etichetta}"/></option>
      </c:forEach>
    </select>

    <button class="via" type="button" title="Togli questa riga"
            aria-label="Togli questa riga">&times;</button>
  </div>

  <div class="nuova">
    <input name="nome" type="text" maxlength="80" autocomplete="off"
           placeholder="Nome" aria-label="Nome della persona nuova" title="Nome della persona nuova"
           value="<c:out value='${nome}'/>">
    <input name="cognome" type="text" maxlength="80" autocomplete="off"
           placeholder="Cognome" aria-label="Cognome della persona nuova" title="Cognome della persona nuova"
           value="<c:out value='${cognome}'/>">
  </div>

  <p class="avvisino">La persona entra in archivio insieme al documento.
    Prima di salvare, controlla che non ci sia gi&agrave; scritta in un altro
    modo.</p>
</div>
