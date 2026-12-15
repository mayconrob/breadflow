package com.mayconrob.breadflow.ui.viewmodel

import com.mayconrob.breadflow.common.empty
import com.mayconrob.breadflow.domain.model.TransactionWithCategory
import com.mayconrob.breadflow.ui.viewmodel.enums.OrdemTransacao
import com.mayconrob.breadflow.ui.viewmodel.enums.TipoFiltroData
import com.mayconrob.breadflow.ui.viewmodel.enums.TipoFiltroTransacao

data class ExtratoTransacoesUiState(
    val transacoes: List<TransactionWithCategory> = emptyList(),
    val buscaQuery: String = String.empty,
    val categoriaFiltroIds: Set<Long> = emptySet(),
    val tipoFiltroData: TipoFiltroData = TipoFiltroData.HOJE,
    val tipoFiltroTransacao: TipoFiltroTransacao = TipoFiltroTransacao.TODAS,
    val ordemTransacao: OrdemTransacao = OrdemTransacao.MAIS_RECENTES,
    val dataInicioTimestamp: Long? = null,
    val dataFimTimestamp: Long? = null,
    val loading: Boolean = false
)
