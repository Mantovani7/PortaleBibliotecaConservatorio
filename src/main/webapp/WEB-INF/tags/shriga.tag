<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ attribute name="scelta" required="false"
              description="Id dell'SH gia' scelto, oppure 'nuovo'" %>
<%@ attribute name="intestazione" required="false"
              description="L'intestazione scritta a mano, quando scelta e' 'nuovo'" %>

<c:set var="sceltaId"
       value="${not empty scelta and scelta ne 'nuovo' ? scelta : 0}"/>

<div class="shriga ${scelta eq 'nuovo' ? 'aperta' : ''}">

  <div class="riga">
    <select name="shId" aria-label="SH" title="SH">
      <option value="">&mdash; scegli un SH &mdash;</option>
      <c:forEach var="s" items="${applicationScope.sh}">
        <option value="${s.id}" ${sceltaId eq s.id ? 'selected' : ''}>
          <c:out value="${s.intestazione}"/></option>
      </c:forEach>
      <option value="nuovo" ${scelta eq 'nuovo' ? 'selected' : ''}>Non c&rsquo;&egrave;:
        lo scrivo io&#8230;</option>
    </select>

    <button class="via" type="button" title="Togli questo SH"
            aria-label="Togli questo SH">&times;</button>
  </div>

  <div class="nuova">
    <input name="shNuovo" type="text" maxlength="120" autocomplete="off"
           placeholder="Nuovo SH (forma della Library of Congress)"
           aria-label="Nuovo SH" title="Nuovo SH"
           value="<c:out value='${intestazione}'/>">
  </div>
</div>
