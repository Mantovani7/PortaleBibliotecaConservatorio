<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="l" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="cerca" value="${param.azione eq 'cerca'}"/>
<c:set var="inviato" value="${not empty param.inviato}"/>
<c:set var="modifica" value="${not empty bozza}"/>

<c:set var="vIsbn"    value="${not empty param.isbn    ? param.isbn    : (cerca or inviato ? '' : bozza.isbn)}"/>
<c:set var="vTitolo"  value="${not empty param.titolo  ? param.titolo  : (cerca ? scheda.titolo : (inviato ? '' : bozza.titolo))}"/>
<c:set var="vAnno"    value="${not empty param.anno    ? param.anno    : (cerca ? scheda.anno   : (inviato ? '' : bozza.anno))}"/>
<c:set var="vLingua"  value="${not empty param.lingua  ? param.lingua  : (cerca ? scheda.lingua : (inviato ? '' : bozza.lingua))}"/>
<c:set var="vPagine"  value="${not empty param.nPagine ? param.nPagine : (cerca ? scheda.pagine : (inviato ? '' : bozza.pagine))}"/>
<c:set var="vLink"    value="${not empty param.link    ? param.link    : (cerca ? scheda.link   : (inviato ? '' : bozza.link))}"/>
<c:set var="vNote"    value="${not empty param.note    ? param.note    : (cerca or inviato ? '' : bozza.note)}"/>
<c:set var="vEditoreNuovo" value="${not empty param.editoreNuovo ? param.editoreNuovo : ''}"/>

<c:set var="vAbstract" value="${not empty param['abstract'] ? param['abstract'] : (cerca ? scheda.riassunto : (inviato ? '' : bozza.riassunto))}"/>
<c:set var="vIndice"   value="${not empty param.indice ? param.indice : (cerca ? scheda.indice : (inviato ? '' : bozza.indice))}"/>

<c:set var="apiTitolo"   value="${cerca and empty param.titolo  and not empty scheda.titolo}"/>
<c:set var="apiAnno"     value="${cerca and empty param.anno    and not empty scheda.anno}"/>
<c:set var="apiLingua"   value="${cerca and empty param.lingua  and not empty scheda.lingua}"/>
<c:set var="apiPagine"   value="${cerca and empty param.nPagine and not empty scheda.pagine}"/>
<c:set var="apiLink"     value="${cerca and empty param.link    and not empty scheda.link}"/>
<c:set var="apiAbstract" value="${cerca and empty param['abstract'] and not empty scheda.riassunto}"/>
<c:set var="apiIndice"   value="${cerca and empty param.indice  and not empty scheda.indice}"/>

