<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ attribute name="scelta" type="java.lang.Long" required="false"
              description="Id della citta' da preselezionare; se manca la riga e' vuota" %>

<div class="citta-riga">
  <select name="cittaId" aria-label="Citt&agrave;" title="Citt&agrave;">
    <option value="">&mdash; nessuna &mdash;</option>
    <c:forEach var="v" items="${applicationScope.citta}">

      <option value="${v.key.id}" ${v.key.id eq scelta ? 'selected' : ''}><c:out value="${v.key.nome}"/></option>
    </c:forEach>
    <option value="altro">Altro&#8230;</option>
  </select>
  <input name="cittaNuova" type="text" maxlength="80" hidden
         autocomplete="off" placeholder="Scrivi la citt&agrave;"
         aria-label="Nome della citt&agrave; nuova" title="Nome della citt&agrave; nuova">
</div>
