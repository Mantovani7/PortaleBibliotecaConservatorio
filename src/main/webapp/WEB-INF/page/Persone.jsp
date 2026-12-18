<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="l" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<l:page titolo="Contributori" interna="true"
        descrizione="Archivio delle persone che compaiono nei documenti del fondo.">

  <section class="saluto saluto--centro">
    <p class="occhiello">Area riservata &middot; Archivio delle persone</p>
    <h1>Contributori</h1>
  </section>

  <section class="vocabolario">

    <c:if test="${not empty avviso}">
      <div class="fascia-avviso ${avvisoOk ? 'fascia-avviso--ok' : 'fascia-avviso--no'}" role="status">
        <c:out value="${avviso}"/>
      </div>
    </c:if>

    <div class="riquadro-voce">
      <form action="${pageContext.request.contextPath}/Persone" method="POST">
        <div class="coppia">
          <label class="campo" for="nome"><span>Nome</span>
            <input id="nome" name="nome" type="text" required maxlength="80"
                   autocomplete="off" autofocus placeholder="Giulia" title="Nome"
                   value="<c:out value='${proposto}'/>"></label>
          <label class="campo" for="cognome"><span>Cognome</span>
            <input id="cognome" name="cognome" type="text" required maxlength="80"
                   autocomplete="off" placeholder="Marchesini" title="Cognome"
                   value="<c:out value='${proposto2}'/>"></label>
        </div>

        <button class="bottone" type="submit" title="Aggiungi">Aggiungi</button>
      </form>

      <c:if test="${not empty simili}">
        <div class="omonimo" role="status">
          <p>In archivio c&rsquo;&egrave; gi&agrave;
             <b><c:out value="${proposto2}"/>, <c:out value="${proposto}"/></b>.
             Due persone possono chiamarsi allo stesso modo: guarda a cosa ha
             lavorato per capire se &egrave; la stessa.</p>

          <c:forEach var="v" items="${simili}">
            <div class="gia-pers">
              <span class="nome"><c:out value="${v.etichetta}"/><c:if
                test="${v.account}"><span class="conto">ha un account</span></c:if></span>
              <span class="meta">
                <c:choose>
                  <c:when test="${v.account and v.documenti eq 0}">
                    Anagrafica di un account, non compare in nessun documento</c:when>
                  <c:when test="${v.documenti eq 0}">Nessun documento la cita</c:when>
                  <c:when test="${v.documenti eq 1}">Compare in 1 documento</c:when>
                  <c:otherwise>Compare in ${v.documenti} documenti</c:otherwise>
                </c:choose>
              </span>
            </div>
          </c:forEach>

          <div class="scelte">

            <a class="bottone bottone--chiaro" title="&Egrave; la stessa: lascia stare"
               href="${pageContext.request.contextPath}/Persone">&Egrave; la stessa: lascia stare</a>

            <form action="${pageContext.request.contextPath}/Persone" method="POST">
              <input type="hidden" name="nome" value="<c:out value='${proposto}'/>">
              <input type="hidden" name="cognome" value="<c:out value='${proposto2}'/>">

              <input type="hidden" name="conferma" value="si">
              <button class="bottone" type="submit" title="&Egrave; un&rsquo;altra persona: aggiungi">&Egrave; un&rsquo;altra persona: aggiungi</button>
            </form>
          </div>
        </div>
      </c:if>
    </div>

    <p class="quanti">Gi&agrave; in archivio</p>

    <form class="filtro" action="${pageContext.request.contextPath}/Persone" method="GET">
      <input type="text" name="q" value="<c:out value='${param.q}'/>"
             placeholder="Filtra per cognome o nome&#8230;" aria-label="Filtra le persone"
             title="Filtra per cognome o nome&#8230;">
      <span class="conteggio">
        <c:set var="mostrate" value="0"/>
        <c:forEach var="v" items="${persone}">
          <c:if test="${empty param.q or fn:containsIgnoreCase(v.etichetta, param.q)}">
            <c:set var="mostrate" value="${mostrate + 1}"/>
          </c:if>
        </c:forEach>
        <c:choose>
          <c:when test="${empty param.q}">${mostrate} persone</c:when>
          <c:otherwise>${mostrate} su ${fn:length(persone)}</c:otherwise>
        </c:choose>
      </span>
    </form>

    <div class="elenco-voci elenco-voci--righe">
      <c:forEach var="v" items="${persone}">
        <c:if test="${empty param.q or fn:containsIgnoreCase(v.etichetta, param.q)}">
          <form class="voce-pers" action="${pageContext.request.contextPath}/Persone"
                method="POST" onsubmit="return confirm('Eliminare questa persona?')">
            <input type="hidden" name="azione" value="elimina">
            <input type="hidden" name="id" value="${v.id}">

            <span class="nome"><c:out value="${v.etichetta}"/><c:if
              test="${v.account}"><span class="conto">ha un account</span></c:if></span>

            <span class="uso">
              <c:choose>
                <c:when test="${v.documenti eq 0}">&mdash;</c:when>
                <c:when test="${v.documenti eq 1}">1 documento</c:when>
                <c:otherwise>${v.documenti} documenti</c:otherwise>
              </c:choose>
            </span>

            <c:choose>
              <c:when test="${v.documenti eq 0 and not v.account}">
                <button class="togli" type="submit" title="Elimina <c:out value='${v.etichetta}'/>"
                        aria-label="Elimina <c:out value='${v.etichetta}'/>">&times;</button>
              </c:when>
              <c:otherwise><span class="vuoto-x" aria-hidden="true"></span></c:otherwise>
            </c:choose>
          </form>
        </c:if>
      </c:forEach>
    </div>

    <c:if test="${mostrate eq 0}">
      <p class="vuoto-elenco">
        <c:choose>
          <c:when test="${empty param.q}">Nessuna persona in archivio.</c:when>
          <c:otherwise>Nessuna persona con questo nome.</c:otherwise>
        </c:choose>
      </p>
    </c:if>

  </section>

</l:page>
