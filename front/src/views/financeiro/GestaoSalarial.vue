


<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useTrabalhadoresStore } from '../../stores/trabalhadores'
import { useFinanceiroStore } from '../../stores/financeiro'

const router = useRouter()
const trabalhadoresStore = useTrabalhadoresStore()
const financeiroStore = useFinanceiroStore()

// =====================================================
// PERÍODOS
// =====================================================

const meses = [
  { valor: '01', nome: 'Janeiro' },
  { valor: '02', nome: 'Fevereiro' },
  { valor: '03', nome: 'Março' },
  { valor: '04', nome: 'Abril' },
  { valor: '05', nome: 'Maio' },
  { valor: '06', nome: 'Junho' },
  { valor: '07', nome: 'Julho' },
  { valor: '08', nome: 'Agosto' },
  { valor: '09', nome: 'Setembro' },
  { valor: '10', nome: 'Outubro' },
  { valor: '11', nome: 'Novembro' },
  { valor: '12', nome: 'Dezembro' }
]

const anos = [2025, 2026, 2027, 2028]

const hoje = new Date()
const mesSelecionado = ref(String(hoje.getMonth() + 1).padStart(2, '0'))
const anoSelecionado = ref(hoje.getFullYear())

const periodoSelecionado = computed(() => {
  return `${anoSelecionado.value}-${mesSelecionado.value}`
})

const nomePeriodo = computed(() => {
  const mes = meses.find(m => m.valor === mesSelecionado.value)
  return `${mes?.nome || ''} de ${anoSelecionado.value}`
})

// =====================================================
// FORMATAÇÃO
// =====================================================

const formatarMoeda = valor => {
  return new Intl.NumberFormat('pt-AO', {
    style: 'currency',
    currency: 'AOA',
    maximumFractionDigits: 0
  }).format(Number(valor || 0))
}

const formatarData = data => {
  if (!data) return '—'

  const [ano, mes, dia] = String(data).split('-')
  return `${dia}/${mes}/${ano}`
}

const obterDataHoje = () => {
  const data = new Date()
  const ano = data.getFullYear()
  const mes = String(data.getMonth() + 1).padStart(2, '0')
  const dia = String(data.getDate()).padStart(2, '0')

  return `${ano}-${mes}-${dia}`
}

// =====================================================
// TRABALHADORES PARTILHADOS
// =====================================================

const trabalhadores = computed(() => {
  return trabalhadoresStore.trabalhadores.map(t => ({
    ...t,
    nome: t.nomeCompleto,
    numero: t.numeroFuncionario,
    dataInicio: t.dataAdmissao,
    activo: t.estado === 'Activo',
    salarioBase: Number(t.salarioBase || 0),
    subsidios: Number(t.subsidios || 0),
    descontos: Number(t.descontos || 0)
  }))
})

// =====================================================
// CONTAS FINANCEIRAS DA ESCOLA
// =====================================================

const contasDisponiveis = computed(() => {
  return (financeiroStore.contasFinanceiras || []).filter(conta => {
    return String(conta.estado || 'ACTIVA').toUpperCase() === 'ACTIVA'
  })
})

const carregarContasFinanceiras = async () => {
  try {
    await financeiroStore.carregarContasFinanceiras()
  } catch (erro) {
    console.error('Erro ao carregar contas financeiras:', erro)

    mostrarNotificacao(
      'Não foi possível carregar as contas financeiras.',
      'erro'
    )
  }
}

onMounted(async () => {
  await carregarContasFinanceiras()
})

// =====================================================
// FOLHAS SALARIAIS
// =====================================================

const CHAVE_FOLHAS = 'jasmy_folhas_salariais_v1'

const carregarFolhas = () => {
  try {
    const dados = JSON.parse(
      localStorage.getItem(CHAVE_FOLHAS) || '[]'
    )

    return Array.isArray(dados) ? dados : []
  } catch (erro) {
    console.error('Erro ao carregar folhas salariais:', erro)
    return []
  }
}

const folhasSalariais = ref(carregarFolhas())

const guardarFolhas = () => {
  try {
    localStorage.setItem(
      CHAVE_FOLHAS,
      JSON.stringify(folhasSalariais.value)
    )
    return true
  } catch (erro) {
    console.error('Erro ao guardar folhas salariais:', erro)
    return false
  }
}

watch(
  folhasSalariais,
  () => guardarFolhas(),
  { deep: true }
)

const folhaAtual = computed(() => {
  return folhasSalariais.value.find(
    folha => folha.periodo === periodoSelecionado.value
  ) || null
})

const folhaJaExiste = computed(() => Boolean(folhaAtual.value))

const funcionariosDaFolha = computed(() => {
  return folhaAtual.value?.funcionarios || []
})

// =====================================================
// RESUMO DA FOLHA
// =====================================================

const valorPagoFuncionario = funcionario => {
  return (funcionario.pagamentos || []).reduce(
    (total, pagamento) => total + Number(pagamento.valor || 0),
    0
  )
}

const saldoFuncionario = funcionario => {
  return Math.max(
    0,
    Number(funcionario.liquido || 0) - valorPagoFuncionario(funcionario)
  )
}

const situacaoFuncionario = funcionario => {
  const pago = valorPagoFuncionario(funcionario)
  const liquido = Number(funcionario.liquido || 0)

  if (pago <= 0) return 'Pendente'
  if (pago >= liquido) return 'Pago'

  return 'Parcial'
}

const progressoFuncionario = funcionario => {
  const liquido = Number(funcionario.liquido || 0)

  if (liquido <= 0) return 0

  return Math.min(
    100,
    (valorPagoFuncionario(funcionario) / liquido) * 100
  )
}

const totalFolha = computed(() => {
  return funcionariosDaFolha.value.reduce(
    (total, funcionario) => total + Number(funcionario.liquido || 0),
    0
  )
})

const totalPago = computed(() => {
  return funcionariosDaFolha.value.reduce(
    (total, funcionario) => total + valorPagoFuncionario(funcionario),
    0
  )
})

const totalPendente = computed(() => {
  return Math.max(0, totalFolha.value - totalPago.value)
})

const totalFuncionarios = computed(() => {
  return funcionariosDaFolha.value.length
})

const totalPagamentos = computed(() => {
  return funcionariosDaFolha.value.reduce(
    (total, funcionario) => total + (funcionario.pagamentos || []).length,
    0
  )
})

// =====================================================
// PESQUISA E FILTROS
// =====================================================

const pesquisa = ref('')
const filtroSituacao = ref('Todos')

const funcionariosFiltrados = computed(() => {
  const termo = pesquisa.value.trim().toLowerCase()

  return funcionariosDaFolha.value.filter(funcionario => {
    const correspondePesquisa =
      !termo ||
      String(funcionario.nome || '').toLowerCase().includes(termo) ||
      String(funcionario.numero || '').toLowerCase().includes(termo)

    const situacao = situacaoFuncionario(funcionario)

    const correspondeSituacao =
      filtroSituacao.value === 'Todos' ||
      situacao === filtroSituacao.value

    return correspondePesquisa && correspondeSituacao
  })
})

// =====================================================
// NOTIFICAÇÕES
// =====================================================

const notificacao = ref('')
const tipoNotificacao = ref('sucesso')
let temporizadorNotificacao = null

const mostrarNotificacao = (mensagem, tipo = 'sucesso') => {
  notificacao.value = mensagem
  tipoNotificacao.value = tipo

  if (temporizadorNotificacao) {
    clearTimeout(temporizadorNotificacao)
  }

  temporizadorNotificacao = setTimeout(() => {
    notificacao.value = ''
  }, 3500)
}

// =====================================================
// GERAR FOLHA SALARIAL
// =====================================================

