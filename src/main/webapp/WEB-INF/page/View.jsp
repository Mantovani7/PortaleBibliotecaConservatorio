<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="l" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<c:if test="${empty documento}">
  <c:redirect url="/"/>
</c:if>

<l:page titolo="${documento.titolo}" interna="true"
        descrizione="Scheda del documento nell'archivio di musicoterapia della biblioteca del Conservatorio di Verona.">

  <c:if test="${not empty sessionScope.utente}">
    <section class="gestione-scheda">
      <p class="chi">Gestione scheda</p>

      <div class="strumenti">
        <a class="bottone-scheda" title="Modifica"
           href="${pageContext.request.contextPath}/EditDocumento?id=${documento.id}">Modifica</a>

        <details class="conferma">
          <summary class="bottone-scheda bottone-scheda--rischio" title="Elimina">Elimina</summary>
          <div class="pannello">
            <p>Elimina <b><c:out value="${documento.titolo}"/></b> e tutte le sue copie.
               L’operazione non si può annullare.</p>

            <form method="post" action="${pageContext.request.contextPath}/EditDocumento">
              <input type="hidden" name="id" value="${documento.id}">
              <input type="hidden" name="azione" value="elimina">
              <button class="bottone-scheda bottone-scheda--rischio" type="submit" title="Elimina definitivamente">
                Elimina definitivamente</button>
            </form>
          </div>
        </details>
      </div>
    </section>
  </c:if>

  <section class="documento">
    <div class="documento-testa">

      <div class="copertina">
        <img src="${pageContext.request.contextPath}${copertina}"
             alt="Copertina di <c:out value='${documento.titolo}'/>"
             width="170" height="243">
      </div>

      <div>
        <p class="tipologia" title="<c:out value='${documento.tipologia.nome}'/>">
          <c:out value="${documento.tipologia.nome}"/></p>
        <h1><c:out value="${documento.titolo}"/></h1>

        <c:forEach var="gruppo" items="${documento.contributi}">
          <p class="persone">
            <span class="ruolo"><c:out value="${gruppo.key}"/></span>
            <c:forEach var="persona" items="${gruppo.value}" varStatus="i">
              <a href="${pageContext.request.contextPath}/cerca?testo=${fn:escapeXml(persona.cognome)}" title="<c:out value='${persona.nome} ${persona.cognome}'/>"><c:out
                 value="${persona.nome} ${persona.cognome}"/></a><c:if test="${not i.last}">, </c:if>
            </c:forEach>
          </p>
        </c:forEach>

        <c:if test="${not empty documento.editore or not empty documento.anno}">
          <p class="editore">
            <c:out value="${documento.editore}"/><c:if
              test="${not empty documento.editore and not empty documento.anno}"> &middot; </c:if>${documento.anno}
          </p>
        </c:if>

        <div class="coda">
          <c:choose>
            <c:when test="${documento.disponibile}">
              <span class="disponibilita" title="Disponibile in sede">
                <span class="pallino" aria-hidden="true"></span>
                <span><b>Disponibile</b> <span class="dove">in sede</span></span>
              </span>
            </c:when>
            <c:otherwise>
              <span class="disponibilita disponibilita--assente" title="In prestito tutte le copie">
                <span class="pallino" aria-hidden="true"></span>
                <span><b>In prestito</b> <span class="dove">tutte le copie</span></span>
              </span>
            </c:otherwise>
          </c:choose>

          <c:if test="${not empty documento.url}">
            <span class="divisore" aria-hidden="true"></span>
            <span class="catalogo">

              <a href="${fn:escapeXml(documento.url)}" target="_blank" rel="noopener" title="Scheda nel catalogo ABV">Scheda nel catalogo ABV
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"
                     stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                  <path d="M7 17L17 7"/><path d="M8 7h9v9"/>
                </svg>
              </a>
            </span>
          </c:if>
        </div>
      </div>
    </div>

    <dl class="dati-riga">
      <div>
        <dt title="ISBN">ISBN</dt>
        <dd class="${empty documento.isbn ? 'mancante' : ''}">
          <c:out value="${documento.isbn}" default="—"/></dd>
      </div>
      <div>
        <dt title="Pagine">Pagine</dt>
        <dd class="${documento.pagine le 0 ? 'mancante' : ''}">
          <c:choose><c:when test="${documento.pagine gt 0}">${documento.pagine}</c:when>
                    <c:otherwise>—</c:otherwise></c:choose></dd>
      </div>
      <div>
        <dt title="Anno">Anno</dt>
        <dd class="${empty documento.anno ? 'mancante' : ''}">
          <c:out value="${documento.anno}" default="—"/></dd>
      </div>
      <div>
        <dt title="Lingua">Lingua</dt>
        <dd class="${empty documento.lingua ? 'mancante' : ''}">
          <c:choose>
            <c:when test="${not empty documento.lingua}">
              <c:forEach var="lingua" items="${documento.lingua}" varStatus="i"><c:out
                value="${lingua}"/><c:if test="${not i.last}">, </c:if></c:forEach>
            </c:when>
            <c:otherwise>—</c:otherwise>
          </c:choose></dd>
      </div>
      <div>
        <dt title="Livello">Livello</dt>
        <dd class="${empty documento.livello ? 'mancante' : ''}">
          <c:out value="${documento.livello.etichetta}" default="—"/></dd>
      </div>
      <div>
        <dt title="EBP">EBP</dt>

        <dd class="${empty documento.ebp ? 'mancante' : ''}">
          <c:out value="${documento.ebp.etichetta}" default="—"/></dd>
      </div>
    </dl>
  </section>

  <c:if test="${not empty sessionScope.utente}">
    <section class="copie">
      <h2 title="Copie e collocazione">Copie e collocazione</h2>

      <c:choose>
        <c:when test="${documento.quanteCopie gt 0}">

          <p class="riepilogo">
            ${documento.quanteCopie}
            ${documento.quanteCopie == 1 ? 'copia' : 'copie'} &middot;
            ${documento.quanteDisponibili}
            ${documento.quanteDisponibili == 1 ? 'disponibile' : 'disponibili'}
          </p>

          <ul class="elenco-copie">
            <c:forEach var="copia" items="${documento.copie}">
              <li>

                <c:choose>
                  <c:when test="${copia.senzaPosto}">
                    <span class="posto posto--vuoto" title="collocazione non indicata">collocazione non indicata</span>
                  </c:when>
                  <c:otherwise>
                    <span class="posto" title="<c:out value='${copia.collocazione}'/>"><c:out value="${copia.collocazione}"/></span>
                  </c:otherwise>
                </c:choose>

                <c:choose>
                  <c:when test="${copia.disponibile}">
                    <span class="disponibilita" title="Disponibile">
                      <span class="pallino" aria-hidden="true"></span>
                      <span><b>Disponibile</b></span>
                    </span>
                  </c:when>
                  <c:otherwise>
                    <span class="disponibilita disponibilita--assente" title="In prestito">
                      <span class="pallino" aria-hidden="true"></span>
                      <span><b>In prestito</b></span>
                    </span>
                  </c:otherwise>
                </c:choose>
              </li>
            </c:forEach>
          </ul>

        </c:when>
        <c:otherwise>

          <p class="riepilogo riepilogo--vuoto">Nessuna copia registrata per questo documento.</p>
        </c:otherwise>
      </c:choose>
    </section>
  </c:if>

  <c:if test="${not empty documento.riassunto}">
    <section class="testo-blocco">
      <h2>Abstract</h2>
      <p><c:out value="${documento.riassunto}"/></p>
    </section>
  </c:if>

  <c:if test="${not empty documento.indice}">
    <section class="testo-blocco">
      <h2>Indice</h2>
      <p class="indice"><c:out value="${documento.indice}"/></p>
    </section>
  </c:if>

  <c:if test="${not empty documento.categoria or not empty documento.tag
                or not empty documento.sh}">
    <section class="etichette">

      <c:if test="${not empty documento.categoria}">
        <div class="gruppo">
          <h2>Categorie</h2>
          <div class="fila">
            <c:forEach var="categoria" items="${documento.categoria}">
              <a class="chip" href="${pageContext.request.contextPath}/cerca?categorie=${categoria.id}" title="<c:out value='${categoria.nome}'/>"><c:out
                 value="${categoria.nome}"/></a>
            </c:forEach>
          </div>
        </div>
      </c:if>

      <c:if test="${not empty documento.tag}">
        <div class="gruppo">
          <h2>Tag</h2>
          <div class="fila">
            <c:forEach var="parola" items="${documento.tag}">
              <a class="chip" href="${pageContext.request.contextPath}/cerca?tag=${parola.id}" title="<c:out value='${parola.nome}'/>"><c:out
                 value="${parola.nome}"/></a>
            </c:forEach>
          </div>
        </div>
      </c:if>

      <c:if test="${not empty documento.sh}">
        <div class="gruppo">
          <h2 title="SH">SH</h2>
          <div class="fila">
            <c:forEach var="soggetto" items="${documento.sh}">
              <a class="chip chip--sh"
                 href="${pageContext.request.contextPath}/cerca?sh=${soggetto.id}" title="<c:out value='${soggetto.intestazione}'/>"><c:out
                 value="${soggetto.intestazione}"/></a>
            </c:forEach>
          </div>
        </div>
      </c:if>

    </section>
  </c:if>

</l:page>