<l:page titolo="${modifica ? 'Modifica documento' : 'Nuovo documento'}" interna="true"
        descrizione="Catalogazione di un documento del fondo di musicoterapia.">

  <section class="saluto saluto--centro">
    <p class="occhiello">Area riservata &middot; Catalogazione</p>
    <c:choose>
      <c:when test="${modifica}">
        <h1>Modifica documento</h1>
      </c:when>
      <c:otherwise>
        <h1>Nuovo documento</h1>
      </c:otherwise>
    </c:choose>
  </section>

  <form class="inserimento" method="POST"
        action="${modifica ? ctx.concat('/EditDocumento') : ctx.concat('/Inserimento')}">

    <input type="hidden" name="inviato" value="si">
    <c:if test="${modifica}">
      <input type="hidden" name="id" value="${bozza.id}">
    </c:if>

    <c:if test="${not empty avviso}">
      <div class="fascia-avviso ${avvisoOk ? 'fascia-avviso--ok' : 'fascia-avviso--no'}"
           role="status"><c:out value="${avviso}"/></div>
    </c:if>

    <section class="blocco">
      <p class="passo"><b>1</b> &middot; Identificativo</p>

      <label class="campo" for="isbn">
        <span>ISBN <i class="obbl">*</i></span>
        <div class="isbn-riga">
          <input id="isbn" name="isbn" type="text" required maxlength="20"
                 autocomplete="off" inputmode="numeric"
                 placeholder="978-88-590-1234-5" title="ISBN"
                 value="<c:out value='${vIsbn}'/>">

          <button class="bottone" type="submit" name="azione" value="cerca" title="Cerca"
                  formaction="${ctx}/Inserimento" formnovalidate>Cerca</button>
        </div>
        <span class="aiuto">Obbligatorio: &egrave; la chiave con cui si riconosce
          un doppione e con cui si chiedono i dati ai cataloghi. Trattini e
          spazi si possono scrivere, vengono tolti prima di salvare.</span>
      </label>

      <c:if test="${not empty scheda}">
        <div class="trovato" role="status">
          <p><b>Trovato.</b> Ho compilato i campi segnati con
             <span class="daapi" title="dalle api">dalle api</span>: controllali e correggi
             quello che non torna. Quello che scrivi tu non viene mai
             sostituito da una proposta.</p>
          <c:if test="${not empty scheda.fonte}">
            <div class="fonti"><span class="fonte"><c:out value="${scheda.fonte}"/></span></div>
          </c:if>
        </div>
      </c:if>

      <c:if test="${nonTrovato}">
        <div class="trovato trovato--no" role="status">
          <p><b>Nessun catalogo lo conosce.</b> Succede spesso con le tesi e
             con l&rsquo;editoria specialistica: si compila a mano,
             l&rsquo;ISBN resta quello che hai scritto.</p>
        </div>
      </c:if>
    </section>

    <section class="blocco">
      <p class="passo"><b>2</b> &middot; La scheda</p>

      <label class="campo" for="titolo">
        <span>Titolo <i class="obbl">*</i>
          <c:if test="${apiTitolo}"><span class="daapi" title="dalle api">dalle api</span></c:if></span>
        <input id="titolo" name="titolo" type="text" required maxlength="300"
               autocomplete="off" placeholder="Come compare sul frontespizio" title="Titolo"
               value="<c:out value='${vTitolo}'/>">
      </label>

      <div class="coppia">
        <label class="campo" for="anno">
          <span>Anno
            <c:if test="${apiAnno}"><span class="daapi" title="dalle api">dalle api</span></c:if></span>
          <input id="anno" name="anno" type="number" min="1400" max="2100"
                 placeholder="2019" title="Anno"
                 value="<c:out value='${vAnno}'/>">
        </label>

        <label class="campo" for="lingua">
          <span>Lingua <i class="obbl">*</i>
            <c:if test="${apiLingua}"><span class="daapi" title="dalle api">dalle api</span></c:if></span>

          <select id="lingua" name="lingua" required title="Lingua">
            <option value="">&mdash; scegli &mdash;</option>
            <c:forEach var="lg" items="${['Italiano','Inglese','Francese','Tedesco','Spagnolo','Altra']}">
              <option value="${lg}" ${vLingua eq lg ? 'selected' : ''}>${lg}</option>
            </c:forEach>
          </select>
        </label>
      </div>

      <div class="coppia">
        <label class="campo" for="tipologia">
          <span>Tipologia <i class="obbl">*</i></span>
          <select id="tipologia" name="tipologia" required title="Tipologia">
            <option value="">&mdash; scegli &mdash;</option>
            <c:forEach var="t" items="${applicationScope.tipologie}">
              <option value="${t.key.id}" ${idTipologia eq t.key.id ? 'selected' : ''}>
                <c:out value="${t.key.nome}"/></option>
            </c:forEach>
          </select>
        </label>

        <label class="campo" for="categoria">
          <span>Categoria</span>
          <select id="categoria" name="categoria" title="Categoria">
            <option value="">&mdash; nessuna &mdash;</option>
            <c:forEach var="k" items="${applicationScope.categorie}">
              <option value="${k.id}" ${idCategoria eq k.id ? 'selected' : ''}>
                <c:out value="${k.nome}"/></option>
            </c:forEach>
          </select>
        </label>
      </div>

      <div class="campo campo--largo">
        <span title="Tag">Tag</span>

        <div class="tag-righe" id="tagRighe">
          <c:forEach var="t" items="${righeTag}">
            <l:tagriga scelta="${t.scelta}" nome="${t.nome}"/>
          </c:forEach>
        </div>
      </div>

      <div class="campo campo--largo">
        <span title="SH">SH</span>

        <div class="tag-righe" id="shRighe">
          <c:forEach var="s" items="${righeSh}">
            <l:shriga scelta="${s.scelta}" intestazione="${s.intestazione}"/>
          </c:forEach>
        </div>
      </div>

      <div class="coppia">
        <label class="campo" for="nPagine">
          <span>Pagine <i class="obbl">*</i>
            <c:if test="${apiPagine}"><span class="daapi" title="dalle api">dalle api</span></c:if></span>
          <input id="nPagine" name="nPagine" type="number" min="1" max="9999"
                 required placeholder="248" title="Pagine"
                 value="<c:out value='${vPagine}'/>">
        </label>

        <label class="campo" for="livello">
          <span>Livello</span>

          <select id="livello" name="livello" title="Livello">
            <option value="">&mdash; non indicato &mdash;</option>
            <c:forEach var="lv" items="${livelli}">
              <option value="${lv.codice}" ${livelloScelto eq lv ? 'selected' : ''}>
                <c:out value="${lv.etichetta}"/></option>
            </c:forEach>
          </select>
        </label>
      </div>

      <label class="campo" for="link">
        <span>Link al catalogo
          <c:if test="${apiLink}"><span class="daapi" title="dalle api">dalle api</span></c:if></span>
        <input id="link" name="link" type="url" maxlength="500" autocomplete="off"
               placeholder="https://&#8230;" title="Link al catalogo"
               value="<c:out value='${vLink}'/>">
        <span class="aiuto">La scheda sull&rsquo;OPAC o sul sito
          dell&rsquo;editore, per chi vuole approfondire. Facoltativo.</span>
      </label>

      <label class="campo" for="ebp">
        <span>EBP</span>
        <select id="ebp" name="ebp" title="EBP">
          <option value="">&mdash; non indicato &mdash;</option>
          <c:forEach var="ev" items="${valoriEbp}">
            <option value="${ev.codice}" ${ebpScelto eq ev ? 'selected' : ''}>
              <c:out value="${ev.etichetta}"/></option>
          </c:forEach>
        </select>
        <span class="aiuto">Evidence Based Practice: che tipo di sapere porta
          il documento. Facoltativo.</span>
      </label>

      <label class="campo" for="note">
        <span>Note interne</span>
        <textarea id="note" name="note" rows="2" maxlength="2000" title="<c:out value='${vNote}'/>"
                  placeholder="Stato di conservazione, donazione, segnalazioni&#8230;"><c:out
                  value="${vNote}"/></textarea>
        <span class="aiuto">Le vede solo chi cataloga: non compaiono nella
          scheda pubblica.</span>
      </label>
    </section>

    <section class="blocco">
      <p class="passo"><b>3</b> &middot; Editore</p>

      <label class="campo" for="editore">
        <span>Casa editrice
          <c:if test="${cerca and empty param.editore and not empty scheda.editore}">
            <span class="daapi" title="dalle api">dalle api</span></c:if></span>
        <select id="editore" name="editore" title="Casa editrice">
          <option value="">&mdash; nessuno &mdash;</option>
          <c:forEach var="e" items="${applicationScope.editori}">
            <c:set var="scelto" value="${idEditore gt 0
                                       ? idEditore eq e.key.id
                                       : (cerca and fn:toLowerCase(e.key.nome)
                                                 eq fn:toLowerCase(scheda.editore))}"/>
            <option value="${e.key.id}" ${scelto ? 'selected' : ''}>
              <c:out value="${e.key.nome}"/></option>
          </c:forEach>
          <option value="nuovo" ${param.editore eq 'nuovo' ? 'selected' : ''}>Non
            c&rsquo;&egrave;: aggiungilo&#8230;</option>
        </select>
        <c:if test="${cerca and not empty scheda.editore}">
          <span class="aiuto">Il catalogo dice
            &laquo;<c:out value="${scheda.editore}"/>&raquo;.</span>
        </c:if>
      </label>

      <div class="alvolo" id="nuovoEditore">
        <p class="titolo">Editore nuovo</p>

        <label class="campo" for="editoreNuovo">
          <span>Nome</span>
          <input id="editoreNuovo" name="editoreNuovo" type="text" maxlength="80"
                 autocomplete="off" placeholder="es. Carocci" title="Nome"
                 value="<c:out value='${vEditoreNuovo}'/>">
          <span class="aiuto">Come compare sul frontespizio, senza
            &laquo;Editore&raquo; n&eacute; &laquo;Edizioni&raquo; se non fanno
            parte del nome.</span>
        </label>

        <label class="campo" for="cittaId">
          <span>Citt&agrave;</span>
          <select id="cittaId" name="cittaId" title="Citt&agrave;">
            <option value="">&mdash; nessuna &mdash;</option>
            <c:forEach var="ct" items="${applicationScope.citta}">
              <option value="${ct.key.id}" ${idCitta eq ct.key.id ? 'selected' : ''}>
                <c:out value="${ct.key.nome}"/></option>
            </c:forEach>
          </select>
          <span class="aiuto">Entra in archivio insieme all&rsquo;editore. Le
            altre sedi si aggiungono poi dalla pagina degli editori.</span>
        </label>
      </div>
    </section>

    <section class="blocco">
      <p class="passo"><b>4</b> &middot; Chi ci ha lavorato</p>

      <c:if test="${not empty scheda.autori}">
      </c:if>

      <c:if test="${not empty simili}">
        <div class="omonimo" role="status">
          <p>In archivio ci sono gi&agrave; persone che si chiamano quasi
             cos&igrave;. La tabella delle persone non ha nessun vincolo che
             fermi i doppioni: se &egrave; la stessa persona, scegliela dalla
             tendina invece di riscriverla.</p>

          <c:forEach var="p" items="${simili}">
            <span class="gia-pers">
              <span class="nome"><c:out value="${p.etichetta}"/></span>
              <span class="meta">
                <c:choose>
                  <c:when test="${p.documenti eq 0}">nessun documento</c:when>
                  <c:when test="${p.documenti eq 1}">1 documento</c:when>
                  <c:otherwise>${p.documenti} documenti</c:otherwise>
                </c:choose>
                <c:if test="${p.account}"> &middot; ha un account</c:if>
              </span>
            </span>
          </c:forEach>

          <p class="nota-campo" style="margin-bottom:0">Se sono persone
            diverse, premi di nuovo Salva: il controllo non si ripete.</p>
        </div>

        <input type="hidden" name="conferma" value="si">
      </c:if>

      <div class="contributori" id="contributori">
        <c:forEach var="r" items="${righe}">
          <l:contributore scelta="${r.scelta}" ruolo="${r.ruolo}"
                          nome="${r.nome}" cognome="${r.cognome}"/>
        </c:forEach>
      </div>
    </section>

    <section class="blocco">
      <p class="passo"><b>5</b> &middot; Abstract e indice</p>

      <label class="campo" for="abstract">
        <span>Abstract
          <c:if test="${apiAbstract}"><span class="daapi" title="dalle api">dalle api</span></c:if></span>
        <textarea id="abstract" name="abstract" rows="5" maxlength="4000" title="<c:out value='${vAbstract}'/>"
                  placeholder="Di cosa parla, in poche righe."><c:out
                  value="${vAbstract}"/></textarea>
        <span class="aiuto">&Egrave; il testo su cui gira la ricerca a parole
          libere: vale la pena sistemarlo anche quando arriva gi&agrave;
          scritto.</span>
      </label>

      <label class="campo" for="indice">
        <span>Indice
          <c:if test="${apiIndice}"><span class="daapi" title="dalle api">dalle api</span></c:if></span>
        <textarea id="indice" name="indice" rows="6" maxlength="8000" title="<c:out value='${vIndice}'/>"
                  placeholder="Un capitolo per riga."><c:out value="${vIndice}"/></textarea>
      </label>
    </section>

    <section class="blocco">
      <p class="passo"><b>6</b> &middot; Copie e collocazione</p>

      <div class="quante">
        <input id="quante" type="number" min="1" max="20" value="${fn:length(copie)}" title="copie in biblioteca">
        <span class="etichetta">copie in biblioteca</span>
      </div>

      <div class="copie" id="copie">
        <c:forEach var="cp" items="${copie}" varStatus="st">
          <div class="copia">
            <span class="n">Copia ${st.count}</span>
            <input type="hidden" name="copiaId" value="${cp.id}">
            <input name="collocazione" type="text" required maxlength="120"
                   autocomplete="off"
                   placeholder="es. Sala 2 &middot; scaffale B &middot; ripiano 3" title="Copia ${st.count}"
                   value="<c:out value='${cp.collocazione}'/>">

            <c:if test="${modifica}">
              <select name="disponibile" class="prestabile" title="Disponibilit&agrave; della copia ${st.count}"
                      aria-label="Disponibilit&agrave; della copia ${st.count}">
                <option value="si" ${cp.disponibile ? 'selected' : ''}>Disponibile</option>
                <option value="no" ${cp.disponibile ? '' : 'selected'}>Non disponibile</option>
              </select>
            </c:if>
          </div>
        </c:forEach>
      </div>

      <span class="aiuto aiuto--blocco">Due copie dello stesso libro possono
        stare su scaffali diversi, e la scheda deve dire a quale andare.<c:if
        test="${modifica}"> &laquo;Non disponibile&raquo; &egrave; per i volumi
        rovinati, in restauro, persi o di sola consultazione: la copia resta
        in archivio ma non si presta, e il documento risulta disponibile
        finch&eacute; ne resta almeno una. Abbassando il numero, invece, le
        copie tolte spariscono del tutto.</c:if></span>
    </section>

    <div class="barra">
      <div class="dentro">
        <span class="avvertenza">ISBN, titolo, tipologia e le collocazioni
          sono obbligatori.</span>
        <a class="bottone bottone--chiaro" title="Annulla"
           href="${modifica ? ctx.concat('/documento?id=').concat(bozza.id) : ctx.concat('/Home')}">Annulla</a>
        <button class="bottone" type="submit"
                title="${modifica ? 'Salva le modifiche' : 'Salva il documento'}">
          <c:choose>
            <c:when test="${modifica}">Salva le modifiche</c:when>
            <c:otherwise>Salva il documento</c:otherwise>
          </c:choose>
        </button>
      </div>
    </div>
  </form>

  <script>
    (function () {

      var tendina = document.getElementById('editore');
      var riquadro = document.getElementById('nuovoEditore');

      function sistemaEditore() {
        riquadro.hidden = tendina.value !== 'nuovo';
      }
      tendina.addEventListener('change', sistemaEditore);
      sistemaEditore();

      var righe = document.getElementById('contributori');
      var modello = righe.lastElementChild.cloneNode(true);

      function sistemaRiga(riga) {
        var chi = riga.querySelector('select[name="personaId"]');
        riga.classList.toggle('aperta', chi.value === 'nuovo');
      }

      righe.addEventListener('change', function (e) {
        if (e.target.name !== 'personaId' && e.target.name !== 'ruolo') { return; }
        var riga = e.target.closest('.contrib');
        sistemaRiga(riga);

        if (riga === righe.lastElementChild && e.target.value !== '') {
          var nuova = modello.cloneNode(true);
          nuova.querySelectorAll('select, input').forEach(function (campo) {
            campo.value = '';
          });
          nuova.classList.remove('aperta');
          righe.appendChild(nuova);
        }
      });

      righe.addEventListener('click', function (e) {
        if (!e.target.classList.contains('via')) { return; }
        if (righe.children.length > 1) { e.target.closest('.contrib').remove(); }
      });

      Array.prototype.forEach.call(righe.children, sistemaRiga);

      var paroleRighe = document.getElementById('tagRighe');
      var modelloTag = paroleRighe.lastElementChild.cloneNode(true);

      function sistemaTag(riga) {
        var quale = riga.querySelector('select[name="tagId"]');
        riga.classList.toggle('aperta', quale.value === 'nuovo');
      }

      paroleRighe.addEventListener('change', function (e) {
        if (e.target.name !== 'tagId') { return; }
        var riga = e.target.closest('.tagriga');
        sistemaTag(riga);

        if (riga === paroleRighe.lastElementChild && e.target.value !== '') {
          var nuova = modelloTag.cloneNode(true);
          nuova.querySelectorAll('select, input').forEach(function (campo) {
            campo.value = '';
          });
          nuova.classList.remove('aperta');
          paroleRighe.appendChild(nuova);
        }
      });

      paroleRighe.addEventListener('click', function (e) {
        if (!e.target.classList.contains('via')) { return; }
        if (paroleRighe.children.length > 1) {
          e.target.closest('.tagriga').remove();
        }
      });

      Array.prototype.forEach.call(paroleRighe.children, sistemaTag);

      var shRighe = document.getElementById('shRighe');
      var modelloSh = shRighe.lastElementChild.cloneNode(true);

      function sistemaSh(riga) {
        var quale = riga.querySelector('select[name="shId"]');
        riga.classList.toggle('aperta', quale.value === 'nuovo');
      }

      shRighe.addEventListener('change', function (e) {
        if (e.target.name !== 'shId') { return; }
        var riga = e.target.closest('.shriga');
        sistemaSh(riga);

        if (riga === shRighe.lastElementChild && e.target.value !== '') {
          var nuova = modelloSh.cloneNode(true);
          nuova.querySelectorAll('select, input').forEach(function (campo) {
            campo.value = '';
          });
          nuova.classList.remove('aperta');
          shRighe.appendChild(nuova);
        }
      });

      shRighe.addEventListener('click', function (e) {
        if (!e.target.classList.contains('via')) { return; }
        if (shRighe.children.length > 1) {
          e.target.closest('.shriga').remove();
        }
      });

      Array.prototype.forEach.call(shRighe.children, sistemaSh);

      var quante = document.getElementById('quante');
      var copie = document.getElementById('copie');
      var modelloCopia = copie.firstElementChild.cloneNode(true);

      quante.addEventListener('input', function () {
        var volute = Math.max(1, Math.min(20, parseInt(quante.value, 10) || 1));

        while (copie.children.length > volute) {
          copie.removeChild(copie.lastElementChild);
        }
        while (copie.children.length < volute) {
          var riga = modelloCopia.cloneNode(true);
          riga.querySelector('input[name="copiaId"]').value = '0';
          riga.querySelector('input[name="collocazione"]').value = '';
          copie.appendChild(riga);
        }
        Array.prototype.forEach.call(copie.children, function (riga, i) {
          riga.querySelector('.n').textContent = 'Copia ' + (i + 1);
        });
      });
    })();
  </script>

</l:page>
