<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="l" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<l:page titolo="Log di modifica" interna="true"
        descrizione="Registro delle scritture fatte nell'archivio del fondo.">

  <section class="saluto saluto--centro">
    <p class="occhiello">Area riservata &middot; Registri</p>
    <h1>Log di modifica</h1>
  </section>

  <section class="registro">

    <c:choose>

      <c:when test="${empty modifiche}">
        <p class="vuoto-elenco">Nessuna modifica registrata finora.</p>
      </c:when>

      <c:otherwise>

        <p class="registro-quanti">
          <c:choose>
            <c:when test="${fn:length(modifiche) lt totale}">
              ${fn:length(modifiche)} righe su ${totale}.
              Le pi&ugrave; recenti secondo l&rsquo;ordine scelto.
            </c:when>
            <c:when test="${totale eq 1}">Una riga.</c:when>
            <c:otherwise>${totale} righe, tutte qui.</c:otherwise>
          </c:choose>
          <span class="registro-aiuto">Clicca un&rsquo;intestazione per ordinare.</span>
        </p>

        <div class="registro-tabella">
          <table>
            <caption class="visually-hidden">
              Modifiche all&rsquo;archivio, ordinate per <c:out value="${colonna}"/>
            </caption>
            <thead>
              <tr>
                <l:colonnalog chiave="data"    etichetta="Quando" prima="desc"/>
                <l:colonnalog chiave="autore"  etichetta="Chi"/>
                <l:colonnalog chiave="azione"  etichetta="Azione"/>
                <l:colonnalog chiave="oggetto" etichetta="Su"/>
                <l:colonnalog chiave="testo"   etichetta="Cosa"/>
              </tr>
            </thead>
            <tbody>
              <c:forEach var="voce" items="${modifiche}">
                <tr>
                  <td class="quando" title="<c:out value='${voce.momento}'/>"><c:out value="${voce.momento}"/></td>

                  <td class="chi">
                    <c:choose>
                      <c:when test="${not empty voce.autore}">
                        <span class="chi-id" title="#${voce.utenteId}">#${voce.utenteId}</span>
                        <c:out value="${voce.autore}"/>
                      </c:when>
                      <c:when test="${not voce.orfana}">
                        <span class="chi-id" title="#${voce.utenteId}">#${voce.utenteId}</span>
                        <span class="tolto" title="utente rimosso">utente rimosso</span>
                      </c:when>
                      <c:otherwise>
                        <span class="tolto" title="utente rimosso">utente rimosso</span>
                      </c:otherwise>
                    </c:choose>
                  </td>

                  <td class="cella-azione">
                    <c:if test="${not empty voce.azione}">
                      <span class="segno-azione segno-azione--${fn:toLowerCase(voce.azione)}" title="<c:out value='${voce.azione.etichetta}'/>">
                        <c:out value="${voce.azione.etichetta}"/>
                      </span>
                    </c:if>
                  </td>

                  <td class="su" title="<c:out value='${voce.oggetto}'/>"><c:out value="${voce.oggetto}"/></td>
                  <td class="cosa" title="<c:out value='${voce.testo}'/>"><c:out value="${voce.testo}"/></td>
                </tr>
              </c:forEach>
            </tbody>
          </table>
        </div>

      </c:otherwise>
    </c:choose>

    <p class="registro-torna">
      <a href="${pageContext.request.contextPath}/Home" title="&larr; Torna all&rsquo;area riservata">&larr; Torna all&rsquo;area riservata</a>
    </p>

  </section>

</l:page>
