<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="l" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:if test="${empty sessionScope.utente}">

  <c:redirect url="/Login"/>
</c:if>

<c:set var="amministratore" value="${sessionScope.utente.ruolo eq 'ADMIN'}"/>

<l:page titolo="Gestione del fondo" attiva="home" interna="true"
        descrizione="Area riservata al personale della biblioteca.">

  <section class="saluto">
    <p class="occhiello">Area Amministrativa</p>
    <h1>Gestione della Biblioteca</h1>
  </section>

  <c:if test="${not empty avviso}">
    <section class="avviso-home">
      <p class="fascia-avviso ${avvisoOk ? 'fascia-avviso--ok' : 'fascia-avviso--no'}">
        <c:out value="${avviso}"/></p>
    </section>
  </c:if>

  <section class="cerca-blocco">
    <h2>Cerca nell'archivio</h2>
    <l:searchbar/>
  </section>

  <section class="azioni">
    <h2>Inserimenti</h2>
    <div class="azioni-griglia">

      <a class="azione" href="${pageContext.request.contextPath}/Persone" title="Nuovo contributore Autore, curatore, relatore o studente: nome, cognome e matricola quando c'&egrave;.">
        <span class="segno">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"
               stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
            <circle cx="12" cy="8" r="3.6"/><path d="M5 20c0-3.6 3.1-5.6 7-5.6s7 2 7 5.6"/>
          </svg>
        </span>
        <span class="testo">
          <h3>Nuovo contributore</h3>
          <p>Autore, curatore, relatore o studente: nome, cognome e matricola quando c'&egrave;.</p>
        </span>
      </a>

      <a class="azione" href="${pageContext.request.contextPath}/Vocabolario?tipo=editore" title="Nuovo editore Da inserire prima del documento che lo usa, se non &egrave; gi&agrave; in archivio.">
        <span class="segno">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"
               stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
            <path d="M4 20V7l7-3v16"/><path d="M11 20h9V11l-9-3"/>
            <path d="M7 11h0M7 15h0M15 14h0M15 17h0"/>
          </svg>
        </span>
        <span class="testo">
          <h3>Nuovo editore</h3>
          <p>Da inserire prima del documento che lo usa, se non &egrave;
             gi&agrave; in archivio.</p>
        </span>
      </a>

      <a class="azione ${amministratore ? '' : 'azione--centrata'}" title="Nuovo documento Libro, tesi o rivista: dati bibliografici, collocazione e copie, categoria, tag e contributori. Editore e contributori vanno creati prima."
         href="${pageContext.request.contextPath}/Inserimento">
        <span class="segno">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"
               stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
            <path d="M5 4h9l5 5v11H5z"/><path d="M14 4v5h5"/><path d="M12 11v6"/><path d="M9 14h6"/>
          </svg>
        </span>
        <span class="testo">
          <h3>Nuovo documento</h3>
          <p>Libro, tesi o rivista: dati bibliografici, collocazione e copie, categoria,
             tag e contributori. Editore e contributori vanno creati prima.</p>
        </span>
      </a>

      <c:if test="${amministratore}">
        <a class="azione" href="${pageContext.request.contextPath}/utente" title="Nuovo utente Crea l'account di un bibliotecario. La password viene generata dal sistema e cambiata al primo accesso.">
          <span class="segno">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"
                 stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
              <circle cx="10" cy="8" r="3.6"/><path d="M3 20c0-3.6 3.1-5.6 7-5.6 1 0 2 .13 2.8.4"/>
              <path d="M18 14v6"/><path d="M15 17h6"/>
            </svg>
          </span>
          <span class="testo">
            <h3>Nuovo utente</h3>
            <p>Crea l'account di un bibliotecario. La password viene generata
               dal sistema e cambiata al primo accesso.</p>
          </span>
        </a>
      </c:if>

    </div>
  </section>

  <section class="vocabolari">
    <h2>Vocabolari</h2>
    <div class="vocabolari-riga">

      <a class="azione" href="${pageContext.request.contextPath}/Vocabolario?tipo=tag" title="Nuovo tag Un tag libero, da associare poi ai documenti.">
        <span class="segno">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"
               stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
            <path d="M4 12.5V5a1 1 0 0 1 1-1h7.5L20 11.5 12.5 19z"/>
            <circle cx="8.2" cy="8.2" r="1.4"/>
          </svg>
        </span>
        <span class="testo">
          <h3>Nuovo tag</h3>
          <p>Un tag libero, da associare poi ai documenti.</p>
        </span>
      </a>

      <a class="azione" href="${pageContext.request.contextPath}/Vocabolario?tipo=categoria" title="Nuova categoria Un'area tematica del fondo. Ogni documento ne ha una sola.">
        <span class="segno">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"
               stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
            <path d="M4 7a2 2 0 0 1 2-2h3.2l1.6 2H18a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2z"/>
          </svg>
        </span>
        <span class="testo">
          <h3>Nuova categoria</h3>
          <p>Un'area tematica del fondo. Ogni documento ne ha una sola.</p>
        </span>
      </a>

      <a class="azione" href="${pageContext.request.contextPath}/Vocabolario?tipo=tipologia" title="Nuova tipologia Un tipo di materiale: libro, tesi, rivista, spartito&#8230;">
        <span class="segno">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"
               stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
            <path d="M12 3.5l8 4.2-8 4.2-8-4.2z"/><path d="M4 12l8 4.2 8-4.2"/>
            <path d="M4 16.3l8 4.2 8-4.2"/>
          </svg>
        </span>
        <span class="testo">
          <h3>Nuova tipologia</h3>
          <p>Un tipo di materiale: libro, tesi, rivista, spartito&#8230;</p>
        </span>
      </a>

    </div>
  </section>

  <c:if test="${amministratore}">
    <section class="registri">
      <h2>Registri</h2>
      <div class="registri-riga">

        <a class="azione" href="${pageContext.request.contextPath}/log/accesso" title="Log di accesso Chi &egrave; entrato e quando.">
          <span class="segno">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"
                 stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
              <path d="M10 4H6a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h4"/>
              <path d="M15 16l4-4-4-4"/><path d="M19 12h-9"/>
            </svg>
          </span>
          <span class="testo">
            <h3>Log di accesso</h3>
            <p>Chi &egrave; entrato e quando.</p>
          </span>
        </a>

        <a class="azione" href="${pageContext.request.contextPath}/log/modifica" title="Log di modifica Quali schede sono state toccate, da chi.">
          <span class="segno">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"
                 stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
              <path d="M4 20h4L19 9a2.1 2.1 0 0 0-3-3L5 17z"/><path d="M14.5 7.5l3 3"/>
            </svg>
          </span>
          <span class="testo">
            <h3>Log di modifica</h3>
            <p>Quali schede sono state toccate, da chi.</p>
          </span>
        </a>

      </div>
    </section>
  </c:if>

</l:page>