const gerarFolha = () => {
  if (folhaJaExiste.value) {
    mostrarNotificacao(
      'Já existe uma folha salarial para este período.',
      'erro'
    )
    return
  }

  const [ano, mes] = periodoSelecionado.value.split('-').map(Number)
  const ultimoDia = new Date(ano, mes, 0).getDate()

  const dataLimite = [
    ano,
    String(mes).padStart(2, '0'),
    String(ultimoDia).padStart(2, '0')
  ].join('-')

  const trabalhadoresElegiveis = trabalhadores.value.filter(trabalhador => {
    return (
      trabalhador.activo &&
      trabalhador.dataInicio &&
      trabalhador.dataInicio <= dataLimite
    )
  })

  if (!trabalhadoresElegiveis.length) {
    mostrarNotificacao(
      'Não existem trabalhadores activos elegíveis para este período.',
      'erro'
    )
    return
  }

  const funcionarios = trabalhadoresElegiveis.map(trabalhador => {
    const salarioBase = Number(trabalhador.salarioBase || 0)
    const subsidios = Number(trabalhador.subsidios || 0)
    const descontos = Number(trabalhador.descontos || 0)

    return {
      trabalhadorId: trabalhador.id,
      nome: trabalhador.nome,
      numero: trabalhador.numero,
      cargo: trabalhador.cargo || '',
      departamento: trabalhador.departamento || '',
      salarioBase,
      subsidios,
      descontos,
      liquido: salarioBase + subsidios - descontos,
      pagamentos: []
    }
  })

  const novaFolha = {
    id: `FOL-${periodoSelecionado.value}-${Date.now()}`,
    periodo: periodoSelecionado.value,
    dataGeracao: obterDataHoje(),
    funcionarios
  }

  folhasSalariais.value.push(novaFolha)
  guardarFolhas()

  mostrarNotificacao(
    `Folha salarial de ${nomePeriodo.value} gerada com sucesso!`
  )
}

// =====================================================
// DETALHES DO TRABALHADOR
// =====================================================

const mostrarDetalhes = ref(false)
const funcionarioSelecionado = ref(null)

const abrirDetalhes = funcionario => {
  funcionarioSelecionado.value = funcionario
  mostrarDetalhes.value = true
}

const fecharDetalhes = () => {
  mostrarDetalhes.value = false
  funcionarioSelecionado.value = null
}

// =====================================================
// PAGAMENTOS PARCIAIS OU TOTAIS
// =====================================================

const mostrarModalPagamento = ref(false)
const funcionarioPagamento = ref(null)
const carregandoPagamento = ref(false)

const pagamento = ref({
  valor: 0,
  data: obterDataHoje(),
  metodo: 'Transferência bancária',
  contaFinanceiraId: '',
  referencia: '',
  observacao: ''
})

const abrirPagamento = funcionario => {
  funcionarioPagamento.value = funcionario

  pagamento.value = {
    valor: saldoFuncionario(funcionario),
    data: obterDataHoje(),
    metodo: 'Transferência bancária',
    contaFinanceiraId: '',
    referencia: '',
    observacao: ''
  }

  mostrarModalPagamento.value = true
}

const fecharPagamento = () => {
  if (carregandoPagamento.value) return

  mostrarModalPagamento.value = false
  funcionarioPagamento.value = null
}

const registarPagamento = async () => {
  const funcionario = funcionarioPagamento.value

  if (!funcionario || carregandoPagamento.value) return

  const valor = Number(pagamento.value.valor)
  const saldo = saldoFuncionario(funcionario)
  const contaFinanceiraId = Number(pagamento.value.contaFinanceiraId)

  if (!Number.isFinite(valor) || valor <= 0) {
    mostrarNotificacao('Introduza um valor de pagamento válido.', 'erro')
    return
  }

  if (valor > saldo) {
    mostrarNotificacao(
      'O valor não pode ser superior ao saldo em dívida.',
      'erro'
    )
    return
  }

  if (!pagamento.value.data) {
    mostrarNotificacao('Seleccione a data do pagamento.', 'erro')
    return
  }

  if (pagamento.value.data > obterDataHoje()) {
    mostrarNotificacao(
      'A data do pagamento não pode ser futura.',
      'erro'
    )
    return
  }

  if (!pagamento.value.metodo) {
    mostrarNotificacao('Seleccione o método de pagamento.', 'erro')
    return
  }

  if (!contaFinanceiraId || !Number.isFinite(contaFinanceiraId)) {
    mostrarNotificacao(
      'Seleccione a conta financeira de origem.',
      'erro'
    )
    return
  }

  const contaSelecionada = contasDisponiveis.value.find(
    conta => Number(conta.id) === contaFinanceiraId
  )

  if (!contaSelecionada) {
    mostrarNotificacao(
      'A conta financeira seleccionada não está activa ou disponível.',
      'erro'
    )
    return
  }

  const pagamentoId = `SAL-${Date.now()}-${Math.random()
    .toString(36)
    .slice(2, 8)}`

  const novoPagamento = {
    id: pagamentoId,
    data: pagamento.value.data,
    metodo: pagamento.value.metodo,
    valor,
    contaFinanceiraId,
    contaFinanceiraNome: contaSelecionada.nome,
    referencia: pagamento.value.referencia.trim() || pagamentoId,
    observacao: pagamento.value.observacao.trim()
  }

  carregandoPagamento.value = true

  try {
    // Registar primeiro a saída financeira da escola.
    const resultadoFinanceiro = await financeiroStore.registarSaida({
      id: `SAI-${pagamentoId}`,
      origem: 'gestao-salarial',
      origemPagamentoId: pagamentoId,
      categoria: 'Salários',
      descricao: `Pagamento salarial - ${funcionario.nome}`,
      valor,
      data: pagamento.value.data,
      metodo: pagamento.value.metodo,
      metodoPagamento: pagamento.value.metodo,
      referencia: novoPagamento.referencia,
      tipo: 'SAIDA',
      tipoAssociacao: 'trabalhador',
      trabalhadorId: funcionario.trabalhadorId,
      trabalhadorIds: [funcionario.trabalhadorId],
      associacao: funcionario.nome,
      contaFinanceiraId,
      periodo: periodoSelecionado.value,
      observacoes: pagamento.value.observacao.trim()
    })

    if (!resultadoFinanceiro || resultadoFinanceiro.sucesso === false) {
      mostrarNotificacao(
        resultadoFinanceiro?.mensagem ||
        'Não foi possível registar a saída financeira.',
        'erro'
      )
      return
    }

    // Só actualizar o histórico salarial depois da saída ser registada.
    if (!Array.isArray(funcionario.pagamentos)) {
      funcionario.pagamentos = []
    }

    funcionario.pagamentos.push(novoPagamento)

    guardarFolhas()

    mostrarNotificacao(
      'Pagamento salarial registado e associado às saídas financeiras!'
    )

    mostrarModalPagamento.value = false
    funcionarioPagamento.value = null

  } catch (erro) {
    console.error('Erro ao registar pagamento salarial:', erro)

    mostrarNotificacao(
      erro.response?.data?.message ||
      erro.response?.data?.mensagem ||
      erro.message ||
      'Ocorreu um erro ao registar o pagamento salarial.',
      'erro'
    )
  } finally {
    carregandoPagamento.value = false
  }
}

// =====================================================
// HISTÓRICO DE PAGAMENTOS
// =====================================================

const historicoPagamentos = computed(() => {
  const lista = []

  funcionariosDaFolha.value.forEach(funcionario => {
    ;(funcionario.pagamentos || []).forEach(item => {
      lista.push({
        ...item,
        nome: funcionario.nome,
        numero: funcionario.numero
      })
    })
  })

  return lista.sort((a, b) => b.data.localeCompare(a.data))
})

// =====================================================
// HISTÓRICO DE FOLHAS
// =====================================================

const mostrarHistoricoFolhas = ref(false)

const folhasOrdenadas = computed(() => {
  return [...folhasSalariais.value].sort((a, b) => {
    return b.periodo.localeCompare(a.periodo)
  })
})

