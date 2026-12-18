<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c"  uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<%@ attribute name="titolo"      required="true"  description="Finisce in <title>" %>
<%@ attribute name="descrizione" required="false" description="Meta description" %>
<%@ attribute name="attiva"      required="false" description="Voce di menu da evidenziare: home|categorie|tag|tipologie. Se assente, nessuna voce e' evidenziata" %>
<%@ attribute name="interna"     required="false" type="java.lang.Boolean" description="true fuori dalla home" %>

<!doctype html>
<html lang="it">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title><c:out value="${titolo}"/> · Biblioteca del Conservatorio</title>
  <meta name="description" content="${empty descrizione ? 'Archivio di musicoterapia della biblioteca del Conservatorio di Verona.' : descrizione}">

  <link rel="icon" href="${pageContext.request.contextPath}/img/icon.png" type="image/png">
  <link rel="apple-touch-icon" href="${pageContext.request.contextPath}/img/icon.png">

  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Jost:wght@400;500;600;700&family=Poppins:wght@300;400;500;600&display=swap">

  <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/base.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/layout.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/components.css">
</head>

<body class="${interna ? 'page--interna' : 'page--home'}">

<a class="skip-link" href="#contenuto">Vai al contenuto</a>

<header class="site-head">
  <div class="marchio">
    <img src="${pageContext.request.contextPath}/img/logo.png" alt="" width="128" height="44">
    <div class="name">
      Biblioteca del Conservatorio<span>Verona · Ricerca Bibliotecaria</span>
    </div>
  </div>

  <input class="nav-toggle" type="checkbox" id="nav-toggle" hidden>
  <label class="nav-apri" for="nav-toggle" title="Menu"><span class="barre" aria-hidden="true"></span>Menu</label>

  <nav class="site-nav" aria-label="Principale">

    <a class="voce" href="${pageContext.request.contextPath}${not empty sessionScope.utente ? '/Home' : '/'}" title="Home"
       ${attiva eq 'home' ? 'aria-current="page"' : ''}>Home</a>

    <details class="menu" name="nav">
      <summary title="Categorie"
               ${attiva eq 'categorie' ? 'aria-current="page"' : ''}>Categorie</summary>
      <div class="tendina">
        <p class="titolo">Aree tematiche</p>
        <c:forEach var="categoria" items="${applicationScope.categorie}">
          <a href="${pageContext.request.contextPath}/cerca?categorie=${categoria.id}" title="<c:out value='${categoria.nome}'/>">
            <b><c:out value="${categoria.nome}"/></b>
          </a>
        </c:forEach>
        <hr>
        <a href="${pageContext.request.contextPath}/cerca?categorie=0" title="Tutte le categorie"><b>Tutte le categorie</b></a>
      </div>
    </details>

    <details class="menu" name="nav">
      <summary title="Tag"
               ${attiva eq 'tag' ? 'aria-current="page"' : ''}>Tag</summary>
      <div class="tendina">
        <p class="titolo">Tag</p>
        <c:forEach var="parola" items="${applicationScope.tag}">
          <a href="${pageContext.request.contextPath}/cerca?tag=${parola.id}" title="<c:out value='${parola.nome}'/>">
            <b><c:out value="${parola.nome}"/></b>
          </a>
        </c:forEach>
        <hr>
        <a href="${pageContext.request.contextPath}/cerca?tag=0" title="Tutti i tag"><b>Tutti i tag</b></a>
      </div>
    </details>

    <details class="menu" name="nav">
      <summary title="Tipologie"
               ${attiva eq 'tipologie' ? 'aria-current="page"' : ''}>Tipologie</summary>
      <div class="tendina">
        <p class="titolo">Tipo di materiale</p>
        <c:forEach var="voce" items="${applicationScope.tipologie}">
          <a href="${pageContext.request.contextPath}/cerca?tipologie=${voce.key.id}" title="<c:out value='${voce.key.nome}'/> ${voce.value}">
            <b><c:out value="${voce.key.nome}"/></b><em title="${voce.value}">${voce.value}</em>
          </a>
        </c:forEach>
        <hr>
        <a href="${pageContext.request.contextPath}/cerca?tipologie=0" title="Cerca in tutto l'archivio"><b>Cerca in tutto l'archivio</b></a>
      </div>
    </details>

    <c:if test="${not empty sessionScope.utente}">
      <span class="sessione">
        <span class="chi" title="<c:out value='${sessionScope.utente.nome} ${sessionScope.utente.cognome}'/> ${sessionScope.utente.ruolo eq 'ADMIN' ? 'Amministratore' : 'Bibliotecario'}">
          <b><c:out value="${sessionScope.utente.nome} ${sessionScope.utente.cognome}"/></b>
          <span>${sessionScope.utente.ruolo eq 'ADMIN' ? 'Amministratore' : 'Bibliotecario'}</span>
        </span>

        <a class="esci" href="${pageContext.request.contextPath}/Logout" title="Esci" aria-label="Esci">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9"
               stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
            <path d="M10 4H6a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h4"/>
            <path d="M16 16l4-4-4-4"/><path d="M20 12h-9"/>
          </svg>
        </a>
      </span>
    </c:if>
  </nav>
</header>

<main id="contenuto">
  <jsp:doBody/>
</main>

<footer class="site-foot">
  <p>Biblioteca del Conservatorio di Verona</p>
  <div class="col">
    <a href="https://abv.comune.verona.it" title="Catalogo ABV">Catalogo ABV</a>
  </div>
</footer>

</body>
</html>
