<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<%@ attribute name="chiave"    required="true"  description="Il valore di ?colonna=: data|autore|azione|oggetto|testo" %>
<%@ attribute name="etichetta" required="true"  description="Il titolo mostrato" %>
<%@ attribute name="prima"     required="false" description="Il verso del primo clic: asc (predefinito) oppure desc" %>
<%@ attribute name="dove"      required="false" description="L'indirizzo del registro: /log/modifica (predefinito) oppure /log/accesso" %>

<c:set var="attiva" value="${colonna eq chiave}"/>
<c:set var="verso" value="${attiva
        ? (crescente ? 'desc' : 'asc')
        : (prima eq 'desc' ? 'desc' : 'asc')}"/>

<th scope="col" class="${attiva ? 'ordinata' : ''}"
    aria-sort="${attiva ? (crescente ? 'ascending' : 'descending') : 'none'}">
  <a href="${pageContext.request.contextPath}${empty dove ? '/log/modifica' : dove}?colonna=${chiave}&amp;verso=${verso}" title="<c:out value='${etichetta}'/> ${attiva ? (crescente ? '&#8593;' : '&#8595;') : ''}">
    <c:out value="${etichetta}"/><span class="freccia"
        aria-hidden="true">${attiva ? (crescente ? '&#8593;' : '&#8595;') : ''}</span>
  </a>
</th>