const consultarFolha = periodo => {
  const [ano, mes] = periodo.split('-')

  anoSelecionado.value = Number(ano)
  mesSelecionado.value = mes

  mostrarHistoricoFolhas.value = false
}

// =====================================================
// CONFIGURAÇÃO SALARIAL
// =====================================================

const mostrarModalConfiguracao = ref(false)
const trabalhadorConfiguracao = ref(null)

const configuracao = ref({
  nome: '',
  cargo: '',
  departamento: '',
  salarioBase: 0,
  subsidios: 0,
  descontos: 0,
  dataInicio: '',
  activo: true
})

const abrirConfiguracao = trabalhador => {
  trabalhadorConfiguracao.value = trabalhador

  configuracao.value = {
    nome: trabalhador.nome,
    cargo: trabalhador.cargo || '',
    departamento: trabalhador.departamento || '',
    salarioBase: Number(trabalhador.salarioBase || 0),
    subsidios: Number(trabalhador.subsidios || 0),
    descontos: Number(trabalhador.descontos || 0),
    dataInicio: trabalhador.dataInicio || '',
    activo: trabalhador.activo
  }

  mostrarModalConfiguracao.value = true
}

const fecharConfiguracao = () => {
  mostrarModalConfiguracao.value = false
  trabalhadorConfiguracao.value = null
}

const guardarConfiguracao = () => {
  const trabalhador = trabalhadorConfiguracao.value

  if (!trabalhador) return

  const salarioBase = Number(configuracao.value.salarioBase)
  const subsidios = Number(configuracao.value.subsidios)
  const descontos = Number(configuracao.value.descontos)

  if (!configuracao.value.cargo.trim()) {
    mostrarNotificacao('Informe o cargo do trabalhador.', 'erro')
    return
  }

  if (!configuracao.value.departamento) {
    mostrarNotificacao('Seleccione o departamento.', 'erro')
    return
  }

  if (!configuracao.value.dataInicio) {
    mostrarNotificacao('Informe a data de início.', 'erro')
    return
  }

  if (
    !Number.isFinite(salarioBase) ||
    !Number.isFinite(subsidios) ||
    !Number.isFinite(descontos) ||
    salarioBase < 0 ||
    subsidios < 0 ||
    descontos < 0
  ) {
    mostrarNotificacao(
      'Os valores salariais não podem ser negativos.',
      'erro'
    )
    return
  }

  if (salarioBase + subsidios - descontos < 0) {
    mostrarNotificacao(
      'Os descontos não podem ser superiores ao salário e subsídios.',
      'erro'
    )
    return
  }

  trabalhadoresStore.atualizarTrabalhador(trabalhador.id, {
    cargo: configuracao.value.cargo.trim(),
    departamento: configuracao.value.departamento,
    dataAdmissao: configuracao.value.dataInicio,
    estado: configuracao.value.activo ? 'Activo' : 'Inactivo'
  })

  trabalhadoresStore.atualizarSalario(trabalhador.id, {
    salarioBase,
    subsidios,
    descontos
  })

  mostrarNotificacao('Configuração salarial actualizada com sucesso!')
  fecharConfiguracao()
}

// =====================================================
// ACTIVAR / DESACTIVAR TRABALHADOR
// =====================================================

const alterarEstado = trabalhador => {
  trabalhadoresStore.alterarEstado(trabalhador.id)

  const estadoNovo = trabalhador.activo ? 'Inactivo' : 'Activo'

  mostrarNotificacao(
    `Trabalhador ${estadoNovo.toLowerCase()} com sucesso!`
  )
}

// =====================================================
// RESUMO DA CONFIGURAÇÃO SALARIAL
// =====================================================

const trabalhadoresActivos = computed(() => {
  return trabalhadores.value.filter(trabalhador => trabalhador.activo).length
})

const totalSalariosConfigurados = computed(() => {
  return trabalhadores.value
    .filter(trabalhador => trabalhador.activo)
    .reduce((total, trabalhador) => {
      return total +
        Number(trabalhador.salarioBase || 0) +
        Number(trabalhador.subsidios || 0) -
        Number(trabalhador.descontos || 0)
    }, 0)
})
</script>



