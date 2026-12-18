<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ attribute name="scelta" required="false"
              description="Id del tag gia' scelto, oppure 'nuovo'" %>
<%@ attribute name="nome" required="false"
              description="Il nome scritto a mano, quando scelta e' 'nuovo'" %>

<c:set var="sceltaId"
       value="${not empty scelta and scelta ne 'nuovo' ? scelta : 0}"/>

<div class="tagriga ${scelta eq 'nuovo' ? 'aperta' : ''}">

  <div class="riga">
    <select name="tagId" aria-label="Tag" title="Tag">
      <option value="">&mdash; scegli un tag &mdash;</option>
      <c:forEach var="t" items="${applicationScope.tag}">
        <option value="${t.id}" ${sceltaId eq t.id ? 'selected' : ''}>
          <c:out value="${t.nome}"/></option>
      </c:forEach>
      <option value="nuovo" ${scelta eq 'nuovo' ? 'selected' : ''}>Non c&rsquo;&egrave;:
        la scrivo io&#8230;</option>
    </select>

    <button class="via" type="button" title="Togli questo tag"
            aria-label="Togli questo tag">&times;</button>
  </div>

  <div class="nuova">
    <input name="tagNuovo" type="text" maxlength="80" autocomplete="off"
           placeholder="Nuovo tag" aria-label="Nuovo tag" title="Nuovo tag"
           value="<c:out value='${nome}'/>">
  </div>
</div>
