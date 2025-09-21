package com.example.helpdeskai.service;

import com.example.helpdeskai.model.Department;
import com.example.helpdeskai.model.Urgency;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

@Component
public class RoleUtils {

  /** Mapping “furbo” da categoria testuale a reparto */
  public Department toDept(String category) {
    if (category == null)
      return Department.GENERAL;
    String s = category.trim().toLowerCase();

    if (s.matches("it(_support)?|it|tech|tecnico|computer|pc|software|rete|network|email|vpn|server|stampante"))
      return Department.IT;

    if (s.matches("hr|risorse\\s*umane|personale|stipend|busta\\s*paga|ferie|contratto"))
      return Department.HR;

    if (s.matches("fin(ance|anza)?|pagament|fattur|nota\\s*spese|fornitore|ordine|budget|rimborso"))
      return Department.FINANCE;

    if (s.matches("facilit(y|ies)|facility|ufficio|sede|impianto|badge|pulizie|scrivania|chiave|aria"))
      return Department.FACILITIES;

    return Department.GENERAL;
  }

  /** Mapping da urgenza testuale a enum */
  public Urgency toUrgency(String urgency) {
    if (urgency == null)
      return Urgency.MEDIUM;
    String s = urgency.trim().toLowerCase();

    if (s.matches("high|alta|urgent(e)?|critico|bloccato|now|subito"))
      return Urgency.HIGH;

    if (s.matches("low|bassa|quando puoi|non urgente"))
      return Urgency.LOW;

    return Urgency.MEDIUM;
  }

  /** Ricava il reparto di default dai ruoli dell’utente autenticato */
  public Department departmentFromAuth(Authentication auth) {
    if (auth == null)
      return Department.GENERAL;

    for (GrantedAuthority ga : auth.getAuthorities()) {
      String a = ga.getAuthority();
      if (a == null)
        continue;
      a = a.toUpperCase();

      if (a.contains("ROLE_IT"))
        return Department.IT;
      if (a.contains("ROLE_HR"))
        return Department.HR;
      if (a.contains("ROLE_FINANCE"))
        return Department.FINANCE;
      if (a.contains("ROLE_FACILITIES"))
        return Department.FACILITIES;
    }
    return Department.GENERAL;
  }
}