<template>
  <div class="salarios-page">

    <!-- NOTIFICACAO -->
    <transition name="notificacao">
      <div
        v-if="notificacao"
        class="notificacao"
        :class="tipoNotificacao"
      >
        <span class="notificacao-icone">
          {{ tipoNotificacao === 'erro' ? '!' : '✓' }}
        </span>
        {{ notificacao }}
      </div>
    </transition>

    <!-- CABECALHO -->
    <header class="cabecalho">
      <div class="cabecalho-esquerda">
        <button class="btn-voltar" @click="router.back()">
          <span>←</span>
        </button>

        <div>
          <span class="etiqueta">GESTÃO FINANCEIRA</span>
          <h1>Gestão Salarial</h1>
          <p>Controlo de folhas salariais e pagamentos dos trabalhadores.</p>
        </div>
      </div>

      <button
        class="btn-historico"
        @click="mostrarHistoricoFolhas = true"
      >
        <span>▤</span>
        Histórico de folhas
      </button>
    </header>

    <!-- SELECCAO DO PERIODO -->
    <section class="periodo-card">
      <div class="periodo-info">
        <div class="periodo-icone">▣</div>

        <div>
          <span>PERÍODO DE PROCESSAMENTO</span>
          <h2>{{ nomePeriodo }}</h2>
          <p>
            {{
              folhaJaExiste
                ? 'Folha salarial já gerada para este período.'
                : 'Ainda não existe uma folha salarial para este período.'
            }}
          </p>
        </div>
      </div>

      <div class="periodo-controlos">
        <div class="campo-periodo">
          <label>Mês</label>
          <select v-model="mesSelecionado">
            <option
              v-for="mes in meses"
              :key="mes.valor"
              :value="mes.valor"
            >
              {{ mes.nome }}
            </option>
          </select>
        </div>

        <div class="campo-periodo">
          <label>Ano</label>
          <select v-model.number="anoSelecionado">
            <option v-for="ano in anos" :key="ano" :value="ano">
              {{ ano }}
            </option>
          </select>
        </div>

        <button
          v-if="!folhaJaExiste"
          class="btn-gerar"
          @click="gerarFolha"
        >
          + Gerar folha
        </button>

        <div v-else class="estado-gerada">
          <span>✓</span>
          Folha gerada
        </div>
      </div>
    </section>

    <!-- RESUMO DA FOLHA -->
    <section class="resumo">
      <div class="resumo-card">
        <div class="resumo-topo">
          <span>Total da folha</span>
          <div class="resumo-icone azul">▤</div>
        </div>
        <h2>{{ formatarMoeda(totalFolha) }}</h2>
        <p>Valor líquido a pagar</p>
      </div>

      <div class="resumo-card">
        <div class="resumo-topo">
          <span>Total pago</span>
          <div class="resumo-icone verde">✓</div>
        </div>
        <h2>{{ formatarMoeda(totalPago) }}</h2>
        <p>Pagamentos efectuados</p>
      </div>

      <div class="resumo-card">
        <div class="resumo-topo">
          <span>Valor pendente</span>
          <div class="resumo-icone laranja">◷</div>
        </div>
        <h2>{{ formatarMoeda(totalPendente) }}</h2>
        <p>Por pagar aos trabalhadores</p>
      </div>

      <div class="resumo-card">
        <div class="resumo-topo">
          <span>Trabalhadores</span>
          <div class="resumo-icone roxo">♙</div>
        </div>
        <h2>{{ totalFuncionarios }}</h2>
        <p>Incluídos nesta folha</p>
      </div>
    </section>

    <!-- SEM FOLHA GERADA -->
    <section v-if="!folhaJaExiste" class="sem-folha">
      <div class="sem-folha-icone">▤</div>
      <h2>Nenhuma folha salarial encontrada</h2>
      <p>
        Ainda não foi gerada uma folha para {{ nomePeriodo }}.
        Gere a folha para calcular os salários dos trabalhadores activos.
      </p>
      <button class="btn-gerar" @click="gerarFolha">
        + Gerar folha salarial
      </button>
    </section>

    <template v-else>

      <!-- TABELA DA FOLHA -->
      <section class="painel">
        <div class="painel-cabecalho">
          <div>
            <h2>Trabalhadores da folha</h2>
            <p>Salários processados para {{ nomePeriodo }}.</p>
          </div>

          <div class="filtros">
            <div class="pesquisa">
              <span>⌕</span>
              <input
                v-model="pesquisa"
                placeholder="Pesquisar trabalhador..."
              />
            </div>

            <select v-model="filtroSituacao">
              <option>Todos</option>
              <option>Pago</option>
              <option>Parcial</option>
              <option>Pendente</option>
            </select>
          </div>
        </div>

        <div class="tabela-responsiva">
          <table>
            <thead>
              <tr>
                <th>TRABALHADOR</th>
                <th>SALÁRIO BASE</th>
                <th>SUBSÍDIOS</th>
                <th>DESCONTOS</th>
                <th>VALOR LÍQUIDO</th>
                <th>VALOR PAGO</th>
                <th>SALDO</th>
                <th>SITUAÇÃO</th>
                <th>ACÇÕES</th>
              </tr>
            </thead>

            <tbody>
              <tr
                v-for="funcionario in funcionariosFiltrados"
                :key="funcionario.trabalhadorId"
              >
                <td>
                  <div class="trabalhador-info">
                    <div class="avatar">
                      {{ funcionario.nome.charAt(0) }}
                    </div>

                    <div>
                      <strong>{{ funcionario.nome }}</strong>
                      <small>{{ funcionario.numero }}</small>
                    </div>
                  </div>
                </td>

                <td>{{ formatarMoeda(funcionario.salarioBase) }}</td>
                <td class="valor-verde">
                  {{ formatarMoeda(funcionario.subsidios) }}
                </td>
                <td class="valor-vermelho">
                  {{ formatarMoeda(funcionario.descontos) }}
                </td>
                <td class="valor-destaque">
                  {{ formatarMoeda(funcionario.liquido) }}
                </td>
                <td class="valor-verde">
                  {{ formatarMoeda(valorPagoFuncionario(funcionario)) }}
                </td>
                <td class="valor-pendente">
                  {{ formatarMoeda(saldoFuncionario(funcionario)) }}
                </td>

                <td>
                  <span
                    class="estado"
                    :class="situacaoFuncionario(funcionario).toLowerCase()"
                  >
                    {{ situacaoFuncionario(funcionario) }}
                  </span>
                </td>

                <td>
                  <div class="acoes">
                    <button
                      class="acao-ver"
                      title="Ver detalhes"
                      @click="abrirDetalhes(funcionario)"
                    >
                      ◉
                    </button>

                    <button
                      v-if="saldoFuncionario(funcionario) > 0"
                      class="acao-pagar"
                      title="Registar pagamento"
                      @click="abrirPagamento(funcionario)"
                    >
                      +
                    </button>
                  </div>
                </td>
              </tr>

              <tr v-if="!funcionariosFiltrados.length">
                <td colspan="9" class="sem-resultados">
                  Nenhum trabalhador encontrado.
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>

      <!-- HISTORICO DE PAGAMENTOS -->
      <section class="painel historico-painel">
        <div class="painel-cabecalho">
          <div>
            <h2>Histórico de pagamentos</h2>
            <p>Movimentos salariais de {{ nomePeriodo }}.</p>
          </div>

          <span class="contador">
            {{ totalPagamentos }} pagamento(s)
          </span>
        </div>

        <div class="tabela-responsiva">
          <table>
            <thead>
              <tr>
                <th>DATA</th>
                <th>TRABALHADOR</th>
                <th>REFERÊNCIA</th>
                <th>MÉTODO</th>
                <th>VALOR</th>
              </tr>
            </thead>

            <tbody>
              <tr
                v-for="item in historicoPagamentos"
                :key="item.id"
              >
                <td>{{ formatarData(item.data) }}</td>

                <td>
                  <div class="nome-historico">
                    <strong>{{ item.nome }}</strong>
                    <small>{{ item.numero }}</small>
                  </div>
                </td>

                <td>{{ item.referencia }}</td>
                <td>{{ item.metodo }}</td>
                <td class="valor-verde">
                  {{ formatarMoeda(item.valor) }}
                </td>
              </tr>

              <tr v-if="!historicoPagamentos.length">
                <td colspan="5" class="sem-resultados">
                  Ainda não existem pagamentos registados nesta folha.
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>

    </template>

    <!-- CONFIGURACAO DOS TRABALHADORES -->
    <section class="painel configuracao-painel">
      <div class="painel-cabecalho">
        <div>
          <h2>Configuração salarial</h2>
          <p>Definição dos salários e condições dos trabalhadores.</p>
        </div>

        <span class="contador">
          {{ trabalhadoresActivos }} activos
        </span>
      </div>

      <div class="config-resumo">
        <div>
          <span>Trabalhadores activos</span>
          <strong>{{ trabalhadoresActivos }}</strong>
        </div>

        <div>
          <span>Total líquido configurado</span>
          <strong>{{ formatarMoeda(totalSalariosConfigurados) }}</strong>
        </div>
      </div>

      <div class="tabela-responsiva">
        <table>
          <thead>
            <tr>
              <th>TRABALHADOR</th>
              <th>CARGO</th>
              <th>DEPARTAMENTO</th>
              <th>SALÁRIO BASE</th>
              <th>ESTADO</th>
              <th>ACÇÕES</th>
            </tr>
          </thead>

          <tbody>
            <tr v-for="trabalhador in trabalhadores" :key="trabalhador.id">
              <td>
                <div class="trabalhador-info">
                  <div class="avatar">
                    {{ trabalhador.nome.charAt(0) }}
                  </div>

                  <div>
                    <strong>{{ trabalhador.nome }}</strong>
                    <small>{{ trabalhador.numero }}</small>
                  </div>
                </div>
              </td>

              <td>{{ trabalhador.cargo }}</td>
              <td>{{ trabalhador.departamento }}</td>
              <td>{{ formatarMoeda(trabalhador.salarioBase) }}</td>

              <td>
                <span
                  class="estado"
                  :class="trabalhador.activo ? 'pago' : 'inactivo'"
                >
                  {{ trabalhador.activo ? 'Activo' : 'Inactivo' }}
                </span>
              </td>

              <td>
                <div class="acoes">
                  <button
                    class="acao-ver"
                    title="Editar configuração"
                    @click="abrirConfiguracao(trabalhador)"
                  >
                    ✎
                  </button>

                  <button
                    class="acao-estado"
                    :title="trabalhador.activo ? 'Desactivar' : 'Activar'"
                    @click="alterarEstado(trabalhador)"
                  >
                    {{ trabalhador.activo ? '−' : '+' }}
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>

    <!-- MODAL DETALHES -->
    <div
      v-if="mostrarDetalhes && funcionarioSelecionado"
      class="modal-fundo"
      @click.self="fecharDetalhes"
    >
      <div class="modal modal-detalhes">
        <div class="modal-cabecalho">
          <div>
            <span class="etiqueta">DETALHES SALARIAIS</span>
            <h2>{{ funcionarioSelecionado.nome }}</h2>
            <p>{{ funcionarioSelecionado.numero }} · {{ nomePeriodo }}</p>
          </div>

          <button class="fechar" @click="fecharDetalhes">×</button>
        </div>

        <div class="detalhe-identidade">
          <div class="avatar avatar-grande">
            {{ funcionarioSelecionado.nome.charAt(0) }}
          </div>

          <div>
            <strong>{{ funcionarioSelecionado.cargo }}</strong>
            <span>{{ funcionarioSelecionado.departamento }}</span>
          </div>

          <span
            class="estado"
            :class="situacaoFuncionario(funcionarioSelecionado).toLowerCase()"
          >
            {{ situacaoFuncionario(funcionarioSelecionado) }}
          </span>
        </div>

        <div class="detalhe-valores">
          <div>
            <span>Salário base</span>
            <strong>{{ formatarMoeda(funcionarioSelecionado.salarioBase) }}</strong>
          </div>

          <div>
            <span>Subsídios</span>
            <strong class="valor-verde">
              {{ formatarMoeda(funcionarioSelecionado.subsidios) }}
            </strong>
          </div>

          <div>
            <span>Descontos</span>
            <strong class="valor-vermelho">
              {{ formatarMoeda(funcionarioSelecionado.descontos) }}
            </strong>
          </div>

          <div class="detalhe-total">
            <span>Salário líquido</span>
            <strong>{{ formatarMoeda(funcionarioSelecionado.liquido) }}</strong>
          </div>
        </div>

        <div class="progresso-area">
          <div class="progresso-texto">
            <span>Progresso do pagamento</span>
            <strong>{{ progressoFuncionario(funcionarioSelecionado).toFixed(0) }}%</strong>
          </div>

          <div class="barra">
            <div
              class="barra-preenchida"
              :style="{ width: `${progressoFuncionario(funcionarioSelecionado)}%` }"
            ></div>
          </div>

          <div class="progresso-valores">
            <span>Pago: {{ formatarMoeda(valorPagoFuncionario(funcionarioSelecionado)) }}</span>
            <span>Saldo: {{ formatarMoeda(saldoFuncionario(funcionarioSelecionado)) }}</span>
          </div>
        </div>

        <h3 class="subtitulo-modal">Pagamentos realizados</h3>

        <div
          v-if="funcionarioSelecionado.pagamentos.length"
          class="lista-pagamentos"
        >
          <div
            v-for="item in funcionarioSelecionado.pagamentos"
            :key="item.id"
            class="pagamento-item"
          >
            <div>
              <strong>{{ item.metodo }}</strong>
              <span>{{ formatarData(item.data) }} · {{ item.referencia }}</span>
            </div>

            <strong class="valor-verde">
              {{ formatarMoeda(item.valor) }}
            </strong>
          </div>
        </div>

        <div v-else class="vazio-pagamentos">
          Ainda não existem pagamentos registados.
        </div>

        <div class="modal-accoes">
          <button class="btn-secundario" @click="fecharDetalhes">
            Fechar
          </button>

          <button
            v-if="saldoFuncionario(funcionarioSelecionado) > 0"
            class="btn-principal"
            @click="abrirPagamento(funcionarioSelecionado); fecharDetalhes()"
          >
            Registar pagamento
          </button>
        </div>
      </div>
    </div>

    <!-- MODAL PAGAMENTO -->
    <!-- MODAL PAGAMENTO -->
