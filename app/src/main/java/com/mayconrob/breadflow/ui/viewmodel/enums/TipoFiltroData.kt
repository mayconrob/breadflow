package com.mayconrob.breadflow.ui.viewmodel.enums

enum class TipoFiltroData {
    HOJE,           // Filtra o dia de hoje (sem considerar horário)
    ULTIMOS_7_DIAS, // Filtra os últimos 7 dias (sem considerar horário)
    MES_ATE_HOJE,   // Filtra do dia 1 do mês atual às 00:00:00.000 até hoje às 23:59:59.999
    PERIODO         // Filtra um período personalizado (Data Início a Data Fim, sem considerar horário)
}
