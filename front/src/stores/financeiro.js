
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useFinanceiroStore = defineStore('financeiro', () => {
  // MOVIMENTOS FINANCEIROS
  const entradas = ref([])
  const saidas = ref([])

  // GESTAO ESCOLAR
  const obrigacoes = ref([])
  const pagamentosEscolares = ref([])

  // RESUMOS
  const totalEntradas = computed(() =>
    entradas.value.reduce(
      (total, item) => total + Number(item.valor || 0), 0
    )
  )

  const totalSaidas = computed(() =>
    saidas.value.reduce(
      (total, item) => total + Number(item.valor || 0), 0
    )
  )

  const saldo = computed(() => totalEntradas.value - totalSaidas.value)

  const quantidadeEntradas = computed(() => entradas.value.length)
  const quantidadeSaidas = computed(() => saidas.value.length)

  const totalSalarios = computed(() =>
    saidas.value
      .filter(item => item.origem === 'gestao-salarial')
      .reduce((total, item) => total + Number(item.valor || 0), 0)
  )

  const totalObrigacoes = computed(() =>
    obrigacoes.value.reduce(
      (total, item) => total + Number(item.valorFinal || 0), 0
    )
  )

  const totalPagoEscolar = computed(() =>
    obrigacoes.value.reduce(
      (total, item) => total + Number(item.pago || 0), 0
    )
  )

  const totalDividaEscolar = computed(() =>
    obrigacoes.value.reduce(
      (total, item) => total + Math.max(
        Number(item.valorFinal || 0) - Number(item.pago || 0), 0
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

  // IDENTIFICADORES
  function criarId(prefixo) {
    return `${prefixo}-${Date.now()}-${Math.random().toString(36).slice(2, 7)}`
  }

  // ESTADO DA OBRIGACAO
  function obterEstadoObrigacao(obrigacao) {
    const devido = Number(obrigacao.valorFinal || 0)
    const pago = Number(obrigacao.pago || 0)

    if (pago <= 0) return 'Pendente'
    if (pago < devido) return 'Parcial'
    return 'Pago'
  }

  // VALIDACAO DE MOVIMENTOS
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

    return ''
  }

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

      if (!Number.isFinite(valorIndividual) || valorIndividual <= 0) {
        return 'Todos os alunos devem ter um valor individual superior a zero.'
      }

      soma += valorIndividual
    }

    if (Math.abs(soma - Number(movimento.valor)) > 0.01) {
      return 'A soma dos valores individuais deve corresponder ao valor total da entrada.'
    }

    return ''
  }

  // ENTRADAS
  function registarEntrada(movimento) {
    const erro = validarMovimento(movimento)

    if (erro) {
      return { sucesso: false, mensagem: erro }
    }

    const erroValores = validarValoresIndividuais(movimento)

    if (erroValores) {
      return { sucesso: false, mensagem: erroValores }
    }

    const novoMovimento = {
      ...movimento,
      id: movimento.id || criarId('ENT'),
      origem: movimento.origem || 'manual',
      valor: Number(movimento.valor),
      alunoIds: Array.isArray(movimento.alunoIds)
        ? [...movimento.alunoIds]
        : [],
      valoresIndividuais: Array.isArray(movimento.valoresIndividuais)
        ? movimento.valoresIndividuais.map(item => ({
            ...item,
            alunoId: Number(item.alunoId),
            valor: Number(item.valor)
          }))
        : [],
      criadoEm: movimento.criadoEm || new Date().toISOString()
    }

    if (entradas.value.some(item =>
      String(item.id) === String(novoMovimento.id)
    )) {
      return {
        sucesso: false,
        mensagem: 'Esta entrada já está registada.'
      }
    }

    entradas.value.unshift(novoMovimento)

    return {
      sucesso: true,
      mensagem: 'Entrada registada com sucesso!',
      dados: novoMovimento
    }
  }

  // SAIDAS
  function registarSaida(movimento) {
    const erro = validarMovimento(movimento)

    if (erro) {
      return { sucesso: false, mensagem: erro }
    }

    const novoMovimento = {
      ...movimento,
      id: movimento.id || criarId('SAI'),
      origem: movimento.origem || 'manual',
      valor: Number(movimento.valor),
      criadoEm: movimento.criadoEm || new Date().toISOString()
    }

    if (saidas.value.some(item =>
      String(item.id) === String(novoMovimento.id)
    )) {
      return {
        sucesso: false,
        mensagem: 'Esta saída já está registada.'
      }
    }

    if (
      novoMovimento.origemPagamentoId &&
      saidas.value.some(item =>
        item.origemPagamentoId === novoMovimento.origemPagamentoId
      )
    ) {
      return {
        sucesso: false,
        mensagem: 'Este pagamento já originou uma saída.'
      }
    }

    saidas.value.unshift(novoMovimento)

    return {
      sucesso: true,
      mensagem: 'Saída registada com sucesso!',
      dados: novoMovimento
    }
  }

  // CRIAR OBRIGACAO ESCOLAR
  function adicionarObrigacao(dados) {
    if (!dados.alunoId) {
      return {
        sucesso: false,
        mensagem: 'A obrigação deve estar associada a um aluno.'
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
    const valorFinal = valorOriginal - desconto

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

    // Evita duplicar a mesma obrigação da mesma origem.
    const duplicada = obrigacoes.value.some(item =>
      String(item.origemId) === String(dados.origemId) &&
      item.origemTipo === dados.origemTipo &&
      Number(item.alunoId) === Number(dados.alunoId) &&
      item.categoria === dados.categoria
    )

    if (duplicada) {
      return {
        sucesso: false,
        mensagem: 'Esta obrigação já foi criada.'
      }
    }

    const obrigacao = {
      ...dados,
      id: criarId('OBR'),
      alunoId: Number(dados.alunoId),
      valorOriginal,
      desconto,
      valorFinal,
      pago: 0,
      pagamentos: [],
      criadoEm: new Date().toISOString()
    }

    obrigacoes.value.push(obrigacao)

    return {
      sucesso: true,
      mensagem: 'Obrigação criada com sucesso!',
      dados: obrigacao
    }
  }

  // REGISTAR PAGAMENTO ESCOLAR
  function registarPagamentoEscolar(dados) {
    const obrigacao = obrigacoes.value.find(item =>
      String(item.id) === String(dados.obrigacaoId)
    )

    if (!obrigacao) {
      return {
        sucesso: false,
        mensagem: 'Obrigação não encontrada.'
      }
    }

    const valor = Number(dados.valor)
    const saldoAtual = Number(obrigacao.valorFinal) -
      Number(obrigacao.pago)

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

    const pagamentoId = criarId('PAG')

    const entrada = registarEntrada({
      id: pagamentoId,
      origem: 'pagamento-escolar',
      origemPagamentoId: pagamentoId,
      categoria: obrigacao.categoria,
      descricao: `Pagamento: ${obrigacao.descricao}`,
      valor,
      data: dados.data,
      metodo: dados.metodo,
      metodoPagamento: dados.metodo,
      referencia: dados.referencia || '',
      tipoAssociacao: 'aluno',
      associacao: obrigacao.alunoNome || `Aluno ${obrigacao.alunoId}`,
      alunoId: Number(obrigacao.alunoId),
      alunoIds: [Number(obrigacao.alunoId)],
      valoresIndividuais: [{
        alunoId: Number(obrigacao.alunoId),
        valor
      }],
      obrigacaoId: obrigacao.id
    })

    if (!entrada.sucesso) {
      return entrada
    }

    const pagamento = {
      id: pagamentoId,
      obrigacaoId: obrigacao.id,
      alunoId: obrigacao.alunoId,
      valor,
      data: dados.data,
      metodo: dados.metodo,
      referencia: dados.referencia || '',
      criadoEm: new Date().toISOString()
    }

    obrigacao.pago = Number(obrigacao.pago || 0) + valor
    obrigacao.pagamentos.push(pagamento)

    pagamentosEscolares.value.unshift(pagamento)

    return {
      sucesso: true,
      mensagem: 'Pagamento escolar registado com sucesso!',
      dados: pagamento,
      estado: obterEstadoObrigacao(obrigacao),
      saldo: Number(obrigacao.valorFinal) - Number(obrigacao.pago)
    }
  }

  // ELIMINAR ENTRADA
  function eliminarEntrada(id) {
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

    entradas.value = entradas.value.filter(item =>
      String(item.id) !== String(id)
    )

    return {
      sucesso: true,
      mensagem: 'Entrada eliminada com sucesso!'
    }
  }

  // ELIMINAR SAIDA
  function eliminarSaida(id) {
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

    saidas.value = saidas.value.filter(item =>
      String(item.id) !== String(id)
    )

    return {
      sucesso: true,
      mensagem: 'Saída eliminada com sucesso!'
    }
  }

  return {
    entradas,
    saidas,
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
    adicionarObrigacao,
    registarPagamentoEscolar,

    registarEntrada,
    registarSaida,
    eliminarEntrada,
    eliminarSaida
  }
})