<div
  v-if="mostrarModalPagamento && funcionarioPagamento"
  class="modal-fundo"
  @click.self="fecharPagamento"
>
  <div class="modal modal-pagamento">
    <div class="modal-cabecalho">
      <div>
        <span class="etiqueta">PROCESSAMENTO FINANCEIRO</span>
        <h2>Registar pagamento</h2>
        <p>{{ funcionarioPagamento.nome }} · {{ nomePeriodo }}</p>
      </div>

      <button
        class="fechar"
        :disabled="carregandoPagamento"
        @click="fecharPagamento"
      >
        ×
      </button>
    </div>

    <div class="saldo-pagamento">
      <div>
        <span>Salário líquido</span>
        <strong>{{ formatarMoeda(funcionarioPagamento.liquido) }}</strong>
      </div>

      <div>
        <span>Já pago</span>
        <strong class="valor-verde">
          {{ formatarMoeda(valorPagoFuncionario(funcionarioPagamento)) }}
        </strong>
      </div>

      <div class="saldo-destaque">
        <span>Saldo disponível para pagamento</span>
        <strong>{{ formatarMoeda(saldoFuncionario(funcionarioPagamento)) }}</strong>
      </div>
    </div>

    <div class="formulario-modal">
      <div class="campo">
        <label>Valor a pagar (Kz) *</label>
        <input
          v-model.number="pagamento.valor"
          type="number"
          min="1"
          :max="saldoFuncionario(funcionarioPagamento)"
          placeholder="Introduza o valor"
        />

        <button
          class="btn-pagar-total"
          type="button"
          @click="pagamento.valor = saldoFuncionario(funcionarioPagamento)"
        >
          Pagar saldo total
        </button>
      </div>

      <div class="campo">
        <label>Data do pagamento *</label>
        <input
          v-model="pagamento.data"
          type="date"
          :max="obterDataHoje()"
        />
      </div>

      <div class="campo">
        <label>Método de pagamento *</label>
        <select v-model="pagamento.metodo">
          <option>Transferência bancária</option>
          <option>Numerário</option>
          <option>Multicaixa Express</option>
          <option>Depósito bancário</option>
          <option>Cheque</option>
        </select>
      </div>

      <div class="campo">
        <label>Conta financeira de origem *</label>
        <select v-model.number="pagamento.contaFinanceiraId">
          <option value="" disabled>
            Seleccione a conta da escola
          </option>

          <option
            v-for="conta in contasDisponiveis"
            :key="conta.id"
            :value="Number(conta.id)"
          >
            {{ conta.nome }} — Saldo:
            {{ formatarMoeda(conta.saldoActual) }}
          </option>
        </select>

        <small
          v-if="!contasDisponiveis.length"
          style="color: #ce5656"
        >
          Não existem contas financeiras activas disponíveis.
        </small>
      </div>

      <div class="campo">
        <label>Referência</label>
        <input
          v-model="pagamento.referencia"
          placeholder="Número do comprovativo"
        />
      </div>

      <div class="campo campo-completo">
        <label>Observações</label>
        <textarea
          v-model="pagamento.observacao"
          rows="3"
          placeholder="Observações adicionais..."
        ></textarea>
      </div>
    </div>

    <div class="modal-accoes">
      <button
        class="btn-secundario"
        :disabled="carregandoPagamento"
        @click="fecharPagamento"
      >
        Cancelar
      </button>

      <button
        class="btn-principal"
        :disabled="carregandoPagamento || !contasDisponiveis.length"
        @click="registarPagamento"
      >
        {{ carregandoPagamento ? 'A registar pagamento...' : 'Confirmar pagamento' }}
      </button>
    </div>
  </div>
