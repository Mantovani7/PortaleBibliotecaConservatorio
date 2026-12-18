<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="l" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="ctx" value="${pageContext.request.contextPath}"/>

<l:page titolo="Nuovo accesso" interna="true"
        descrizione="Creazione di un account per il portale della biblioteca.">

  <section class="saluto saluto--centro">
    <p class="occhiello">Area riservata &middot; Accessi</p>
    <h1>Nuovo accesso</h1>
  </section>

  <div class="inserimento">

    <c:if test="${not empty passwordGenerata}">
      <div class="credenziali" role="status">
        <p class="fatto">Accesso creato.</p>

        <div class="riga-credenziale">
          <span class="etichetta">Nome utente</span>
          <span class="valore"><c:out value="${utenteCreato}"/></span>
        </div>

        <div class="riga-credenziale">
          <span class="etichetta">Password provvisoria</span>
          <span class="valore valore--chiave" title="<c:out value='${passwordGenerata}'/>"><c:out value="${passwordGenerata}"/></span>
        </div>

        <p class="avvertimento"><b>Trascrivila adesso.</b> In archivio ne resta
          solo una versione cifrata e irreversibile: ricaricando questa pagina
          sparisce, e non potr&agrave; rileggerla nessuno &mdash; nemmeno tu.
          Se si perde, l&rsquo;unica strada &egrave; rifare l&rsquo;accesso.</p>

        <p class="avvertimento">Consegnala alla persona interessata e dille di
          cambiarla: al primo accesso il portale non la lascer&agrave; andare
          da nessun&rsquo;altra parte finch&eacute; non lo fa.</p>
      </div>
    </c:if>

    <form action="${ctx}/utente" method="POST">

      <c:if test="${not empty avviso}">
        <div class="fascia-avviso ${avvisoOk ? 'fascia-avviso--ok' : 'fascia-avviso--no'}"
             role="status"><c:out value="${avviso}"/></div>
      </c:if>

      <section class="blocco">
        <p class="passo"><b>1</b> &middot; Di chi &egrave; l&rsquo;accesso</p>

        <label class="campo" for="personaId">
          <span>Persona <i class="obbl">*</i></span>

          <select id="personaId" name="personaId" required title="Persona">
            <option value="">&mdash; scegli &mdash;</option>
            <c:forEach var="p" items="${persone}">
              <c:if test="${not p.account}">
                <option value="${p.id}" ${param.personaId eq p.id ? 'selected' : ''}>
                  <c:out value="${p.etichetta}"/></option>
              </c:if>
            </c:forEach>
            <option value="nuova" ${param.personaId eq 'nuova' ? 'selected' : ''}>Non
              c&rsquo;&egrave;: la scrivo io&#8230;</option>
          </select>
        </label>

        <div class="alvolo" id="personaNuova">
          <p class="titolo">Persona nuova</p>
          <div class="coppia">
            <label class="campo" for="nome">
              <span>Nome</span>
              <input id="nome" name="nome" type="text" maxlength="80" autocomplete="off" title="Nome"
                     value="<c:out value='${param.nome}'/>">
            </label>
            <label class="campo" for="cognome">
              <span>Cognome</span>
              <input id="cognome" name="cognome" type="text" maxlength="80" autocomplete="off" title="Cognome"
                     value="<c:out value='${param.cognome}'/>">
            </label>
          </div>
        </div>

        <c:if test="${not empty simili}">
          <div class="omonimo" role="status">
            <p>In archivio ci sono gi&agrave; persone che si chiamano quasi
               cos&igrave;. Se &egrave; una di loro, scegliela dalla tendina:
               l&rsquo;accesso andr&agrave; a quell&rsquo;anagrafica invece di
               crearne una seconda.</p>

            <c:forEach var="p" items="${simili}">
              <span class="gia-pers">
                <span class="nome"><c:out value="${p.etichetta}"/></span>
                <span class="meta">
                  <c:choose>
                    <c:when test="${p.documenti eq 0}">nessun documento</c:when>
                    <c:when test="${p.documenti eq 1}">1 documento</c:when>
                    <c:otherwise>${p.documenti} documenti</c:otherwise>
                  </c:choose>
                  <c:if test="${p.account}"> &middot; ha gi&agrave; un account</c:if>
                </span>
              </span>
            </c:forEach>

            <p class="nota-campo" style="margin-bottom:0">Se &egrave; una
              persona diversa, premi di nuovo Crea: il controllo non si
              ripete.</p>
          </div>
          <input type="hidden" name="conferma" value="si">
        </c:if>
      </section>

      <section class="blocco">
        <p class="passo"><b>2</b> &middot; L&rsquo;accesso</p>

        <label class="campo" for="username">
          <span>Indirizzo di posta <i class="obbl">*</i></span>
          <input id="username" name="username" type="email" required maxlength="120"
                 autocomplete="off" placeholder="nome.cognome@conservatorioverona.it" title="Indirizzo di posta"
                 value="<c:out value='${param.username}'/>">
          <span class="aiuto">&Egrave; anche il nome utente con cui
            entrer&agrave;: non ce ne sono due uguali.</span>
        </label>

        <label class="campo" for="ruoloUtente">
          <span>Ruolo <i class="obbl">*</i></span>
          <select id="ruoloUtente" name="ruoloUtente" required title="Ruolo">
            <option value="">&mdash; scegli &mdash;</option>
            <c:forEach var="r" items="${ruoliUtente}">
              <option value="${r}" ${param.ruoloUtente eq r ? 'selected' : ''}>
                <c:out value="${r.etichetta}"/></option>
            </c:forEach>
          </select>
        </label>

        <p class="nota-campo" style="margin-bottom:0">La password non si
          sceglie: la genera il sistema e te la mostra una volta sola, subito
          dopo. Sar&agrave; la persona a cambiarla al primo accesso.</p>
      </section>

      <div class="barra">
        <div class="dentro">
          <span class="avvertenza">La password comparir&agrave; una volta sola.</span>
          <a class="bottone bottone--chiaro" href="${ctx}/Home" title="Annulla">Annulla</a>
          <button class="bottone" type="submit" title="Crea l&rsquo;accesso">Crea l&rsquo;accesso</button>
        </div>
      </div>
    </form>
  </div>

  <script>
    (function () {
      var tendina = document.getElementById('personaId');
      var riquadro = document.getElementById('personaNuova');

      function sistema() {
        riquadro.hidden = tendina.value !== 'nuova';
      }
      tendina.addEventListener('change', sistema);
      sistema();
    })();
  </script>

</l:page>
