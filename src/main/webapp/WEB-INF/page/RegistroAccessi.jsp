<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="l" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<l:page titolo="Log di accesso" interna="true"
        descrizione="Registro degli accessi all'area riservata.">

  <section class="saluto saluto--centro">
    <p class="occhiello">Area riservata &middot; Registri</p>
    <h1>Log di accesso</h1>
  </section>

  <section class="registro">

    <c:choose>

      <c:when test="${empty accessi}">
        <p class="vuoto-elenco">Nessun accesso registrato finora.</p>
      </c:when>

      <c:otherwise>

        <p class="registro-quanti">
          <c:choose>
            <c:when test="${fn:length(accessi) lt totale}">
              ${fn:length(accessi)} righe su ${totale}.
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
              Accessi all&rsquo;area riservata, ordinati per <c:out value="${colonna}"/>
            </caption>
            <thead>
              <tr>
                <l:colonnalog chiave="data"      etichetta="Quando" prima="desc"
                              dove="/log/accesso"/>
                <l:colonnalog chiave="autore"    etichetta="Chi"      dove="/log/accesso"/>
                <l:colonnalog chiave="tipo"      etichetta="Cosa"     dove="/log/accesso"/>
              </tr>
            </thead>
            <tbody>
              <c:forEach var="voce" items="${accessi}">
                <tr>
                  <td class="quando" title="<c:out value='${voce.momento}'/>"><c:out value="${voce.momento}"/></td>

                  <td class="chi">
                    <c:choose>
                      <c:when test="${not empty voce.autore}">
                        <span class="chi-id" title="#${voce.utenteId}">#${voce.utenteId}</span>
                        <c:out value="${voce.autore}"/>
                      </c:when>
                      <c:when test="${voce.senzaNome}">
                        <span class="chi-id" title="#${voce.utenteId}">#${voce.utenteId}</span>
                        <span class="tolto" title="utente rimosso">utente rimosso</span>
                      </c:when>
                      <c:otherwise>
                        <span class="tolto" title="nessun account">nessun account</span>
                      </c:otherwise>
                    </c:choose>
                  </td>

                  <td class="cella-azione">
                    <c:if test="${not empty voce.tipo}">
                      <span class="segno-azione segno-accesso--${fn:toLowerCase(voce.tipo)}" title="<c:out value='${voce.tipo.etichetta}'/>">
                        <c:out value="${voce.tipo.etichetta}"/>
                      </span>
                    </c:if>
                  </td>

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
