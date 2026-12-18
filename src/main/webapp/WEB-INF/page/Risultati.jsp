<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="l"  tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c"  uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<l:page titolo="${empty titoloPagina ? 'Risultati' : titoloPagina}" interna="true"
        descrizione="Risultati della ricerca nell'archivio di musicoterapia.">

  <div class="testa-risultati">
    <h1><c:out value="${empty titoloPagina ? 'Risultati' : titoloPagina}"/></h1>

    <c:set var="quanti" value="${empty totale ? fn:length(risultati) : totale}"/>
    <p class="conteggio">
      <c:choose>
        <c:when test="${quanti eq 1}">1 documento trovato</c:when>
        <c:otherwise>${quanti} documenti trovati</c:otherwise>
      </c:choose>
    </p>
  </div>

  <div class="search-zone search-zone--sm">
    <l:searchbar testo="${param.testo}" tipologiaScelta="${param.tipologie}" compatta="true"/>
  </div>

  <div class="colonne">

    <form class="filtri" id="filtri" action="${pageContext.request.contextPath}/cerca" method="get">

      <input type="hidden" name="testo" value="${fn:escapeXml(param.testo)}">
      <c:if test="${not empty param.tag}">
        <input type="hidden" name="tag" value="${fn:escapeXml(param.tag)}">
      </c:if>
      <c:if test="${not empty param.sh}">
        <input type="hidden" name="sh" value="${fn:escapeXml(param.sh)}">
      </c:if>

      <fieldset>
        <legend title="Tipologia">Tipologia</legend>
        <c:forEach var="voce" items="${applicationScope.tipologie}">

          <c:set var="scelta" value=""/>
          <c:forEach var="idScelto" items="${paramValues.tipologie}">
            <c:if test="${idScelto eq voce.key.id}"><c:set var="scelta" value="checked"/></c:if>
          </c:forEach>
          <label>
            <input type="checkbox" name="tipologie" value="${voce.key.id}" ${scelta}>
            <c:out value="${voce.key.nome}"/>
            <span class="quanti" title="${voce.value}">${voce.value}</span>
          </label>
        </c:forEach>
      </fieldset>

      <fieldset>
        <legend title="Categoria">Categoria</legend>
        <c:forEach var="categoria" items="${applicationScope.categorie}">
          <c:set var="scelta" value=""/>
          <c:forEach var="idScelto" items="${paramValues.categorie}">
            <c:if test="${idScelto eq categoria.id}"><c:set var="scelta" value="checked"/></c:if>
          </c:forEach>
          <label>
            <input type="checkbox" name="categorie" value="${categoria.id}" ${scelta}>
            <c:out value="${categoria.nome}"/>
          </label>
        </c:forEach>
      </fieldset>

      <fieldset>
        <legend title="Anno">Anno</legend>
        <div class="intervallo">
          <label class="visually-hidden" for="annoDa">Dall'anno</label>
          <input id="annoDa" type="number" name="annoDa" placeholder="da" min="1900" max="2100" title="Dall'anno"
                 value="${fn:escapeXml(param.annoDa)}">
          <label class="visually-hidden" for="annoA">All'anno</label>
          <input id="annoA" type="number" name="annoA" placeholder="a" min="1900" max="2100" title="All'anno"
                 value="${fn:escapeXml(param.annoA)}">
        </div>
      </fieldset>

      <input type="hidden" name="pagina" value="1">

      <button class="bottone bottone--chiaro" type="submit" title="Applica i filtri">Applica i filtri</button>
    </form>

    <div>
      <div class="barra-ordina">
        <p class="conteggio">
          <c:if test="${not empty risultati}">
            Pagina ${empty pagina ? 1 : pagina} di ${empty pagine ? 1 : pagine}
          </c:if>
        </p>

        <c:if test="${not empty risultati}">
          <a class="esporta" href="<l:linkricerca verso='/esporta'/>" title="Esporta">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"
                 stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
              <path d="M12 3v12"/><path d="M8 11l4 4 4-4"/>
              <path d="M4 17v2a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-2"/>
            </svg>
            Esporta
          </a>
        </c:if>

        <label title="Ordina per">Ordina per

          <select name="ordine" form="filtri" onchange="this.form.submit()">
            <option value="titolo" ${param.ordine ne 'anno' and param.ordine ne 'annoSu' ? 'selected' : ''}>Titolo (A-Z)</option>
            <option value="anno"   ${param.ordine eq 'anno'   ? 'selected' : ''}>Anno, dal più recente</option>
            <option value="annoSu" ${param.ordine eq 'annoSu' ? 'selected' : ''}>Anno, dal più vecchio</option>
          </select>
        </label>
      </div>

      <c:choose>
        <c:when test="${empty risultati}">

          <div class="vuoto">
            <h2>Nessun documento trovato</h2>
            <p>Prova con meno filtri, oppure con una parola diversa:
               la ricerca cerca nel titolo, negli autori e nell'abstract.</p>
          </div>
        </c:when>

        <c:otherwise>
          <ul class="lista">
            <c:forEach var="documento" items="${risultati}">
              <li>
                <a class="risultato" title="<c:out value='${documento.titolo}'/> <c:out value='${documento.tipologia.nome}'/>"
                   href="${pageContext.request.contextPath}/documento?id=${documento.id}">

                  <img class="simbolo"
                       src="${pageContext.request.contextPath}/img/${documento.tipologia.id}.png"
                       alt="" width="62" height="62">

                  <div>
                    <h2><c:out value="${documento.titolo}"/></h2>

                    <c:if test="${not empty documento.contribuenti}">
                      <p class="autori">
                        <c:forEach var="persona" items="${documento.contribuenti}" varStatus="stato">
                          <c:out value="${persona.cognome} ${persona.nome}"/><c:if test="${not stato.last}">, </c:if>
                        </c:forEach>
                      </p>
                    </c:if>

                    <p class="meta">
                      <span><c:out value="${documento.tipologia.nome}"/></span>

                      <c:if test="${not empty documento.editore}">
                        <span><c:out value="${documento.editore}"/><c:if test="${not empty documento.anno}">, ${documento.anno}</c:if></span>
                      </c:if>

                      <c:if test="${empty documento.editore and not empty documento.anno}">
                        <span>${documento.anno}</span>
                      </c:if>

                      <c:forEach var="lingua" items="${documento.lingua}">
                        <span><c:out value="${lingua}"/></span>
                      </c:forEach>
                    </p>
                  </div>
                </a>
              </li>
            </c:forEach>
          </ul>

          <c:if test="${pagine gt 1}">
            <nav class="paginazione" aria-label="Pagine dei risultati">
              <c:if test="${pagina gt 1}">
                <a href="<l:linkricerca vaiAPagina="${pagina - 1}"/>" title="Pagina precedente"
                   aria-label="Pagina precedente">&larr;</a>
              </c:if>

              <c:forEach var="i" begin="1" end="${pagine}">
                <c:choose>
                  <c:when test="${i eq pagina}">
                    <a class="corrente" href="#" aria-current="page" title="${i}">${i}</a>
                  </c:when>
                  <c:otherwise>
                    <a href="<l:linkricerca vaiAPagina="${i}"/>" title="${i}">${i}</a>
                  </c:otherwise>
                </c:choose>
              </c:forEach>

              <c:if test="${pagina lt pagine}">
                <a href="<l:linkricerca vaiAPagina="${pagina + 1}"/>" title="Pagina successiva"
                   aria-label="Pagina successiva">&rarr;</a>
              </c:if>
            </nav>
          </c:if>
        </c:otherwise>
      </c:choose>
    </div>
  </div>
</l:page>
