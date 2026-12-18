<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="l" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<c:set var="etichetta" value="${tipo eq 'categoria' ? 'categoria'
                             : (tipo eq 'tipologia' ? 'tipologia'
                             : (tipo eq 'editore'   ? 'editore'
                             : (tipo eq 'citta'     ? 'citta' : 'tag')))}"/>

<l:page titolo="Vocabolari" interna="true"
        descrizione="Gestione di tag, categorie, tipologie ed editori del fondo.">

  <section class="saluto saluto--centro">
    <p class="occhiello">Area riservata &middot; Vocabolari</p>
    <c:choose>
      <c:when test="${tipo eq 'categoria'}">
        <h1>Categorie</h1>
      </c:when>
      <c:when test="${tipo eq 'tipologia'}">
        <h1>Tipologie</h1>
      </c:when>
      <c:when test="${tipo eq 'editore'}">
        <h1>Editori</h1>
      </c:when>
      <c:when test="${tipo eq 'citta'}">
        <h1>Citt&agrave;</h1>
      </c:when>
      <c:otherwise>
        <h1>Tag</h1>
      </c:otherwise>
    </c:choose>
  </section>

  <section class="vocabolario">

    <c:if test="${not empty avviso}">
      <div class="fascia-avviso ${avvisoOk ? 'fascia-avviso--ok' : 'fascia-avviso--no'}" role="status">
        <c:out value="${avviso}"/>
      </div>
    </c:if>

    <div class="riquadro-voce ${not empty modifica ? 'riquadro-voce--modifica' : ''}">

      <c:if test="${not empty modifica}">
        <p class="in-modifica">
          Stai modificando <b><c:out value="${modifica.nome}"/></b>.
          Quello che salvi sostituisce il nome e le sedi che ha adesso.
        </p>
      </c:if>

      <form action="${pageContext.request.contextPath}/Vocabolario" method="POST"
            <c:if test="${tipo eq 'tipologia'}">enctype="multipart/form-data"</c:if>>

        <input type="hidden" name="tipo" value="${etichetta}">

        <c:if test="${not empty modifica}">
          <input type="hidden" name="azione" value="modifica">
          <input type="hidden" name="id" value="${modifica.id}">
        </c:if>

        <label class="campo" for="nome">
          <span>Nome</span>
          <input id="nome" name="nome" type="text" required maxlength="80"
                 autocomplete="off" autofocus title="Nome"
                 value="<c:out value='${modifica.nome}'/>"
                 placeholder="${tipo eq 'categoria' ? 'es. Neuroscienze'
                              : (tipo eq 'tipologia' ? 'es. Spartito'
                              : (tipo eq 'editore'   ? 'es. Carocci'
                              : (tipo eq 'citta'     ? 'es. Bologna' : 'es. canto di gruppo')))}">
          <c:if test="${tipo eq 'editore'}">
            <span class="aiuto">Come compare sul frontespizio, senza
              &laquo;Editore&raquo; n&eacute; &laquo;Edizioni&raquo; se non fanno parte del nome.</span>
          </c:if>
        </label>

        <c:if test="${tipo eq 'editore'}">
          <div class="campo">
            <span title="Citt&agrave;">Citt&agrave;</span>

            <div class="citta-righe" id="cittaRighe">
              <c:forEach var="sede" items="${modifica.citta}">
                <l:cittariga scelta="${sede.id}"/>
              </c:forEach>

              <l:cittariga/>
            </div>

            <span class="aiuto">Facoltativa. Scegliendone una ne compare
              un&rsquo;altra, per gli editori con pi&ugrave; sedi. Con
              &laquo;Altro&raquo; la scrivi tu e viene salvata in maiuscolo.
              Una riga riportata a &laquo;nessuna&raquo; toglie quella sede.</span>
          </div>
        </c:if>

        <div class="scelte-modulo">
          <button class="bottone" type="submit"
                  title="${not empty modifica ? 'Salva le modifiche' : 'Aggiungi'}">
            <c:choose>
              <c:when test="${not empty modifica}">Salva le modifiche</c:when>
              <c:otherwise>Aggiungi</c:otherwise>
            </c:choose>
          </button>

          <c:if test="${not empty modifica}">
            <c:url var="versoElenco" value="/Vocabolario">
              <c:param name="tipo" value="editore"/>
              <c:if test="${not empty param.q}"><c:param name="q" value="${param.q}"/></c:if>
            </c:url>
            <a class="bottone bottone--chiaro" href="${versoElenco}" title="Annulla">Annulla</a>
          </c:if>
        </div>
      </form>

      <c:if test="${not empty simili}">
        <div class="simile" role="status">
          <p>In archivio c&rsquo;&egrave; gi&agrave; qualcosa di molto simile a
             <b><c:out value="${proposto}"/></b>. Due righe diverse per lo stesso
             editore spezzano in due le ricerche e la tendina del modulo.</p>

          <c:forEach var="e" items="${simili}">
            <span class="gia"><c:out value="${e.nome}"/>
              <span class="n">${applicationScope.editori[e]} documenti</span></span>
          </c:forEach>

          <div class="scelte">

            <a class="bottone bottone--chiaro" title="Lascia stare"
               href="${pageContext.request.contextPath}/Vocabolario?tipo=editore">Lascia stare</a>

            <form action="${pageContext.request.contextPath}/Vocabolario" method="POST">
              <input type="hidden" name="tipo" value="editore">
              <input type="hidden" name="nome" value="<c:out value='${proposto}'/>">

              <input type="hidden" name="conferma" value="si">
              <button class="bottone" type="submit" title="Sono diversi: aggiungi comunque">Sono diversi: aggiungi comunque</button>
            </form>
          </div>
        </div>
      </c:if>
    </div>

    <p class="quanti">Gi&agrave; in archivio</p>

    <c:choose>

      <c:when test="${tipo eq 'tipologia'}">
        <div class="elenco-voci elenco-voci--righe">
          <c:forEach var="voce" items="${applicationScope.tipologie}">
            <form class="voce-nota" action="${pageContext.request.contextPath}/Vocabolario"
                  method="POST" onsubmit="return confirm('Eliminare questa voce?')">
              <input type="hidden" name="tipo" value="tipologia">
              <input type="hidden" name="azione" value="elimina">
              <input type="hidden" name="id" value="${voce.key.id}">
              <img src="${pageContext.request.contextPath}/icona?t=${voce.key.id}"
                   alt="" width="28" height="28">
              <span class="nome"><c:out value="${voce.key.nome}"/></span>
              <span class="uso" title="${voce.value}">${voce.value}</span>
              <button class="togli" type="submit" title="Elimina <c:out value='${voce.key.nome}'/>"
                      aria-label="Elimina <c:out value='${voce.key.nome}'/>">&times;</button>
            </form>
          </c:forEach>
        </div>
      </c:when>

      <c:when test="${tipo eq 'editore'}">

        <form class="filtro" action="${pageContext.request.contextPath}/Vocabolario" method="GET">
          <input type="hidden" name="tipo" value="editore">
          <input type="text" name="q" value="<c:out value='${param.q}'/>"
                 placeholder="Filtra per nome&#8230;" aria-label="Filtra gli editori" title="Filtra per nome&#8230;">
          <span class="conteggio">
            <c:set var="mostrati" value="0"/>
            <c:forEach var="v" items="${applicationScope.editori}">
              <c:if test="${empty param.q or fn:containsIgnoreCase(v.key.nome, param.q)}">
                <c:set var="mostrati" value="${mostrati + 1}"/>
              </c:if>
            </c:forEach>
            <c:choose>
              <c:when test="${empty param.q}">${mostrati} editori</c:when>
              <c:otherwise>${mostrati} su ${fn:length(applicationScope.editori)}</c:otherwise>
            </c:choose>
          </span>
        </form>

        <div class="elenco-voci elenco-voci--righe">
          <c:forEach var="v" items="${applicationScope.editori}">
            <c:if test="${empty param.q or fn:containsIgnoreCase(v.key.nome, param.q)}">
              <div class="voce-ed ${modifica.id eq v.key.id ? 'voce-ed--aperta' : ''}">

                <span class="nome"><c:out value="${v.key.nome}"/></span>

                <span class="sedi">
                  <c:forEach var="citta" items="${v.key.citta}">
                    <span class="sede"><c:out value="${citta.nome}"/></span>
                  </c:forEach>
                </span>

                <span class="uso">
                  <c:choose>
                    <c:when test="${v.value eq 0}">nessun documento</c:when>
                    <c:when test="${v.value eq 1}">1 documento</c:when>
                    <c:otherwise>${v.value} documenti</c:otherwise>
                  </c:choose>
                </span>

                <c:url var="versoModifica" value="/Vocabolario">
                  <c:param name="tipo" value="editore"/>
                  <c:param name="modifica" value="${v.key.id}"/>
                  <c:if test="${not empty param.q}"><c:param name="q" value="${param.q}"/></c:if>
                </c:url>
                <a class="modifica" href="${versoModifica}" title="Modifica">Modifica</a>

                <c:choose>
                  <c:when test="${v.value eq 0}">
                    <form action="${pageContext.request.contextPath}/Vocabolario" method="POST"
                          onsubmit="return confirm('Eliminare questo editore?')">
                      <input type="hidden" name="tipo" value="editore">
                      <input type="hidden" name="azione" value="elimina">
                      <input type="hidden" name="id" value="${v.key.id}">
                      <button class="togli" type="submit" title="Elimina <c:out value='${v.key.nome}'/>"
                              aria-label="Elimina <c:out value='${v.key.nome}'/>">&times;</button>
                    </form>
                  </c:when>
                  <c:otherwise><span class="vuoto-x" aria-hidden="true"></span></c:otherwise>
                </c:choose>
              </div>
            </c:if>
          </c:forEach>
        </div>

        <c:if test="${mostrati eq 0}">
          <p class="vuoto-elenco">Nessun editore con questo nome.</p>
        </c:if>
      </c:when>

      <c:when test="${tipo eq 'citta'}">
        <div class="elenco-voci elenco-voci--righe">
          <c:forEach var="v" items="${applicationScope.citta}">
            <form class="voce-ed" action="${pageContext.request.contextPath}/Vocabolario"
                  method="POST" onsubmit="return confirm('Eliminare questa città?')">
              <input type="hidden" name="tipo" value="citta">
              <input type="hidden" name="azione" value="elimina">
              <input type="hidden" name="id" value="${v.key.id}">
              <span class="nome"><c:out value="${v.key.nome}"/></span>
              <span class="uso">
                <c:choose>
                  <c:when test="${v.value eq 0}">nessun editore</c:when>
                  <c:when test="${v.value eq 1}">1 editore</c:when>
                  <c:otherwise>${v.value} editori</c:otherwise>
                </c:choose>
              </span>
              <c:choose>
                <c:when test="${v.value eq 0}">
                  <button class="togli" type="submit" title="Elimina <c:out value='${v.key.nome}'/>"
                          aria-label="Elimina <c:out value='${v.key.nome}'/>">&times;</button>
                </c:when>
                <c:otherwise><span class="vuoto-x" aria-hidden="true"></span></c:otherwise>
              </c:choose>
            </form>
          </c:forEach>
        </div>
        <c:if test="${empty applicationScope.citta}">
          <p class="vuoto-elenco">Nessuna citt&agrave; in archivio.</p>
        </c:if>
      </c:when>

      <c:otherwise>
        <div class="elenco-voci">
          <c:forEach var="v" items="${tipo eq 'categoria' ? applicationScope.categorie : applicationScope.tag}">
            <form class="chip chip--togliibile" action="${pageContext.request.contextPath}/Vocabolario"
                  method="POST" onsubmit="return confirm('Eliminare questa voce?')">
              <input type="hidden" name="tipo" value="${etichetta}">
              <input type="hidden" name="azione" value="elimina">
              <input type="hidden" name="id" value="${v.id}">
              <span class="nome"><c:out value="${v.nome}"/></span>
              <button class="togli" type="submit" title="Elimina <c:out value='${v.nome}'/>"
                      aria-label="Elimina <c:out value='${v.nome}'/>">&times;</button>
            </form>
          </c:forEach>
        </div>
      </c:otherwise>

    </c:choose>

  </section>

  <c:if test="${tipo eq 'editore'}">
    <script>
      (function () {
        var righe = document.getElementById('cittaRighe');
        if (!righe) { return; }

        function casellaDi(riga) { return riga.querySelector('input[name="cittaNuova"]'); }
        function tendinaDi(riga) { return riga.querySelector('select[name="cittaId"]'); }
        function ultima() { return righe.lastElementChild; }

        var modello = ultima().cloneNode(true);

        function sistema(riga) {
          var altro = tendinaDi(riga).value === 'altro';
          var casella = casellaDi(riga);
          casella.hidden = !altro;
          if (!altro) { casella.value = ''; }
        }

        righe.addEventListener('change', function (e) {
          if (e.target.name !== 'cittaId') { return; }
          var riga = e.target.closest('.citta-riga');
          sistema(riga);

          if (riga === ultima() && e.target.value !== '') {
            righe.appendChild(modello.cloneNode(true));
          }
        });

        Array.prototype.forEach.call(righe.children, sistema);
      })();
    </script>
  </c:if>

</l:page>
