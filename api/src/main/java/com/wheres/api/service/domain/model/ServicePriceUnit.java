package com.wheres.api.service.domain.model;

public enum ServicePriceUnit {
    TOTAL,       // Valor fechado (ex: projeto)
    HOURLY,      // Por hora (ex: consultoria)
    DAILY,       // Por dia (ex: diária de pedreiro)
    MONTHLY,     // Por mês (ex: manutenção mensal)
    PER_SESSION  // Por sessão (ex: terapia, aula)
}