</div>

    <!-- MODAL CONFIGURACAO -->
    <div
      v-if="mostrarModalConfiguracao && trabalhadorConfiguracao"
      class="modal-fundo"
      @click.self="fecharConfiguracao"
    >
      <div class="modal modal-configuracao">
        <div class="modal-cabecalho">
          <div>
            <span class="etiqueta">CONFIGURAÇÃO DO TRABALHADOR</span>
            <h2>Dados salariais</h2>
            <p>{{ trabalhadorConfiguracao.nome }}</p>
          </div>

          <button class="fechar" @click="fecharConfiguracao">×</button>
        </div>

        <div class="formulario-modal">
          <div class="campo">
            <label>Cargo *</label>
            <input v-model="configuracao.cargo" />
          </div>

          <div class="campo">
            <label>Departamento *</label>
            <select v-model="configuracao.departamento">
              <option>Pedagógico</option>
              <option>Administrativo</option>
              <option>Financeiro</option>
              <option>Apoio</option>
              <option>Direcção</option>
            </select>
          </div>

          <div class="campo">
            <label>Salário base (Kz) *</label>
            <input
              v-model.number="configuracao.salarioBase"
              type="number"
              min="0"
            />
          </div>

          <div class="campo">
            <label>Subsídios (Kz)</label>
            <input
              v-model.number="configuracao.subsidios"
              type="number"
              min="0"
            />
          </div>

          <div class="campo">
            <label>Descontos (Kz)</label>
            <input
              v-model.number="configuracao.descontos"
              type="number"
              min="0"
            />
          </div>

          <div class="campo">
            <label>Data de início *</label>
            <input
              v-model="configuracao.dataInicio"
              type="date"
            />
          </div>

          <div class="campo campo-completo">
            <div class="estado-configuracao">
              <div>
                <strong>Vínculo salarial activo</strong>
                <span>Define se o trabalhador entra em novas folhas salariais.</span>
              </div>

              <label class="interruptor">
                <input
                  v-model="configuracao.activo"
                  type="checkbox"
                />
                <span></span>
              </label>
            </div>
          </div>
        </div>

        <div class="previsao-salarial">
          <span>Salário líquido previsto</span>
          <strong>
            {{
              formatarMoeda(
                Number(configuracao.salarioBase || 0) +
                Number(configuracao.subsidios || 0) -
                Number(configuracao.descontos || 0)
              )
            }}
          </strong>
        </div>

        <div class="modal-accoes">
          <button class="btn-secundario" @click="fecharConfiguracao">
            Cancelar
          </button>

          <button class="btn-principal" @click="guardarConfiguracao">
            Guardar configuração
          </button>
        </div>
      </div>
    </div>

    <!-- MODAL HISTORICO DE FOLHAS -->
    <div
      v-if="mostrarHistoricoFolhas"
      class="modal-fundo"
      @click.self="mostrarHistoricoFolhas = false"
    >
      <div class="modal modal-historico-folhas">
        <div class="modal-cabecalho">
          <div>
            <span class="etiqueta">ARQUIVO FINANCEIRO</span>
            <h2>Histórico de folhas salariais</h2>
            <p>Consulte as folhas anteriormente geradas.</p>
          </div>

          <button
            class="fechar"
            @click="mostrarHistoricoFolhas = false"
          >
            ×
          </button>
        </div>

        <div class="lista-folhas">
          <div
            v-for="folha in folhasOrdenadas"
            :key="folha.id"
            class="folha-item"
          >
            <div class="folha-item-icone">▤</div>

            <div class="folha-item-info">
              <strong>
                {{ meses.find(m => m.valor === folha.periodo.split('-')[1])?.nome }}
                de {{ folha.periodo.split('-')[0] }}
              </strong>

              <span>
                {{ folha.funcionarios.length }} trabalhador(es) ·
                Gerada em {{ formatarData(folha.dataGeracao) }}
              </span>
            </div>

            <button
              class="btn-consultar"
              @click="consultarFolha(folha.periodo)"
            >
              Consultar
            </button>
          </div>

          <div v-if="!folhasOrdenadas.length" class="vazio-pagamentos">
            Ainda não existem folhas salariais geradas.
          </div>
        </div>
      </div>
    </div>

  </div>
</template>

<style scoped>
* {
  box-sizing: border-box;
}

.salarios-page {
  min-height: 100vh;
  padding: 65px 28px 35px;
  background: #f5f7fb;
  color: #172b4d;
  font-family: inherit;
}

button,
input,
select,
textarea {
  font: inherit;
}

button {
  cursor: pointer;
}

/* CABECALHO */

.cabecalho {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 25px;
}

.cabecalho-esquerda {
  display: flex;
  align-items: center;
  gap: 15px;
}

.btn-voltar {
  width: 42px;
  height: 42px;
  border: 1px solid #e1e7f0;
  border-radius: 11px;
  background: white;
  color: #315cbb;
  font-size: 25px;
}

.etiqueta {
  display: block;
  margin-bottom: 5px;
  color: #71809a;
  font-size: 10px;
  font-weight: 800;
  letter-spacing: 1.2px;
}

.cabecalho h1 {
  margin: 0;
  color: #172b4d;
  font-size: 27px;
  font-weight: 750;
}

.cabecalho p {
  margin: 6px 0 0;
  color: #77849a;
  font-size: 13px;
}

.btn-historico {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 12px 17px;
  border: 1px solid #dce4f0;
  border-radius: 9px;
  background: white;
  color: #315cbb;
  font-size: 12px;
  font-weight: 700;
}

/* PERIODO */

.periodo-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 25px;
  padding: 22px;
  margin-bottom: 20px;
  border: 1px solid #e5eaf2;
  border-radius: 14px;
  background: white;
  box-shadow: 0 3px 12px rgba(20, 42, 80, .035);
}

.periodo-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.periodo-icone {
  display: grid;
  place-items: center;
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: #edf3ff;
  color: #315cbb;
  font-size: 24px;
}

.periodo-info span {
  color: #8390a5;
  font-size: 10px;
  font-weight: 800;
  letter-spacing: .7px;
}

.periodo-info h2 {
  margin: 4px 0;
  font-size: 20px;
}

.periodo-info p {
  margin: 0;
  color: #8590a2;
  font-size: 12px;
}

.periodo-controlos {
  display: flex;
  align-items: end;
  gap: 12px;
}

