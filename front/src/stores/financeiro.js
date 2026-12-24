
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import api from '../services/api'

export const useFinanceiroStore = defineStore('financeiro', () => {

  // =====================================================
  // ESTADOS
  // =====================================================

  const entradas = ref([])
  const saidas = ref([])
  const contasFinanceiras = ref([])
  const obrigacoes = ref([])
  const pagamentosEscolares = ref([])

  // =====================================================
  // RESUMOS
  // =====================================================

  const totalEntradas = computed(() =>
    entradas.value.reduce((total, item) =>
      total + Number(item.valor || 0), 0
    )
  )

  const totalSaidas = computed(() =>
    saidas.value.reduce((total, item) =>
      total + Number(item.valor || 0), 0
    )
  )

  const saldo = computed(() =>
    totalEntradas.value - totalSaidas.value
  )

  const quantidadeEntradas = computed(() => entradas.value.length)
  const quantidadeSaidas = computed(() => saidas.value.length)

  const totalSalarios = computed(() =>
    saidas.value
      .filter(item => item.origem === 'gestao-salarial')
      .reduce((total, item) =>
        total + Number(item.valor || 0), 0
      )
  )

  const totalObrigacoes = computed(() =>
    obrigacoes.value.reduce((total, item) =>
      total + Number(item.valorFinal || 0), 0
    )
  )

  const totalPagoEscolar = computed(() =>
    obrigacoes.value.reduce((total, item) =>
      total + Number(item.valorPago ?? item.pago ?? 0), 0
    )
  )

  const totalDividaEscolar = computed(() =>
    obrigacoes.value.reduce((total, item) =>
      total + Number(
        item.valorPendente ??
        (Number(item.valorFinal || 0) -
          Number(item.valorPago ?? item.pago ?? 0))
      ), 0
    )
  )

  const obrigacoesPendentes = computed(() =>
    obrigacoes.value.filter(item =>
      obterEstadoObrigacao(item) !== 'Pago'
    )
  )

  const todosMovimentos = computed(() => [
    ...entradas.value.map(item => ({
      ...item,
      tipoMovimento: 'Entrada'
    })),
    ...saidas.value.map(item => ({
      ...item,
      tipoMovimento: 'Saída'
    }))
  ].sort((a, b) =>
    new Date(b.data || 0).getTime() -
    new Date(a.data || 0).getTime()
  ))

  // =====================================================
  // IDENTIFICADORES
  // =====================================================

  function criarId(prefixo) {
    return `${prefixo}-${Date.now()}-${Math.random()
      .toString(36).slice(2, 7)}`
  }

  // =====================================================
  // NORMALIZAR MOVIMENTO DA API
  // =====================================================

  function normalizarMovimento(dados) {
    const tipo = String(dados.tipo || '').toUpperCase()

    return {
      ...dados,
      id: dados.id,
      tipo,
      categoria: dados.categoria || '',
      descricao: dados.descricao || '',
      valor: Number(dados.valor || 0),
      data: dados.data || '',
      metodo: dados.metodoPagamento || dados.metodo || '',
      metodoPagamento: dados.metodoPagamento || dados.metodo || '',
      tipoAssociacao: dados.tipoAssociacao || '',
      associacao: dados.associacao || '',
      alunoId: dados.alunoId != null
        ? Number(dados.alunoId)
        : null,
      trabalhadorId: dados.trabalhadorId != null
        ? Number(dados.trabalhadorId)
        : null,
      contaFinanceiraId: dados.contaFinanceiraId != null
        ? Number(dados.contaFinanceiraId)
        : null,
      origem: String(dados.origem || 'manual').toLowerCase(),
      origemPagamentoId: dados.origemPagamentoId ?? null,
      alunoIds: dados.alunoId != null
        ? [Number(dados.alunoId)]
        : [],
      valoresIndividuais: []
    }
  }

  // =====================================================
  // CARREGAR MOVIMENTOS DO MYSQL
  // =====================================================

  async function carregarMovimentos() {
    try {
      const resposta = await api.get('/movimentos-financeiros')

      const lista = Array.isArray(resposta.data)
        ? resposta.data
        : []

      const movimentos = lista.map(normalizarMovimento)

      entradas.value = movimentos.filter(item =>
        item.tipo === 'ENTRADA'
      )

      saidas.value = movimentos.filter(item =>
        item.tipo === 'SAIDA'
      )

      return {
        sucesso: true,
        dados: movimentos
      }

    } catch (erro) {
      console.error('Erro ao carregar movimentos financeiros:', erro)

      return {
        sucesso: false,
        mensagem: erro.response?.data?.message ||
          'Não foi possível carregar os movimentos financeiros.'
      }
    }
  }

  // =====================================================
  // CARREGAR CONTAS FINANCEIRAS ACTIVAS
  // =====================================================

  async function carregarContasFinanceiras() {
    try {
      const resposta = await api.get('/contas-financeiras/activas')

      contasFinanceiras.value = Array.isArray(resposta.data)
        ? resposta.data
        : []

      return {
        sucesso: true,
        dados: contasFinanceiras.value
      }

    } catch (erro) {
      console.error('Erro ao carregar contas financeiras:', erro)

      return {
        sucesso: false,
        mensagem: erro.response?.data?.message ||
          'Não foi possível carregar as contas financeiras.'
      }
    }
  }



 // =====================================================
// CONTROLAR VENCIMENTO DAS OBRIGAÇÕES
// =====================================================

function converterDataLocal(valor) {
  if (!valor) return null

  const partes = String(valor)
    .slice(0, 10)
    .split('-')
    .map(Number)

  if (partes.length !== 3 || partes.some(numero => !numero)) {
    return null
  }

  const [ano, mes, dia] = partes
  const data = new Date(ano, mes - 1, dia)

  if (
    data.getFullYear() !== ano ||
    data.getMonth() !== mes - 1 ||
    data.getDate() !== dia
  ) {
    return null
  }

  data.setHours(0, 0, 0, 0)
  return data
}

function obterDiasEmAtraso(obrigacao) {
  const vencimento = converterDataLocal(
    obrigacao.dataVencimento || obrigacao.vencimento
  )

  const pendente = Number(
    obrigacao.valorPendente ??
    (
      Number(obrigacao.valorFinal || 0) -
      Number(obrigacao.valorPago ?? obrigacao.pago ?? 0)
    )
  )

  if (!vencimento || pendente <= 0) return 0

  const hoje = new Date()
  hoje.setHours(0, 0, 0, 0)

  if (vencimento >= hoje) return 0

  return Math.floor(
    (hoje.getTime() - vencimento.getTime()) / 86400000
  )
}

function obterEstadoObrigacao(obrigacao) {
  const devido = Number(obrigacao.valorFinal || 0)

  const pago = Number(
    obrigacao.valorPago ?? obrigacao.pago ?? 0
  )

  const pendente = Number(
    obrigacao.valorPendente ?? Math.max(devido - pago, 0)
  )

  if (pendente <= 0.01 && devido > 0) {
    return 'Pago'
  }

  if (obterDiasEmAtraso(obrigacao) > 0) {
    return pago > 0 ? 'Parcial vencido' : 'Vencido'
  }

  if (pago > 0) return 'Parcial'

  return 'Pendente'
}

  // =====================================================
  // NORMALIZAR OBRIGAÇÃO
  // =====================================================

  function normalizarObrigacao(dados) {
    return {
      ...dados,
      id: Number(dados.id),
      alunoId: dados.alunoId != null
        ? Number(dados.alunoId)
        : null,
      trabalhadorId: dados.trabalhadorId != null
        ? Number(dados.trabalhadorId)
        : null,
      valorOriginal: Number(dados.valorOriginal || 0),
      desconto: Number(dados.desconto || 0),
      valorFinal: Number(dados.valorFinal || 0),
      valorPago: Number(dados.valorPago || 0),
      valorPendente: Number(dados.valorPendente || 0),
      pago: Number(dados.valorPago || 0),

     dataVencimento: dados.dataVencimento || dados.vencimento || null,
     vencimento: dados.dataVencimento || dados.vencimento || '',

      pagamentos: dados.pagamentos || []
    }
  }

  // =====================================================
  // CARREGAR OBRIGAÇÕES
  // =====================================================

  async function carregarObrigacoes() {
    try {
      const resposta = await api.get('/obrigacoes-financeiras')

      const lista = Array.isArray(resposta.data)
        ? resposta.data
        : []

      obrigacoes.value = lista.map(item => {
        const anterior = obrigacoes.value.find(
          existente =>
            String(existente.id) === String(item.id)
        )

        return normalizarObrigacao({
          ...item,
          pagamentos: anterior?.pagamentos || []
        })
      })

      return {
        sucesso: true,
        dados: obrigacoes.value
      }

    } catch (erro) {
      console.error('Erro ao carregar obrigações:', erro)

      return {
        sucesso: false,
        mensagem: erro.response?.data?.message ||
          'Não foi possível carregar as obrigações financeiras.'
      }
    }
  }

  // =====================================================
  // CARREGAR PAGAMENTOS ESCOLARES
  // =====================================================

  async function carregarPagamentosEscolares() {
    try {
      const resposta = await api.get('/pagamentos')

      const lista = Array.isArray(resposta.data)
        ? resposta.data
        : []

      pagamentosEscolares.value = lista.map(item => ({
        ...item,
        id: Number(item.id),
        obrigacaoId: Number(
          item.obrigacao?.id ?? item.obrigacaoId
        ),
        alunoId: item.obrigacao?.alunoId ?? item.alunoId,
        valor: Number(item.valor || 0),
        data: item.data,
        metodo: item.metodo,
        referencia: item.referencia || ''
      }))

      obrigacoes.value = obrigacoes.value.map(obrigacao => ({
        ...obrigacao,
        pagamentos: pagamentosEscolares.value.filter(
          pagamento =>
            String(pagamento.obrigacaoId) ===
            String(obrigacao.id)
        )
      }))

      return {
        sucesso: true,
        dados: pagamentosEscolares.value
      }

    } catch (erro) {
      console.error('Erro ao carregar pagamentos:', erro)

      return {
        sucesso: false,
        mensagem: erro.response?.data?.message ||
          'Não foi possível carregar os pagamentos escolares.'
      }
    }
  }

  // =====================================================
  // VALIDAR MOVIMENTO
  // =====================================================

  function validarMovimento(movimento) {
    if (!movimento || typeof movimento !== 'object') {
      return 'Dados do movimento inválidos.'
    }

    if (!movimento.categoria) {
      return 'A categoria é obrigatória.'
    }

    if (!movimento.descricao?.trim()) {
      return 'A descrição é obrigatória.'
    }

    const valor = Number(movimento.valor)

    if (!Number.isFinite(valor) || valor <= 0) {
      return 'O valor deve ser superior a zero.'
    }

    if (!movimento.data) {
      return 'A data é obrigatória.'
    }

    if (
      !movimento.tipoAssociacao ||
      !movimento.associacao?.trim()
    ) {
      return 'A associação é obrigatória.'
    }

    if (
      !movimento.contaFinanceiraId ||
      !Number.isFinite(Number(movimento.contaFinanceiraId))
    ) {
      return 'Seleccione a conta financeira do movimento.'
    }

    return ''
  }

  // =====================================================
  // VALIDAR VALORES INDIVIDUAIS DOS ALUNOS
  // =====================================================

  function validarValoresIndividuais(movimento) {
    const tiposComAlunos = ['aluno', 'grupo', 'turma']

    if (!tiposComAlunos.includes(movimento.tipoAssociacao)) {
      return ''
    }

    const ids = Array.isArray(movimento.alunoIds)
      ? movimento.alunoIds
      : []

    const valores = Array.isArray(movimento.valoresIndividuais)
      ? movimento.valoresIndividuais
      : []

    if (ids.length === 0) {
      return 'Associe pelo menos um aluno à entrada.'
    }

    if (valores.length !== ids.length) {
      return 'Informe o valor individual de cada aluno.'
    }

    const valoresPorId = new Map(
      valores.map(item => [
        Number(item.alunoId),
        Number(item.valor)
      ])
    )

    let soma = 0

    for (const id of ids) {
      const valorIndividual = valoresPorId.get(Number(id))

      if (
        !Number.isFinite(valorIndividual) ||
        valorIndividual <= 0
      ) {
        return 'Todos os alunos devem ter um valor individual superior a zero.'
      }

      soma += valorIndividual
    }

    if (Math.abs(soma - Number(movimento.valor)) > 0.01) {
      return 'A soma dos valores individuais deve corresponder ao valor total da entrada.'
    }

    return ''
  }

  // =====================================================
  // PREPARAR PAYLOAD PARA O BACKEND
  // =====================================================

  function prepararPayload(movimento, tipo) {
    return {
      tipo,
      categoria: movimento.categoria,
      descricao: movimento.descricao.trim(),
      valor: Number(movimento.valor),
      data: movimento.data,
      metodoPagamento:
        movimento.metodoPagamento ||
        movimento.metodo ||
        '',
      tipoAssociacao: movimento.tipoAssociacao,
      associacao: movimento.associacao,
      alunoId: movimento.alunoId
        ? Number(movimento.alunoId)
        : (
            Array.isArray(movimento.alunoIds) &&
            movimento.alunoIds.length === 1
              ? Number(movimento.alunoIds[0])
              : null
          ),
      trabalhadorId: movimento.trabalhadorId
        ? Number(movimento.trabalhadorId)
        : null,
      contaFinanceiraId: Number(movimento.contaFinanceiraId),
      origem: movimento.origem || 'manual',
      origemPagamentoId: movimento.origemPagamentoId
        ? Number(movimento.origemPagamentoId)
        : null
    }
  }

  // =====================================================
  // REGISTAR ENTRADA NO MYSQL
  // =====================================================

  async function registarEntrada(movimento) {
    const erro = validarMovimento(movimento)

    if (erro) {
      return { sucesso: false, mensagem: erro }
    }

    const erroValores = validarValoresIndividuais(movimento)

    if (erroValores) {
      return { sucesso: false, mensagem: erroValores }
    }

    const duplicada = entradas.value.some(item =>
      String(item.id) === String(movimento.id) ||
      (
        movimento.origemPagamentoId &&
        String(item.origemPagamentoId) ===
          String(movimento.origemPagamentoId)
      )
    )

    if (duplicada) {
      return {
        sucesso: false,
        mensagem: 'Esta entrada já está registada.'
      }
    }

    try {
      const payload = prepararPayload(movimento, 'ENTRADA')

      const resposta = await api.post(
        '/movimentos-financeiros',
        payload
      )

      const novoMovimento = {
        ...normalizarMovimento(resposta.data),
        alunoIds: Array.isArray(movimento.alunoIds)
          ? [...movimento.alunoIds]
          : [],
        valoresIndividuais:
          Array.isArray(movimento.valoresIndividuais)
            ? movimento.valoresIndividuais.map(item => ({
                ...item,
                alunoId: Number(item.alunoId),
                valor: Number(item.valor)
              }))
            : [],
        criadoEm: resposta.data.dataCriacao ||
          new Date().toISOString()
      }

      entradas.value.unshift(novoMovimento)

      await carregarContasFinanceiras()

      return {
        sucesso: true,
        mensagem: 'Entrada registada com sucesso!',
        dados: novoMovimento
      }

    } catch (erro) {
      console.error('Erro ao registar entrada:', erro)

      return {
        sucesso: false,
        mensagem: erro.response?.data?.message ||
          erro.response?.data?.error ||
          'Não foi possível registar a entrada no servidor.'
      }
    }
  }

  // =====================================================
  // REGISTAR SAÍDA NO MYSQL
  // =====================================================

  async function registarSaida(movimento) {
    const erro = validarMovimento(movimento)

    if (erro) {
      return { sucesso: false, mensagem: erro }
    }

    const duplicada = saidas.value.some(item =>
      String(item.id) === String(movimento.id) ||
      (
        movimento.origemPagamentoId &&
        String(item.origemPagamentoId) ===
          String(movimento.origemPagamentoId)
      )
    )

    if (duplicada) {
      return {
        sucesso: false,
        mensagem: 'Esta saída já está registada.'
      }
    }

    try {
      const payload = prepararPayload(movimento, 'SAIDA')

      const resposta = await api.post(
        '/movimentos-financeiros',
        payload
      )

      const novaSaida = {
        ...normalizarMovimento(resposta.data),
        trabalhadorIds: Array.isArray(movimento.trabalhadorIds)
          ? [...movimento.trabalhadorIds]
          : [],
        valoresIndividuais:
          Array.isArray(movimento.valoresIndividuais)
            ? movimento.valoresIndividuais.map(item => ({
                ...item,
                valor: Number(item.valor)
              }))
            : [],
        criadoEm: resposta.data.dataCriacao ||
          new Date().toISOString()
      }

      saidas.value.unshift(novaSaida)

      await carregarContasFinanceiras()

      return {
        sucesso: true,
        mensagem: 'Saída registada com sucesso!',
        dados: novaSaida
      }

    } catch (erro) {
      console.error('Erro ao registar saída:', erro)

      return {
        sucesso: false,
        mensagem: erro.response?.data?.message ||
          erro.response?.data?.error ||
          'Não foi possível registar a saída no servidor.'
      }
    }
  }

  // =====================================================
  // CRIAR OBRIGAÇÃO ESCOLAR
  // =====================================================

  async function adicionarObrigacao(dados) {
    if (!dados.alunoId && !dados.trabalhadorId) {
      return {
        sucesso: false,
        mensagem: 'A obrigação deve estar associada a um aluno ou trabalhador.'
      }
    }

    if (!dados.origemId || !dados.origemTipo) {
      return {
        sucesso: false,
        mensagem: 'Indique a origem da obrigação.'
      }
    }

    const valorOriginal = Number(dados.valorOriginal)
    const desconto = Number(dados.desconto || 0)

    if (
      !Number.isFinite(valorOriginal) ||
      valorOriginal <= 0 ||
      !Number.isFinite(desconto) ||
      desconto < 0 ||
      desconto > valorOriginal
    ) {
      return {
        sucesso: false,
        mensagem: 'Os valores da obrigação são inválidos.'
      }
    }

    const duplicada = obrigacoes.value.some(item =>
      String(item.origemId) === String(dados.origemId) &&
      item.origemTipo === dados.origemTipo &&
      String(item.alunoId) === String(dados.alunoId) &&
      item.categoria === dados.categoria
    )

    if (duplicada) {
      return {
        sucesso: false,
        mensagem: 'Esta obrigação já foi criada.'
      }
    }

    const payload = {
      descricao: dados.descricao,
      categoria: dados.categoria,
      origemTipo: dados.origemTipo,
      origemId: Number(dados.origemId),
      alunoId: dados.alunoId
        ? Number(dados.alunoId)
        : null,
      trabalhadorId: dados.trabalhadorId
        ? Number(dados.trabalhadorId)
        : null,
      valorOriginal,
      desconto,
      dataVencimento: dados.vencimento || null
    }

    try {
      const resposta = await api.post(
        '/obrigacoes-financeiras',
        payload
      )

      const novaObrigacao = normalizarObrigacao({
        ...dados,
        ...resposta.data,
        pagamentos: []
      })

      obrigacoes.value.push(novaObrigacao)

      return {
        sucesso: true,
        mensagem: 'Obrigação criada com sucesso!',
        dados: novaObrigacao
      }

    } catch (erro) {
      console.error('Erro ao criar obrigação:', erro)

      return {
        sucesso: false,
        mensagem: erro.response?.data?.message ||
          'Não foi possível guardar a obrigação no servidor.'
      }
    }
  }


    // =====================================================
// ACTUALIZAR PRAZO DE UMA OBRIGAÇÃO
// =====================================================

async function atualizarObrigacao(id, dados) {
  const obrigacao = obrigacoes.value.find(item =>
    String(item.id) === String(id)
  )

  if (!obrigacao) {
    return {
      sucesso: false,
      mensagem: 'Obrigação não encontrada.'
    }
  }

  const novoVencimento =
    dados?.dataVencimento || dados?.vencimento

  if (!novoVencimento) {
    return {
      sucesso: false,
      mensagem: 'Seleccione a nova data de vencimento.'
    }
  }

  const payload = {
    descricao: obrigacao.descricao,
    categoria: obrigacao.categoria,
    origemTipo: obrigacao.origemTipo || obrigacao.origem_tipo,
    origemId: Number(obrigacao.origemId),

    alunoId: obrigacao.alunoId != null
      ? Number(obrigacao.alunoId)
      : null,

    trabalhadorId: obrigacao.trabalhadorId != null
      ? Number(obrigacao.trabalhadorId)
      : null,

    valorOriginal: Number(obrigacao.valorOriginal || 0),
    desconto: Number(obrigacao.desconto || 0),

    dataVencimento: novoVencimento
  }

  try {
    const resposta = await api.put(
      `/obrigacoes-financeiras/${id}`,
      payload
    )

    const actualizada = normalizarObrigacao({
      ...obrigacao,
      ...resposta.data,
      dataVencimento:
        resposta.data?.dataVencimento || novoVencimento,
      pagamentos: obrigacao.pagamentos || []
    })

    const indice = obrigacoes.value.findIndex(item =>
      String(item.id) === String(id)
    )

    if (indice !== -1) {
      obrigacoes.value.splice(indice, 1, actualizada)
    }

    return {
      sucesso: true,
      mensagem: 'Prazo da obrigação actualizado com sucesso!',
      dados: actualizada
    }

  } catch (erro) {
    console.error(
      'Erro ao actualizar prazo da obrigação:',
      erro
    )

    return {
      sucesso: false,
      mensagem: erro.response?.data?.message ||
        erro.response?.data?.error ||
        'Não foi possível actualizar o prazo da obrigação.'
    }
  }
}

  // =====================================================
  // REGISTAR PAGAMENTO ESCOLAR
  // =====================================================

  async function registarPagamentoEscolar(dados) {
    const obrigacao = obrigacoes.value.find(item =>
      String(item.id) === String(dados.obrigacaoId)
    )

    if (!obrigacao) {
      return {
        sucesso: false,
        mensagem: 'Obrigação não encontrada.'
      }
    }

    if (!dados.contaFinanceiraId) {
      return {
        sucesso: false,
        mensagem: 'Seleccione a conta financeira que recebeu o pagamento.'
      }
    }

    const valor = Number(dados.valor)

    const saldoAtual = Number(
      obrigacao.valorPendente ??
      (
        obrigacao.valorFinal -
        (obrigacao.valorPago ?? obrigacao.pago ?? 0)
      )
    )

    if (!Number.isFinite(valor) || valor <= 0) {
      return {
        sucesso: false,
        mensagem: 'Introduza um valor de pagamento válido.'
      }
    }

    if (valor > saldoAtual + 0.01) {
      return {
        sucesso: false,
        mensagem: 'O pagamento não pode ultrapassar o saldo em dívida.'
      }
    }

    if (!dados.data || !dados.metodo) {
      return {
        sucesso: false,
        mensagem: 'A data e o método de pagamento são obrigatórios.'
      }
    }

    try {
      const resposta = await api.post('/pagamentos', {
        obrigacao: {
          id: Number(obrigacao.id)
        },
        valor,
        data: dados.data,
        metodo: dados.metodo,
        referencia: dados.referencia || ''
      })

      const pagamentoServidor = resposta.data
      const obrigacaoAtualizada = pagamentoServidor.obrigacao

      const pagamento = {
        ...pagamentoServidor,
        id: Number(pagamentoServidor.id),
        obrigacaoId: Number(obrigacao.id),
        alunoId: obrigacao.alunoId,
        valor: Number(pagamentoServidor.valor || valor),
        data: pagamentoServidor.data || dados.data,
        metodo: pagamentoServidor.metodo || dados.metodo,
        referencia: pagamentoServidor.referencia || ''
      }

      if (obrigacaoAtualizada) {
        obrigacao.valorPago = Number(
          obrigacaoAtualizada.valorPago || 0
        )
        obrigacao.valorPendente = Number(
          obrigacaoAtualizada.valorPendente || 0
        )
        obrigacao.estado = obrigacaoAtualizada.estado

      } else {
        obrigacao.valorPago = Number(
          obrigacao.valorPago || obrigacao.pago || 0
        ) + valor

        obrigacao.valorPendente = Math.max(
          Number(obrigacao.valorFinal) - obrigacao.valorPago,
          0
        )
      }

      obrigacao.pago = obrigacao.valorPago

      if (!obrigacao.pagamentos) {
        obrigacao.pagamentos = []
      }

      obrigacao.pagamentos.unshift(pagamento)
      pagamentosEscolares.value.unshift(pagamento)

      const entrada = await registarEntrada({
        origem: 'pagamento-escolar',
        origemPagamentoId: pagamento.id,
        categoria: obrigacao.categoria,
        descricao: `Pagamento: ${obrigacao.descricao}`,
        valor,
        data: dados.data,
        metodo: dados.metodo,
        metodoPagamento: dados.metodo,
        referencia: dados.referencia || '',
        tipoAssociacao: 'aluno',
        associacao: obrigacao.alunoNome ||
          `Aluno ${obrigacao.alunoId}`,
        alunoId: Number(obrigacao.alunoId),
        alunoIds: [Number(obrigacao.alunoId)],
        valoresIndividuais: [{
          alunoId: Number(obrigacao.alunoId),
          valor
        }],
        contaFinanceiraId: Number(dados.contaFinanceiraId),
        obrigacaoId: obrigacao.id
      })

      if (!entrada.sucesso) {
        return {
          sucesso: false,
          pagamentoRegistado: true,
          mensagem:
            'O pagamento escolar foi guardado, mas a entrada financeira não foi criada: ' +
            entrada.mensagem
        }
      }

      return {
        sucesso: true,
        mensagem: 'Pagamento escolar registado com sucesso!',
        dados: pagamento,
        estado: obterEstadoObrigacao(obrigacao),
        saldo: obrigacao.valorPendente
      }

    } catch (erro) {
      console.error('Erro ao registar pagamento:', erro)

      return {
        sucesso: false,
        mensagem: erro.response?.data?.message ||
          'Não foi possível registar o pagamento.'
      }
    }
  }

  // =====================================================
  // ELIMINAR ENTRADA NO MYSQL
  // =====================================================

  async function eliminarEntrada(id) {
    const movimento = entradas.value.find(item =>
      String(item.id) === String(id)
    )

    if (!movimento) {
      return {
        sucesso: false,
        mensagem: 'Entrada não encontrada.'
      }
    }

    if (movimento.origem === 'pagamento-escolar') {
      return {
        sucesso: false,
        mensagem: 'Este recebimento deve ser corrigido através da obrigação escolar.'
      }
    }

    try {
      await api.delete(`/movimentos-financeiros/${id}`)

      entradas.value = entradas.value.filter(item =>
        String(item.id) !== String(id)
      )

      await carregarContasFinanceiras()

      return {
        sucesso: true,
        mensagem: 'Entrada eliminada com sucesso!'
      }

    } catch (erro) {
      console.error('Erro ao eliminar entrada:', erro)

      return {
        sucesso: false,
        mensagem: erro.response?.data?.message ||
          'Não foi possível eliminar a entrada.'
      }
    }
  }

  // =====================================================
  // ELIMINAR SAÍDA NO MYSQL
  // =====================================================

  async function eliminarSaida(id) {
    const movimento = saidas.value.find(item =>
      String(item.id) === String(id)
    )

    if (!movimento) {
      return {
        sucesso: false,
        mensagem: 'Saída não encontrada.'
      }
    }

    if (
      movimento.origem === 'gestao-salarial' ||
      movimento.origemPagamentoId
    ) {
      return {
        sucesso: false,
        mensagem: 'Este movimento deve ser alterado na sua origem.'
      }
    }

    try {
      await api.delete(`/movimentos-financeiros/${id}`)

      saidas.value = saidas.value.filter(item =>
        String(item.id) !== String(id)
      )

      await carregarContasFinanceiras()

      return {
        sucesso: true,
        mensagem: 'Saída eliminada com sucesso!'
      }

    } catch (erro) {
      console.error('Erro ao eliminar saída:', erro)

      return {
        sucesso: false,
        mensagem: erro.response?.data?.message ||
          'Não foi possível eliminar a saída.'
      }
    }
  }

  // =====================================================
  // EXPORTAR
  // =====================================================

  return {
    entradas,
    saidas,
    contasFinanceiras,
    obrigacoes,
    pagamentosEscolares,

    totalEntradas,
    totalSaidas,
    totalSalarios,
    saldo,
    quantidadeEntradas,
    quantidadeSaidas,
    todosMovimentos,

    totalObrigacoes,
    totalPagoEscolar,
    totalDividaEscolar,
    obrigacoesPendentes,

    obterEstadoObrigacao,
    obterDiasEmAtraso,

    carregarMovimentos,
    carregarContasFinanceiras,
    carregarObrigacoes,
    carregarPagamentosEscolares,

    adicionarObrigacao,
    atualizarObrigacao,
    registarPagamentoEscolar,

    registarEntrada,
    registarSaida,

    eliminarEntrada,
    eliminarSaida
  }
})
