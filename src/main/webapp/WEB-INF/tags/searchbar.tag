<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c"  uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<%@ attribute name="testo"      required="false" description="Testo già cercato: ricompare dentro il campo" %>
<%@ attribute name="tipologiaScelta"  required="false" description="Id della tipologia selezionata; 0 = tutto l'archivio" %>
<%@ attribute name="compatta"   required="false" type="java.lang.Boolean" description="Versione ridotta per le pagine interne" %>
<%@ attribute name="mostraAree" required="false" type="java.lang.Boolean" description="Mostra i chip delle categorie" %>
<%@ attribute name="categoriaScelta"  required="false" description="Id della categoria da evidenziare fra i chip" %>

<form class="search ${compatta ? 'search--sm' : ''}"
      action="${pageContext.request.contextPath}/cerca" method="get" role="search">

  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"
       stroke-linecap="round" aria-hidden="true">
    <circle cx="11" cy="11" r="7"></circle><path d="M20 20l-3.6-3.6"></path>
  </svg>

  <label class="visually-hidden" for="testo">Cerca nell'archivio</label>
  <input id="testo" name="testo" type="search" value="${fn:escapeXml(testo)}"
         placeholder="Titolo, autore, ISBN o tag" autocomplete="off" title="Cerca nell'archivio">

  <label class="visually-hidden" for="tipologie">Ambito della ricerca</label>
  <select id="tipologie" name="tipologie" title="Ambito della ricerca">
    <option value="0" ${empty tipologiaScelta or tipologiaScelta eq '0' ? 'selected' : ''}>Tutto l'archivio</option>
    <c:forEach var="voce" items="${applicationScope.tipologie}">
      <option value="${voce.key.id}" ${tipologiaScelta eq voce.key.id ? 'selected' : ''}><c:out value="${voce.key.nome}"/></option>
    </c:forEach>
  </select>

  <button type="submit" title="Cerca">Cerca</button>
</form>

<nav class="areas" aria-label="Categorie" ${mostraAree ? '' : 'hidden'}>
  <span class="label">Aree</span>
  <c:forEach var="area" items="${applicationScope.categorie}">
    <a class="chip" href="${pageContext.request.contextPath}/cerca?categorie=${area.id}" title="<c:out value='${area.nome}'/>"
       ${categoriaScelta eq area.id ? 'aria-pressed="true"' : ''}><c:out value="${area.nome}"/></a>
  </c:forEach>
</nav>