.campo-periodo {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.campo-periodo label {
  color: #65738a;
  font-size: 11px;
  font-weight: 700;
}

.campo-periodo select {
  min-width: 125px;
  height: 40px;
  padding: 0 11px;
  border: 1px solid #e0e6ef;
  border-radius: 8px;
  background: white;
  color: #253a5c;
  outline: none;
}

.btn-gerar,
.btn-principal {
  border: none;
  border-radius: 8px;
  background: #1c3970;
  color: white;
  font-size: 12px;
  font-weight: 700;
  transition: .2s;
}

.btn-gerar {
  height: 40px;
  padding: 0 17px;
}

.btn-gerar:hover,
.btn-principal:hover {
  background: #315cbb;
}

.estado-gerada {
  display: flex;
  align-items: center;
  gap: 7px;
  height: 40px;
  padding: 0 14px;
  border-radius: 8px;
  background: #e9f8ef;
  color: #16824b;
  font-size: 12px;
  font-weight: 700;
}

/* RESUMO */

.resumo {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 22px;
}

.resumo-card {
  min-width: 0;
  padding: 19px;
  border: 1px solid #e7ebf2;
  border-radius: 12px;
  background: white;
  box-shadow: 0 3px 12px rgba(20, 42, 80, .025);
}

.resumo-topo {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.resumo-topo > span {
  color: #71809a;
  font-size: 12px;
  font-weight: 600;
}

.resumo-icone {
  display: grid;
  place-items: center;
  width: 34px;
  height: 34px;
  border-radius: 9px;
  font-size: 17px;
}

.resumo-icone.azul {
  background: #edf3ff;
  color: #315cbb;
}

.resumo-icone.verde {
  background: #e8f8ef;
  color: #15945b;
}

.resumo-icone.laranja {
  background: #fff4e6;
  color: #d88726;
}

.resumo-icone.roxo {
  background: #f2edff;
  color: #8058c9;
}

.resumo-card h2 {
  margin: 17px 0 5px;
  color: #1c3154;
  font-size: 21px;
  font-weight: 800;
}

.resumo-card p {
  margin: 0;
  color: #98a2b2;
  font-size: 11px;
}

/* PAINEIS */

.painel {
  margin-bottom: 22px;
  overflow: hidden;
  border: 1px solid #e6eaf1;
  border-radius: 13px;
  background: white;
  box-shadow: 0 3px 12px rgba(20, 42, 80, .025);
}

.painel-cabecalho {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 20px 21px;
}

.painel-cabecalho h2 {
  margin: 0;
  color: #1b3154;
  font-size: 16px;
  font-weight: 750;
}

.painel-cabecalho p {
  margin: 5px 0 0;
  color: #8b96a8;
  font-size: 11px;
}

.filtros {
  display: flex;
  align-items: center;
  gap: 10px;
}

.pesquisa {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 230px;
  height: 38px;
  padding: 0 11px;
  border: 1px solid #e3e8f0;
  border-radius: 8px;
}

.pesquisa span {
  color: #8593a8;
  font-size: 20px;
}

.pesquisa input {
  width: 100%;
  border: none;
  outline: none;
  color: #344967;
  font-size: 11px;
}

.filtros select {
  height: 38px;
  padding: 0 10px;
  border: 1px solid #e3e8f0;
  border-radius: 8px;
  background: white;
  color: #52637c;
  font-size: 11px;
  outline: none;
}

.contador {
  padding: 8px 12px;
  border-radius: 20px;
  background: #edf3ff;
  color: #315cbb;
  font-size: 11px;
  font-weight: 700;
}

/* TABELAS */

.tabela-responsiva {
  width: 100%;
  overflow-x: auto;
}

table {
  width: 100%;
  border-collapse: collapse;
  white-space: nowrap;
}

thead {
  background: #f8f9fc;
}

th {
  padding: 13px 15px;
  border-top: 1px solid #edf0f5;
  border-bottom: 1px solid #edf0f5;
  color: #8290a5;
  font-size: 9px;
  font-weight: 800;
  text-align: left;
  letter-spacing: .35px;
}

td {
  padding: 14px 15px;
  border-bottom: 1px solid #f0f2f6;
  color: #53647c;
  font-size: 11px;
}

tbody tr:last-child td {
  border-bottom: none;
}

tbody tr:hover {
  background: #fbfcff;
}

.trabalhador-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.avatar {
  display: grid;
  place-items: center;
  flex-shrink: 0;
  width: 34px;
  height: 34px;
  border-radius: 10px;
  background: #edf3ff;
  color: #315cbb;
  font-size: 13px;
  font-weight: 800;
}

.trabalhador-info strong,
.nome-historico strong {
  display: block;
  color: #293e60;
  font-size: 11px;
}

.trabalhador-info small,
.nome-historico small {
  display: block;
  margin-top: 4px;
  color: #929daf;
  font-size: 10px;
}

.valor-verde {
  color: #15945b !important;
  font-weight: 700;
}

.valor-vermelho {
  color: #d65c5c !important;
  font-weight: 700;
}

.valor-destaque {
  color: #203b6d;
  font-weight: 800;
}

.valor-pendente {
  color: #d18b2c;
  font-weight: 750;
}

.estado {
  display: inline-flex;
  align-items: center;
  padding: 6px 9px;
  border-radius: 20px;
  font-size: 9px;
  font-weight: 750;
}

.estado.pago {
  background: #e9f8ef;
  color: #16824b;
}

.estado.parcial {
  background: #fff4e4;
  color: #bd7b21;
}

.estado.pendente {
  background: #fff0ef;
  color: #ce5656;
}

.estado.inactivo {
  background: #eef0f4;
  color: #798496;
}

.acoes {
  display: flex;
  align-items: center;
  gap: 7px;
}

.acoes button {
  display: grid;
  place-items: center;
  width: 29px;
  height: 29px;
  border: 1px solid #e4e9f1;
  border-radius: 7px;
  background: white;
  font-size: 15px;
}

.acao-ver {
  color: #315cbb;
}

.acao-pagar {
  background: #eaf8ef !important;
  color: #15945b;
}

.acao-estado {
  color: #d17b2c;
}

.sem-resultados {
  padding: 30px;
  color: #8995a7;
  text-align: center;
}

/* SEM FOLHA */

.sem-folha {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 55px 20px;
  margin-bottom: 22px;
  border: 1px dashed #d7dfeb;
  border-radius: 13px;
  background: white;
  text-align: center;
}

.sem-folha-icone {
  display: grid;
  place-items: center;
  width: 65px;
  height: 65px;
  margin-bottom: 15px;
  border-radius: 18px;
  background: #edf3ff;
  color: #315cbb;
  font-size: 30px;
}

.sem-folha h2 {
  margin: 0;
  color: #253b5e;
  font-size: 17px;
}

.sem-folha p {
  max-width: 440px;
  margin: 9px 0 20px;
  color: #8793a5;
  font-size: 12px;
  line-height: 1.7;
}

/* CONFIGURACAO */

.config-resumo {
  display: flex;
  gap: 35px;
  padding: 0 21px 18px;
}

.config-resumo div {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.config-resumo span {
  color: #8995a7;
  font-size: 10px;
}

.config-resumo strong {
  color: #263e64;
  font-size: 15px;
}

/* MODAIS */

.modal-fundo {
  position: fixed;
  z-index: 1000;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  overflow-y: auto;
  background: rgba(13, 28, 52, .52);
  backdrop-filter: blur(3px);
}

.modal {
  width: 100%;
  max-width: 650px;
  max-height: 92vh;
  padding: 25px;
  overflow-y: auto;
  border-radius: 15px;
  background: white;
  box-shadow: 0 15px 50px rgba(0, 0, 0, .15);
}

.modal-pagamento,
.modal-configuracao {
  max-width: 600px;
}

.modal-historico-folhas {
  max-width: 650px;
}

.modal-cabecalho {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 15px;
  margin-bottom: 22px;
}

.modal-cabecalho h2 {
  margin: 0;
  color: #1c3154;
  font-size: 20px;
}

.modal-cabecalho p {
  margin: 6px 0 0;
  color: #8793a5;
  font-size: 11px;
}

.fechar {
  display: grid;
  place-items: center;
  width: 33px;
  height: 33px;
  border: none;
  border-radius: 8px;
  background: #f1f3f7;
  color: #66758b;
  font-size: 23px;
}

.detalhe-identidade {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 15px;
  border: 1px solid #edf0f5;
  border-radius: 10px;
}

.avatar-grande {
  width: 45px;
  height: 45px;
  font-size: 18px;
}

.detalhe-identidade > div:nth-child(2) {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 5px;
}

.detalhe-identidade strong {
  color: #2c4265;
  font-size: 12px;
}

.detalhe-identidade span {
  color: #8793a5;
  font-size: 10px;
}

.detalhe-valores {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
  margin: 16px 0;
}

.detalhe-valores > div {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 13px;
  border: 1px solid #edf0f5;
  border-radius: 9px;
}

.detalhe-valores span {
  color: #8793a5;
  font-size: 10px;
}

.detalhe-valores strong {
  color: #263e64;
  font-size: 14px;
}

.detalhe-valores .detalhe-total {
  grid-column: 1 / -1;
  background: #f1f5ff;
  border-color: #e2eaff;
}

.detalhe-total strong {
  color: #315cbb;
  font-size: 19px;
}

.progresso-area {
  padding: 16px;
  border-radius: 10px;
  background: #f8f9fc;
}

.progresso-texto,
.progresso-valores {
  display: flex;
  justify-content: space-between;
  gap: 10px;
}

.progresso-texto {
  margin-bottom: 10px;
  color: #687890;
  font-size: 11px;
}

.progresso-texto strong {
  color: #315cbb;
}

.barra {
  height: 8px;
  overflow: hidden;
  border-radius: 10px;
  background: #e5eaf2;
}

.barra-preenchida {
  height: 100%;
  border-radius: 10px;
  background: #15945b;
  transition: width .3s;
}

.progresso-valores {
  margin-top: 9px;
  color: #8390a3;
  font-size: 10px;
}

.subtitulo-modal {
  margin: 22px 0 12px;
  color: #293e60;
  font-size: 13px;
}

.lista-pagamentos {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.pagamento-item {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding: 12px;
  border: 1px solid #edf0f5;
  border-radius: 8px;
}

.pagamento-item div {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.pagamento-item div strong {
  color: #344968;
  font-size: 11px;
}

.pagamento-item span {
  color: #8995a7;
  font-size: 10px;
}

.vazio-pagamentos {
  padding: 20px;
  border-radius: 9px;
  background: #f8f9fc;
  color: #8793a5;
  font-size: 11px;
  text-align: center;
}

/* FORMULARIOS */

.saldo-pagamento {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
  margin-bottom: 20px;
}

.saldo-pagamento > div {
  display: flex;
  flex-direction: column;
  gap: 7px;
  padding: 13px;
  border: 1px solid #edf0f5;
  border-radius: 9px;
}

.saldo-pagamento span {
  color: #8491a5;
  font-size: 10px;
}

.saldo-pagamento strong {
  color: #2b4163;
  font-size: 13px;
}

.saldo-pagamento .saldo-destaque {
  grid-column: 1 / -1;
  background: #edf3ff;
  border-color: #dce7ff;
}

.saldo-destaque strong {
  color: #315cbb;
  font-size: 19px;
}

.formulario-modal {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.campo {
  display: flex;
  flex-direction: column;
  gap: 7px;
}

.campo label {
  color: #586a84;
  font-size: 11px;
  font-weight: 700;
}

.campo input,
.campo select,
.campo textarea {
  width: 100%;
  min-height: 41px;
  padding: 10px 11px;
  border: 1px solid #e1e7ef;
  border-radius: 8px;
  background: white;
  color: #344967;
  font-size: 11px;
  outline: none;
  transition: .2s;
}

.campo input:focus,
.campo select:focus,
.campo textarea:focus {
  border-color: #7193dc;
  box-shadow: 0 0 0 3px rgba(49, 92, 187, .08);
}

.campo textarea {
  resize: vertical;
}

.campo-completo {
  grid-column: 1 / -1;
}

.btn-pagar-total {
  align-self: flex-start;
  padding: 6px 0;
  border: none;
  background: transparent;
  color: #315cbb;
  font-size: 10px;
  font-weight: 750;
}

.estado-configuracao {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 15px;
  padding: 13px;
  border: 1px solid #e9edf4;
  border-radius: 9px;
}

.estado-configuracao div {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.estado-configuracao strong {
  color: #344968;
  font-size: 11px;
}

.estado-configuracao span {
  color: #8995a7;
  font-size: 10px;
}

.interruptor {
  position: relative;
  display: inline-block;
  width: 42px;
  height: 23px;
  flex-shrink: 0;
}

.interruptor input {
  width: 0;
  height: 0;
  opacity: 0;
}

.interruptor span {
  position: absolute;
  inset: 0;
  border-radius: 20px;
  background: #cbd2dd;
  cursor: pointer;
  transition: .2s;
}

.interruptor span::before {
  position: absolute;
  bottom: 3px;
  left: 3px;
  width: 17px;
  height: 17px;
  border-radius: 50%;
  background: white;
  content: '';
  transition: .2s;
}

.interruptor input:checked + span {
  background: #15945b;
}

.interruptor input:checked + span::before {
  transform: translateX(19px);
}

.previsao-salarial {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 15px;
  margin-top: 18px;
  padding: 15px;
  border-radius: 9px;
  background: #edf3ff;
}

.previsao-salarial span {
  color: #65799c;
  font-size: 11px;
  font-weight: 650;
}

.previsao-salarial strong {
  color: #315cbb;
  font-size: 18px;
}

/* MODAL DE FOLHAS */

.lista-folhas {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.folha-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 13px;
  border: 1px solid #e9edf4;
  border-radius: 10px;
}

.folha-item-icone {
  display: grid;
  place-items: center;
  width: 39px;
  height: 39px;
  border-radius: 9px;
  background: #edf3ff;
  color: #315cbb;
  font-size: 19px;
}

.folha-item-info {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 5px;
}

.folha-item-info strong {
  color: #2c4265;
  font-size: 12px;
}

.folha-item-info span {
  color: #8995a7;
  font-size: 10px;
}

.btn-consultar {
  padding: 8px 12px;
  border: 1px solid #dce6fa;
  border-radius: 7px;
  background: #f2f6ff;
  color: #315cbb;
  font-size: 10px;
  font-weight: 700;
}

/* ACCOES DOS MODAIS */

.modal-accoes {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 23px;
}

.btn-secundario,
.btn-principal {
  min-height: 39px;
  padding: 0 16px;
}

.btn-secundario {
  border: 1px solid #e0e6ef;
  border-radius: 8px;
  background: white;
  color: #64738a;
  font-size: 11px;
  font-weight: 700;
}

/* NOTIFICACAO */

.notificacao {
  position: fixed;
  z-index: 2000;
  top: 22px;
  right: 25px;
  display: flex;
  align-items: center;
  gap: 10px;
  max-width: 390px;
  padding: 14px 18px;
  border: 1px solid #d4efdf;
  border-radius: 10px;
  background: white;
  color: #287b4b;
  box-shadow: 0 8px 30px rgba(20, 42, 80, .13);
  font-size: 12px;
  font-weight: 600;
}

.notificacao.erro {
  border-color: #f3d5d5;
  color: #bd4545;
}

.notificacao-icone {
  display: grid;
  place-items: center;
  width: 23px;
  height: 23px;
  border-radius: 50%;
  background: #e8f8ef;
  font-weight: 800;
}

.notificacao.erro .notificacao-icone {
  background: #fff0ef;
}

.notificacao-enter-active,
.notificacao-leave-active {
  transition: .25s ease;
}

.notificacao-enter-from,
.notificacao-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

/* RESPONSIVIDADE */

@media (max-width: 1100px) {
  .resumo {
    grid-template-columns: repeat(2, 1fr);
  }

  .periodo-card {
    align-items: flex-start;
    flex-direction: column;
  }

  .periodo-controlos {
    width: 100%;
  }
}

@media (max-width: 700px) {
  .salarios-page {
    padding: 65px 14px 25px;
  }

  .cabecalho {
    align-items: flex-start;
    flex-direction: column;
  }

  .btn-historico {
    align-self: flex-end;
  }

  .cabecalho h1 {
    font-size: 23px;
  }

  .periodo-controlos {
    align-items: stretch;
    flex-wrap: wrap;
  }

  .campo-periodo {
    flex: 1;
    min-width: 110px;
  }

  .campo-periodo select {
    width: 100%;
  }

  .btn-gerar,
  .estado-gerada {
    flex: 1;
    justify-content: center;
    align-self: end;
  }

  .resumo {
    grid-template-columns: 1fr 1fr;
    gap: 10px;
  }

  .resumo-card {
    padding: 14px;
  }

  .resumo-card h2 {
    font-size: 16px;
  }

  .painel-cabecalho {
    align-items: flex-start;
    flex-direction: column;
  }

  .filtros {
    width: 100%;
    flex-wrap: wrap;
  }

  .pesquisa {
    flex: 1;
    min-width: 150px;
  }

  .filtros select {
    flex: 1;
  }

  .config-resumo {
    flex-direction: column;
    gap: 12px;
  }

  .modal {
    padding: 18px;
  }

  .formulario-modal {
    grid-template-columns: 1fr;
  }

  .campo-completo {
    grid-column: auto;
  }

  .detalhe-valores {
    grid-template-columns: 1fr 1fr;
  }

  .modal-accoes {
    flex-direction: column-reverse;
  }

  .modal-accoes button {
    width: 100%;
  }

  .folha-item {
    align-items: flex-start;
    flex-wrap: wrap;
  }

  .btn-consultar {
    margin-left: 51px;
  }
}

@media (max-width: 400px) {
  .resumo {
    grid-template-columns: 1fr;
  }

  .saldo-pagamento {
    grid-template-columns: 1fr;
  }

  .saldo-pagamento .saldo-destaque {
    grid-column: auto;
  }

  .progresso-valores {
    flex-direction: column;
  }
}

.btn-principal:disabled,
.btn-secundario:disabled,
.fechar:disabled {
  opacity: .6;
  cursor: not-allowed;
}
</style>
