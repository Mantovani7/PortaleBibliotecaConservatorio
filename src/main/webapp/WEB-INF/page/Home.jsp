<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="l" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<l:page titolo="Archivio di Musicoterapia" attiva="home"
        descrizione="Catalogo del fondo di musicoterapia della biblioteca del Conservatorio di Verona: libri, tesi e riviste ricercabili per titolo, autore, soggetto e collocazione.">

  <section class="disponibile">
    <h1>In sede troverai</h1>
    <div class="tipi-riga">
      <c:forEach var="voce" items="${applicationScope.tipologie}">
        <a class="tipo" href="${pageContext.request.contextPath}/cerca?tipologie=${voce.key.id}" title="<c:out value='${voce.key.nome}'/> ${voce.value}">
          <img src="${pageContext.request.contextPath}/icona?t=${voce.key.id}"
               alt="" width="46" height="46">
          <span class="nome"><c:out value="${voce.key.nome}"/></span>
          <span class="quanti" title="${voce.value}">${voce.value}</span>
        </a>
      </c:forEach>
    </div>
  </section>

  <section class="cerca-blocco">
    <h2>Cerca nell'archivio</h2>
    <l:searchbar/>
  </section>

  <section class="info">
    <h2>Dove siamo</h2>
    <div class="info-riquadro">

      <div class="mappa">

        <iframe id="mappa-osm"
          data-src="https://www.openstreetmap.org/export/embed.html?bbox=10.99498%2C45.44387%2C11.00298%2C45.44647&amp;layer=mapnik&amp;marker=45.44517%2C10.99898"
          title="Mappa: via Abramo Massalongo 2, Verona"
          width="900" height="400"
          referrerpolicy="no-referrer-when-downgrade"></iframe>
        <p class="targhetta">
          <b>Biblioteca del Conservatorio</b>
          Via Abramo Massalongo 2, 37121 Verona<br>
          <a href="https://www.openstreetmap.org/?mlat=45.44517&amp;mlon=10.99898#map=18/45.44517/10.99898"
             target="_blank" rel="noopener" title="Apri la mappa &rarr;">Apri la mappa &rarr;</a>
        </p>
      </div>

      <div class="info-testo">
        <div class="info-voce">
          <span class="segno" aria-hidden="true">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round">
              <path d="M4 6h16v12H4z"/><path d="M4 7l8 6 8-6"/>
            </svg>
          </span>
          <div>
            <h3>Contatti</h3>
            <p>0458002814<br>
               <a href="mailto:biblioteca@conservatorioverona.it" title="biblioteca@conservatorioverona.it">biblioteca@conservatorioverona.it</a></p>
          </div>
        </div>

        <div class="info-voce">
          <span class="segno" aria-hidden="true">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round">
              <circle cx="12" cy="12" r="8"/><path d="M12 7v5l3 2"/>
            </svg>
          </span>
          <div>
            <h3 title="Orari">Orari</h3>
            <table class="orari-tab">
              <tr><th>Lunedì</th><td>11.30 - 15.30</td></tr>
              <tr><th>Martedì - Venerdì</th><td>9.00 - 15.30</td></tr>
              <tr><th>Sabato e Domenica</th><td>chiuso</td></tr>
            </table>
          </div>
        </div>
      </div>
    </div>
  </section>

  <script>
    window.addEventListener('load', function () {
      var mappa = document.getElementById('mappa-osm');
      if (mappa && !mappa.src) {
        mappa.src = mappa.dataset.src;
      }
    });
  </script>
</l:page>
