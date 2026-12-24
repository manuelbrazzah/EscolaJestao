
<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useTrabalhadoresStore } from '../../stores/trabalhadores'
import { useFinanceiroStore } from '../../stores/financeiro'

const router = useRouter()

const trabalhadoresStore = useTrabalhadoresStore()
const financeiroStore = useFinanceiroStore()

const categorias = [
  'Salários',
  'Subsídios e horas extras',
  'Electricidade',
  'Água',
  'Internet e comunicação',
  'Produtos de limpeza',
  'Material de escritório',
  'Manutenção',
  'Equipamentos',
  'Eventos escolares',
  'Transporte',
  'Alimentação',
  'Livros e manuais',
  'Material desportivo',
  'Impressão e fotocópias',
  'Outras despesas'
]

const tiposAssociacao = [
  { valor: 'trabalhador', nome: 'Trabalhador', icone: '👨‍💼' },
  { valor: 'fornecedor', nome: 'Fornecedor', icone: '🏢' },
  { valor: 'servico', nome: 'Serviço', icone: '⚡' },
  { valor: 'evento', nome: 'Evento', icone: '🎓' },
  { valor: 'equipamento', nome: 'Equipamento', icone: '💻' },
  { valor: 'grupo', nome: 'Grupo de trabalhadores', icone: '👥' },
  { valor: 'outra', nome: 'Outra finalidade', icone: '📌' }
]

const metodosPagamento = [
  'Dinheiro',
  'Transferência bancária',
  'Multicaixa',
  'TPA',
  'Depósito bancário',
  'Outro'
]

const formularioInicial = () => ({
  categoria: '',
  descricao: '',
  valor: '',
  data: new Date().toISOString().slice(0, 10),
  metodo: 'Dinheiro',
  referencia: '',
  contaFinanceiraId: '',
  tipoAssociacao: '',
  trabalhadorId: '',
  trabalhadoresIds: [],
  valoresPorTrabalhador: {},
  fornecedorNome: '',
  servico: '',
  evento: '',
  equipamento: '',
  outraFinalidade: '',
  observacoes: ''
})

const novaSaida = ref(formularioInicial())

const pesquisaTrabalhador = ref('')
const pesquisaHistorico = ref('')
const filtroCategoria = ref('')

const erro = ref('')
const notificacao = ref('')
const carregando = ref(false)

const trabalhadoresDisponiveis = computed(() =>
  (trabalhadoresStore.trabalhadores || [])
    .filter(t => String(t.estado || '').toUpperCase() !== 'INACTIVO')
    .map(t => ({
      id: Number(t.id),
      nome: t.nomeCompleto,
      numero: t.numeroFuncionario,
      funcao: t.cargo || t.departamento || 'Trabalhador'
    }))
)

const contasDisponiveis = computed(() =>
  (financeiroStore.contasFinanceiras || [])
    .filter(conta =>
      String(conta.estado || '').toUpperCase() === 'ACTIVA'
    )
)

const registos = computed(() => financeiroStore.saidas)

const totalSaidas = computed(() => financeiroStore.totalSaidas)

const totalSalarios = computed(() => financeiroStore.totalSalarios)

const quantidadeSaidas = computed(() => financeiroStore.quantidadeSaidas)

const trabalhadoresFiltrados = computed(() => {
  const termo = pesquisaTrabalhador.value.trim().toLowerCase()

  return trabalhadoresDisponiveis.value.filter(t =>
    `${t.nome} ${t.funcao} ${t.numero || ''}`.toLowerCase().includes(termo)
  )
})

const trabalhadoresSelecionados = computed(() => {
  let ids = []

  if (novaSaida.value.tipoAssociacao === 'trabalhador') {
    ids = novaSaida.value.trabalhadorId
      ? [Number(novaSaida.value.trabalhadorId)]
      : []
  } else if (novaSaida.value.tipoAssociacao === 'grupo') {
    ids = novaSaida.value.trabalhadoresIds.map(Number)
  }

  return trabalhadoresDisponiveis.value.filter(t => ids.includes(t.id))
})

const totalValoresIndividuais = computed(() =>
  trabalhadoresSelecionados.value.reduce((total, trabalhador) =>
    total + Number(
      novaSaida.value.valoresPorTrabalhador[trabalhador.id] || 0
    ), 0
  )
)

const diferencaValores = computed(() =>
  Number(novaSaida.value.valor || 0) - totalValoresIndividuais.value
)

const valoresIndividuaisValidos = computed(() => {
  if (!['trabalhador', 'grupo'].includes(novaSaida.value.tipoAssociacao)) {
    return true
  }

  if (!trabalhadoresSelecionados.value.length) return false

  const todosPreenchidos = trabalhadoresSelecionados.value.every(t =>
    Number(novaSaida.value.valoresPorTrabalhador[t.id] || 0) > 0
  )

  return todosPreenchidos && Math.abs(diferencaValores.value) < 0.01
})

const registosFiltrados = computed(() => {
  const termo = pesquisaHistorico.value.trim().toLowerCase()

  return registos.value.filter(item => {
    const texto = [
      item.descricao,
      item.categoria,
      item.associacao,
      item.referencia,
      item.periodo
    ].filter(Boolean).join(' ').toLowerCase()

    const correspondePesquisa = texto.includes(termo)

    const correspondeCategoria =
      !filtroCategoria.value ||
      item.categoria === filtroCategoria.value

    return correspondePesquisa && correspondeCategoria
  })
})

const formatarValor = valor => {
  return new Intl.NumberFormat('pt-AO', {
    style: 'currency',
    currency: 'AOA',
    maximumFractionDigits: 2
  }).format(Number(valor || 0))
}

const formatarData = data => {
  if (!data) return '—'

  const [ano, mes, dia] = String(data).split('-')

  if (!ano || !mes || !dia) return data

  return `${dia}/${mes}/${ano}`
}

function mostrarNotificacao(mensagem, tipo = 'sucesso') {
  notificacao.value = { mensagem, tipo }

  setTimeout(() => {
    notificacao.value = ''
  }, 3500)
}

function obterAssociacao() {
  const dados = novaSaida.value

  if (dados.tipoAssociacao === 'trabalhador') {
    return trabalhadoresSelecionados.value[0]?.nome || ''
  }

  if (dados.tipoAssociacao === 'grupo') {
    return trabalhadoresSelecionados.value
      .map(t => t.nome)
      .join(', ')
  }

  if (dados.tipoAssociacao === 'fornecedor') {
    return dados.fornecedorNome.trim()
  }

  if (dados.tipoAssociacao === 'servico') {
    return dados.servico.trim()
  }

  if (dados.tipoAssociacao === 'evento') {
    return dados.evento.trim()
  }

  if (dados.tipoAssociacao === 'equipamento') {
    return dados.equipamento.trim()
  }

  if (dados.tipoAssociacao === 'outra') {
    return dados.outraFinalidade.trim()
  }

  return ''
}

function validarAssociacao() {
  const dados = novaSaida.value

  if (!dados.tipoAssociacao) {
    return 'Seleccione o tipo de associação.'
  }

  if (dados.tipoAssociacao === 'trabalhador' && !dados.trabalhadorId) {
    return 'Seleccione o trabalhador.'
  }

  if (
    dados.tipoAssociacao === 'grupo' &&
    !dados.trabalhadoresIds.length
  ) {
    return 'Seleccione pelo menos um trabalhador.'
  }

  if (
    ['trabalhador', 'grupo'].includes(dados.tipoAssociacao) &&
    !valoresIndividuaisValidos.value
  ) {
    return 'A soma dos valores individuais deve corresponder ao total da saída.'
  }

  if (
    dados.tipoAssociacao === 'fornecedor' &&
    !dados.fornecedorNome.trim()
  ) {
    return 'Identifique o fornecedor.'
  }

  if (dados.tipoAssociacao === 'servico' && !dados.servico.trim()) {
    return 'Identifique o serviço.'
  }

  if (dados.tipoAssociacao === 'evento' && !dados.evento.trim()) {
    return 'Identifique o evento.'
  }

  if (
    dados.tipoAssociacao === 'equipamento' &&
    !dados.equipamento.trim()
  ) {
    return 'Identifique o equipamento.'
  }

  if (
    dados.tipoAssociacao === 'outra' &&
    !dados.outraFinalidade.trim()
  ) {
    return 'Descreva a finalidade da despesa.'
  }

  return ''
}

function mudarTipoAssociacao(tipo) {
  novaSaida.value.tipoAssociacao = tipo
  novaSaida.value.trabalhadorId = ''
  novaSaida.value.trabalhadoresIds = []
  novaSaida.value.valoresPorTrabalhador = {}
  novaSaida.value.fornecedorNome = ''
  novaSaida.value.servico = ''
  novaSaida.value.evento = ''
  novaSaida.value.equipamento = ''
  novaSaida.value.outraFinalidade = ''

  pesquisaTrabalhador.value = ''
  erro.value = ''
}

function selecionarTrabalhadorIndividual() {
  const id = Number(novaSaida.value.trabalhadorId)

  novaSaida.value.valoresPorTrabalhador = id
    ? {
        [id]: novaSaida.value.valor || ''
      }
    : {}
}

function sincronizarValorTrabalhador() {
  if (novaSaida.value.tipoAssociacao !== 'trabalhador') return

  const id = Number(novaSaida.value.trabalhadorId)
  if (!id) return

  novaSaida.value.valoresPorTrabalhador[id] = novaSaida.value.valor
}

function alternarTrabalhador(id) {
  const numeroId = Number(id)
  const ids = novaSaida.value.trabalhadoresIds

  if (ids.map(Number).includes(numeroId)) {
    novaSaida.value.trabalhadoresIds = ids.filter(
      item => Number(item) !== numeroId
    )

    const valores = { ...novaSaida.value.valoresPorTrabalhador }
    delete valores[numeroId]
    novaSaida.value.valoresPorTrabalhador = valores
  } else {
    novaSaida.value.trabalhadoresIds.push(numeroId)

    novaSaida.value.valoresPorTrabalhador[numeroId] = ''
  }
}

function limparFormulario() {
  novaSaida.value = formularioInicial()
  pesquisaTrabalhador.value = ''
  erro.value = ''
}

async function registarSaida() {
  if (carregando.value) return

  erro.value = ''

  const dados = novaSaida.value
  const valor = Number(dados.valor)

  if (
    !dados.categoria ||
    !dados.descricao.trim() ||
    !dados.valor ||
    !dados.data ||
    !dados.metodo ||
    !dados.contaFinanceiraId
  ) {
    erro.value = 'Preencha todos os campos obrigatórios, incluindo a conta financeira.'
    return
  }

  if (!Number.isFinite(valor) || valor <= 0) {
    erro.value = 'O valor deve ser superior a zero.'
    return
  }

  const erroAssociacao = validarAssociacao()

  if (erroAssociacao) {
    erro.value = erroAssociacao
    return
  }

  const associacao = obterAssociacao()

  if (!associacao) {
    erro.value = 'Não foi possível identificar a finalidade.'
    return
  }

  const valoresIndividuais = trabalhadoresSelecionados.value.map(t => ({
    trabalhadorId: t.id,
    nome: t.nome,
    valor: Number(dados.valoresPorTrabalhador[t.id] || 0)
  }))

  const trabalhadorIds = trabalhadoresSelecionados.value.map(t => t.id)

  const movimento = {
    tipo: 'SAIDA',
    origem: 'manual',
    categoria: dados.categoria,
    descricao: dados.descricao.trim(),
    valor,
    data: dados.data,
    metodo: dados.metodo,
    metodoPagamento: dados.metodo,
    referencia: dados.referencia.trim(),
    contaFinanceiraId: Number(dados.contaFinanceiraId),
    tipoAssociacao: dados.tipoAssociacao,
    associacao,
    trabalhadorId:
      dados.tipoAssociacao === 'trabalhador'
        ? Number(dados.trabalhadorId)
        : null,
    trabalhadorIds,
    valoresIndividuais,
    fornecedorNome:
      dados.tipoAssociacao === 'fornecedor'
        ? dados.fornecedorNome.trim()
        : null,
    observacoes: dados.observacoes.trim()
  }

  carregando.value = true

  try {
    const resultado = await financeiroStore.registarSaida(movimento)

    if (!resultado?.sucesso) {
      erro.value = resultado?.mensagem || 'Não foi possível registar a saída.'
      return
    }

    limparFormulario()

    mostrarNotificacao(
      resultado.mensagem || 'Saída registada com sucesso!'
    )
  } catch (e) {
    console.error('Erro ao registar saída:', e)

    erro.value = e.response?.data?.mensagem ||
      e.response?.data?.message ||
      'Ocorreu um erro ao registar a saída.'
  } finally {
    carregando.value = false
  }
}

function origemRegisto(item) {
  return item.origem === 'gestao-salarial'
    ? 'Gestão Salarial'
    : 'Registo manual'
}

async function eliminarSaida(id) {
  try {
    const resultado = await financeiroStore.eliminarSaida(id)

    mostrarNotificacao(
      resultado.mensagem,
      resultado.sucesso ? 'sucesso' : 'erro'
    )
  } catch (e) {
    console.error('Erro ao eliminar saída:', e)

    mostrarNotificacao(
      'Não foi possível eliminar a saída.',
      'erro'
    )
  }
}

onMounted(async () => {
  try {
    await Promise.all([
      trabalhadoresStore.carregarTrabalhadores(),
      financeiroStore.carregarContasFinanceiras(),
      financeiroStore.carregarMovimentos()
    ])
  } catch (e) {
    console.error('Erro ao carregar dados financeiros:', e)

    mostrarNotificacao(
      'Não foi possível carregar todos os dados da página.',
      'erro'
    )
  }
})
</script>

<template>
  <div class="min-h-screen bg-slate-50 px-4 pb-10 pt-16 text-slate-800 md:px-8">

    <header class="mb-7 flex flex-col justify-between gap-5 sm:flex-row sm:items-center">
      <div>
        <button
          @click="router.push('/pagamentos')"
          class="mb-3 text-sm font-semibold text-slate-500 transition hover:text-blue-700"
        >
          ← Voltar ao financeiro
        </button>

        <h1 class="text-2xl font-extrabold tracking-tight text-slate-800">
          Registo de saídas
        </h1>

        <p class="mt-1 text-sm text-slate-500">
          Gestão de despesas e identificação do destino do dinheiro.
        </p>
      </div>

      <div class="grid h-14 w-14 place-items-center rounded-2xl bg-orange-100 text-2xl text-orange-600">
        ↙
      </div>
    </header>

    <!-- RESUMO -->
    <section class="mb-6 grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-4">

      <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
        <p class="text-xs font-semibold text-slate-500">Total de despesas</p>
        <h2 class="mt-3 text-2xl font-extrabold text-slate-800">
          {{ formatarValor(totalSaidas) }}
        </h2>
        <p class="mt-2 text-xs text-slate-400">Todas as saídas registadas</p>
      </div>

      <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
        <p class="text-xs font-semibold text-slate-500">Pagamentos salariais</p>
        <h2 class="mt-3 text-2xl font-extrabold text-emerald-600">
          {{ formatarValor(totalSalarios) }}
        </h2>
        <p class="mt-2 text-xs text-slate-400">Vindos da Gestão Salarial</p>
      </div>

      <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
        <p class="text-xs font-semibold text-slate-500">Quantidade de saídas</p>
        <h2 class="mt-3 text-2xl font-extrabold text-slate-800">
          {{ quantidadeSaidas }}
        </h2>
        <p class="mt-2 text-xs text-slate-400">Movimentos financeiros</p>
      </div>

      <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
        <p class="text-xs font-semibold text-slate-500">Associações obrigatórias</p>
        <h2 class="mt-3 text-2xl font-extrabold text-blue-700">100%</h2>
        <p class="mt-2 text-xs text-slate-400">Finalidades identificadas</p>
      </div>

    </section>

    <!-- NOTIFICAÇÃO -->
    <div
      v-if="notificacao"
      class="mb-5 rounded-xl border px-4 py-3 text-sm font-semibold"
      :class="notificacao.tipo === 'erro'
        ? 'border-red-200 bg-red-50 text-red-700'
        : 'border-emerald-200 bg-emerald-50 text-emerald-700'"
    >
      {{ notificacao.tipo === 'erro' ? '⚠' : '✓' }}
      {{ notificacao.mensagem }}
    </div>

    <!-- HISTÓRICO -->
    <section class="mb-6 overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm">

      <div class="flex flex-col justify-between gap-4 border-b border-slate-100 p-5 lg:flex-row lg:items-center">
        <div>
          <h2 class="font-bold text-slate-800">Histórico de saídas</h2>
          <p class="mt-1 text-xs text-slate-400">
            Inclui despesas manuais e pagamentos salariais.
          </p>
        </div>

        <div class="flex flex-col gap-3 sm:flex-row">
          <input
            v-model="pesquisaHistorico"
            placeholder="Pesquisar saída..."
            class="rounded-lg border border-slate-200 px-3 py-2 text-sm outline-none focus:border-blue-500"
          />

          <select
            v-model="filtroCategoria"
            class="rounded-lg border border-slate-200 px-3 py-2 text-sm outline-none focus:border-blue-500"
          >
            <option value="">Todas as categorias</option>
            <option v-for="categoria in categorias" :key="categoria" :value="categoria">
              {{ categoria }}
            </option>
          </select>
        </div>
      </div>

      <div class="overflow-x-auto">
        <table class="w-full min-w-[850px] text-left text-sm">
          <thead class="bg-slate-50 text-xs uppercase text-slate-500">
            <tr>
              <th class="px-5 py-4">Descrição</th>
              <th class="px-5 py-4">Categoria</th>
              <th class="px-5 py-4">Associação</th>
              <th class="px-5 py-4">Origem</th>
              <th class="px-5 py-4">Data</th>
              <th class="px-5 py-4">Valor</th>
            </tr>
          </thead>

          <tbody class="divide-y divide-slate-100">
            <tr
              v-for="item in registosFiltrados"
              :key="item.id"
              class="hover:bg-slate-50"
            >
              <td class="px-5 py-4 font-semibold text-slate-700">
                {{ item.descricao }}
                <p v-if="item.referencia" class="mt-1 text-xs font-normal text-slate-400">
                  Ref.: {{ item.referencia }}
                </p>
                <p
                  v-if="item.valoresIndividuais?.length"
                  class="mt-1 text-xs font-normal text-slate-400"
                >
                  {{ item.valoresIndividuais.length }} trabalhador(es) associado(s)
                </p>
              </td>

              <td class="px-5 py-4">
                <span class="rounded-full bg-slate-100 px-3 py-1 text-xs font-semibold text-slate-600">
                  {{ item.categoria }}
                </span>
              </td>

              <td class="px-5 py-4 text-slate-600">
                {{ item.associacao }}
              </td>

              <td class="px-5 py-4">
                <span
                  :class="item.origem === 'gestao-salarial'
                    ? 'bg-emerald-50 text-emerald-700'
                    : 'bg-blue-50 text-blue-700'"
                  class="rounded-full px-3 py-1 text-xs font-semibold"
                >
                  {{ origemRegisto(item) }}
                </span>
              </td>

              <td class="px-5 py-4 text-slate-500">
                {{ formatarData(item.data) }}
              </td>

              <td class="px-5 py-4 font-bold text-slate-800">
                {{ formatarValor(item.valor) }}
              </td>
            </tr>

            <tr v-if="!registosFiltrados.length">
              <td colspan="6" class="px-5 py-12 text-center text-sm text-slate-400">
                Nenhuma saída encontrada.
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>

    <!-- FORMULÁRIO -->
    <div class="grid grid-cols-1 items-start gap-6 xl:grid-cols-[minmax(0,1fr)_300px]">

      <section class="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm md:p-7">

        <div class="mb-7 flex items-center justify-between">
          <div>
            <h2 class="text-lg font-extrabold text-slate-800">Nova saída</h2>
            <p class="mt-1 text-xs text-slate-400">
              Registe uma despesa e identifique o seu destino.
            </p>
          </div>

          <span class="rounded-lg bg-orange-50 px-3 py-2 text-xs font-bold text-orange-600">
            SAÍDA
          </span>
        </div>

        <form @submit.prevent="registarSaida" class="space-y-6">

          <!-- DADOS DA DESPESA -->
          <div>
            <h3 class="mb-4 text-sm font-bold text-slate-700">
              01. Dados da despesa
            </h3>

            <div class="grid grid-cols-1 gap-4 md:grid-cols-2">

              <div class="md:col-span-2">
                <label class="mb-2 block text-xs font-bold text-slate-600">
                  Categoria *
                </label>

                <select
                  v-model="novaSaida.categoria"
                  required
                  class="w-full rounded-lg border border-slate-200 px-3 py-3 text-sm outline-none focus:border-blue-500"
                >
                  <option value="">Seleccione a categoria</option>
                  <option v-for="categoria in categorias" :key="categoria" :value="categoria">
                    {{ categoria }}
                  </option>
                </select>
              </div>

              <div class="md:col-span-2">
                <label class="mb-2 block text-xs font-bold text-slate-600">
                  Descrição *
                </label>

                <input
                  v-model="novaSaida.descricao"
                  required
                  placeholder="Descreva a despesa..."
                  class="w-full rounded-lg border border-slate-200 px-3 py-3 text-sm outline-none focus:border-blue-500"
                />
              </div>

              <div>
                <label class="mb-2 block text-xs font-bold text-slate-600">
                  Valor total (Kz) *
                </label>

                <input
                  v-model="novaSaida.valor"
                  type="number"
                  min="0.01"
                  step="0.01"
                  required
                  placeholder="0"
                  @input="sincronizarValorTrabalhador"
                  class="w-full rounded-lg border border-slate-200 px-3 py-3 text-sm outline-none focus:border-blue-500"
                />
              </div>

              <div>
                <label class="mb-2 block text-xs font-bold text-slate-600">
                  Data *
                </label>

                <input
                  v-model="novaSaida.data"
                  type="date"
                  required
                  class="w-full rounded-lg border border-slate-200 px-3 py-3 text-sm outline-none focus:border-blue-500"
                />
              </div>

              <div>
                <label class="mb-2 block text-xs font-bold text-slate-600">
                  Método de pagamento *
                </label>

                <select
                  v-model="novaSaida.metodo"
                  required
                  class="w-full rounded-lg border border-slate-200 px-3 py-3 text-sm outline-none focus:border-blue-500"
                >
                  <option v-for="metodo in metodosPagamento" :key="metodo" :value="metodo">
                    {{ metodo }}
                  </option>
                </select>
              </div>

              <div>
                <label class="mb-2 block text-xs font-bold text-slate-600">
                  Conta financeira de origem *
                </label>

                <select
                  v-model="novaSaida.contaFinanceiraId"
                  required
                  class="w-full rounded-lg border border-slate-200 px-3 py-3 text-sm outline-none focus:border-blue-500"
                >
                  <option value="">Seleccione a conta</option>

                  <option
                    v-for="conta in contasDisponiveis"
                    :key="conta.id"
                    :value="conta.id"
                  >
                    {{ conta.nome }}
                  </option>
                </select>

                <p class="mt-1 text-xs text-slate-400">
                  Indique de qual conta da escola sairá o dinheiro.
                </p>
              </div>

              <div>
                <label class="mb-2 block text-xs font-bold text-slate-600">
                  Referência
                </label>

                <input
                  v-model="novaSaida.referencia"
                  placeholder="Comprovativo..."
                  class="w-full rounded-lg border border-slate-200 px-3 py-3 text-sm outline-none focus:border-blue-500"
                />
              </div>

            </div>
          </div>

          <!-- ASSOCIAÇÃO -->
          <div class="border-t border-slate-100 pt-6">

            <h3 class="mb-2 text-sm font-bold text-slate-700">
              02. Associação obrigatória
            </h3>

            <p class="mb-4 text-xs text-slate-400">
              Identifique quem recebeu ou a finalidade da despesa.
            </p>

            <div class="grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-4">

              <button
                v-for="tipo in tiposAssociacao"
                :key="tipo.valor"
                type="button"
                @click="mudarTipoAssociacao(tipo.valor)"
                :class="novaSaida.tipoAssociacao === tipo.valor
                  ? 'border-orange-400 bg-orange-50 text-orange-700'
                  : 'border-slate-200 bg-white text-slate-600 hover:border-slate-300'"
                class="flex min-h-24 flex-col items-center justify-center gap-2 rounded-xl border p-3 transition"
              >
                <span class="text-2xl">{{ tipo.icone }}</span>
                <span class="text-xs font-bold">{{ tipo.nome }}</span>
              </button>

            </div>

            <!-- TRABALHADOR INDIVIDUAL -->
            <div
              v-if="novaSaida.tipoAssociacao === 'trabalhador'"
              class="mt-5 rounded-xl border border-slate-200 bg-slate-50 p-4"
            >
              <label class="mb-2 block text-xs font-bold text-slate-600">
                Seleccionar trabalhador *
              </label>

              <select
                v-model="novaSaida.trabalhadorId"
                @change="selecionarTrabalhadorIndividual"
                class="w-full rounded-lg border border-slate-200 bg-white px-3 py-3 text-sm outline-none focus:border-blue-500"
              >
                <option value="">Seleccione o trabalhador</option>
                <option
                  v-for="t in trabalhadoresDisponiveis"
                  :key="t.id"
                  :value="t.id"
                >
                  {{ t.nome }} — {{ t.funcao }}
                </option>
              </select>
            </div>

            <!-- GRUPO DE TRABALHADORES -->
            <div
              v-if="novaSaida.tipoAssociacao === 'grupo'"
              class="mt-5 rounded-xl border border-slate-200 bg-slate-50 p-4"
            >
              <h3 class="mb-2 text-sm font-bold text-slate-700">
                Seleccionar trabalhadores
              </h3>

              <input
                v-model="pesquisaTrabalhador"
                placeholder="Pesquisar por nome, número ou função..."
                class="mb-3 w-full rounded-lg border border-slate-200 bg-white px-3 py-3 text-sm outline-none focus:border-blue-500"
              />

              <p class="mb-3 text-xs font-semibold text-orange-700">
                {{ novaSaida.trabalhadoresIds.length }} seleccionado(s)
              </p>

              <div class="max-h-56 space-y-2 overflow-y-auto">
                <button
                  v-for="t in trabalhadoresFiltrados"
                  :key="t.id"
                  type="button"
                  @click="alternarTrabalhador(t.id)"
                  class="flex w-full items-center justify-between rounded-lg border bg-white p-3 text-left"
                  :class="novaSaida.trabalhadoresIds.includes(t.id)
                    ? 'border-orange-400 bg-orange-50'
                    : 'border-slate-200'"
                >
                  <span>
                    <strong class="block text-xs">{{ t.nome }}</strong>
                    <small class="text-slate-400">{{ t.funcao }}</small>
                  </span>

                  <span class="font-bold text-orange-600">
                    {{ novaSaida.trabalhadoresIds.includes(t.id) ? '✓' : '+' }}
                  </span>
                </button>

                <p
                  v-if="!trabalhadoresFiltrados.length"
                  class="py-4 text-center text-xs text-slate-400"
                >
                  Nenhum trabalhador encontrado.
                </p>
              </div>
            </div>

            <!-- FORNECEDOR -->
            <div
              v-if="novaSaida.tipoAssociacao === 'fornecedor'"
              class="mt-5 rounded-xl border border-slate-200 bg-slate-50 p-4"
            >
              <label class="mb-2 block text-xs font-bold text-slate-600">
                Nome do fornecedor *
              </label>

              <input
                v-model="novaSaida.fornecedorNome"
                placeholder="Identifique o fornecedor..."
                class="w-full rounded-lg border border-slate-200 bg-white px-3 py-3 text-sm outline-none focus:border-blue-500"
              />

              <p class="mt-2 text-xs text-slate-400">
                A ligação ao cadastro central de fornecedores será feita quando criarmos esse módulo.
              </p>
            </div>

            <!-- SERVIÇO -->
            <div
              v-if="novaSaida.tipoAssociacao === 'servico'"
              class="mt-5 rounded-xl border border-slate-200 bg-slate-50 p-4"
            >
              <label class="mb-2 block text-xs font-bold text-slate-600">
                Serviço *
              </label>

              <select
                v-model="novaSaida.servico"
                class="w-full rounded-lg border border-slate-200 bg-white px-3 py-3 text-sm outline-none focus:border-blue-500"
              >
                <option value="">Seleccione o serviço</option>
                <option>Electricidade</option>
                <option>Abastecimento de água</option>
                <option>Internet</option>
                <option>Telefone</option>
                <option>Transporte escolar</option>
                <option>Recolha de resíduos</option>
                <option>Outro serviço identificado</option>
              </select>
            </div>

            <!-- EVENTO -->
            <div
              v-if="novaSaida.tipoAssociacao === 'evento'"
              class="mt-5 rounded-xl border border-slate-200 bg-slate-50 p-4"
            >
              <label class="mb-2 block text-xs font-bold text-slate-600">
                Nome do evento *
              </label>

              <input
                v-model="novaSaida.evento"
                placeholder="Identifique o evento..."
                class="w-full rounded-lg border border-slate-200 bg-white px-3 py-3 text-sm outline-none focus:border-blue-500"
              />
            </div>

            <!-- EQUIPAMENTO -->
            <div
              v-if="novaSaida.tipoAssociacao === 'equipamento'"
              class="mt-5 rounded-xl border border-slate-200 bg-slate-50 p-4"
            >
              <label class="mb-2 block text-xs font-bold text-slate-600">
                Equipamento ou finalidade *
              </label>

              <input
                v-model="novaSaida.equipamento"
                placeholder="Identifique o equipamento..."
                class="w-full rounded-lg border border-slate-200 bg-white px-3 py-3 text-sm outline-none focus:border-blue-500"
              />
            </div>

            <!-- OUTRA FINALIDADE -->
            <div
              v-if="novaSaida.tipoAssociacao === 'outra'"
              class="mt-5 rounded-xl border border-slate-200 bg-slate-50 p-4"
            >
              <label class="mb-2 block text-xs font-bold text-slate-600">
                Identificação da finalidade *
              </label>

              <input
                v-model="novaSaida.outraFinalidade"
                placeholder="Descreva a finalidade..."
                class="w-full rounded-lg border border-slate-200 bg-white px-3 py-3 text-sm outline-none focus:border-blue-500"
              />
            </div>

            <!-- DISTRIBUIÇÃO INDIVIDUAL -->
            <div
              v-if="['trabalhador', 'grupo'].includes(novaSaida.tipoAssociacao) && trabalhadoresSelecionados.length"
              class="mt-5 rounded-xl border border-orange-100 bg-orange-50/40 p-4"
            >
              <div class="mb-4 flex items-center justify-between gap-3">
                <div>
                  <h3 class="text-sm font-bold text-slate-800">
                    Valores por trabalhador
                  </h3>
                  <p class="mt-1 text-xs text-slate-500">
                    Indique quanto foi efectivamente pago a cada trabalhador.
                  </p>
                </div>

                <span class="rounded-full bg-orange-100 px-3 py-1 text-xs font-bold text-orange-700">
                  {{ trabalhadoresSelecionados.length }} trabalhador(es)
                </span>
              </div>

              <div
                v-for="trabalhador in trabalhadoresSelecionados"
                :key="trabalhador.id"
                class="flex flex-col justify-between gap-3 border-b border-orange-100 py-3 sm:flex-row sm:items-center"
              >
                <div>
                  <strong class="block text-xs text-slate-700">
                    {{ trabalhador.nome }}
                  </strong>
                  <small class="text-slate-400">
                    {{ trabalhador.numero }} · {{ trabalhador.funcao }}
                  </small>
                </div>

                <div class="flex w-full items-center gap-2 sm:w-48">
                  <input
                    v-model="novaSaida.valoresPorTrabalhador[trabalhador.id]"
                    type="number"
                    min="0.01"
                    step="0.01"
                    placeholder="Valor pago"
                    class="w-full rounded-lg border border-slate-200 bg-white px-3 py-2 text-right text-sm outline-none focus:border-orange-400"
                  />
                  <span class="text-xs text-slate-400">Kz</span>
                </div>
              </div>

              <div class="mt-4 grid grid-cols-1 gap-3 sm:grid-cols-3">
                <div class="rounded-lg bg-white p-3">
                  <span class="block text-xs text-slate-400">Total da saída</span>
                  <strong class="mt-1 block text-sm text-slate-700">
                    {{ formatarValor(novaSaida.valor) }}
                  </strong>
                </div>

                <div class="rounded-lg bg-white p-3">
                  <span class="block text-xs text-slate-400">Total distribuído</span>
                  <strong class="mt-1 block text-sm text-slate-700">
                    {{ formatarValor(totalValoresIndividuais) }}
                  </strong>
                </div>

                <div class="rounded-lg bg-white p-3">
                  <span class="block text-xs text-slate-400">Diferença</span>
                  <strong
                    class="mt-1 block text-sm"
                    :class="Math.abs(diferencaValores) < 0.01
                      ? 'text-emerald-600'
                      : 'text-red-600'"
                  >
                    {{ formatarValor(diferencaValores) }}
                  </strong>
                </div>
              </div>

              <p
                v-if="valoresIndividuaisValidos"
                class="mt-3 rounded-lg bg-emerald-50 px-3 py-2 text-xs font-semibold text-emerald-700"
              >
                ✓ Os valores individuais correspondem ao total da saída.
              </p>

              <p
                v-else
                class="mt-3 rounded-lg bg-amber-50 px-3 py-2 text-xs text-amber-700"
              >
                ⚠ A soma dos valores individuais deve corresponder ao total da saída.
              </p>
            </div>

          </div>

          <!-- OBSERVAÇÕES -->
          <div class="border-t border-slate-100 pt-6">
            <label class="mb-2 block text-xs font-bold text-slate-600">
              Observações
            </label>

            <textarea
              v-model="novaSaida.observacoes"
              rows="3"
              placeholder="Informações adicionais..."
              class="w-full rounded-lg border border-slate-200 px-3 py-3 text-sm outline-none focus:border-blue-500"
            ></textarea>
          </div>

          <!-- ERRO -->
          <div
            v-if="erro"
            class="rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700"
          >
            ⚠ {{ erro }}
          </div>

          <!-- ACÇÕES -->
          <div class="flex flex-col justify-end gap-3 pt-2 sm:flex-row">
            <button
              type="button"
              @click="limparFormulario"
              class="rounded-lg border border-slate-200 px-5 py-3 text-sm font-bold text-slate-600 hover:bg-slate-50"
            >
              Limpar
            </button>

            <button
              type="submit"
              :disabled="carregando"
              class="rounded-lg bg-slate-800 px-6 py-3 text-sm font-bold text-white transition hover:bg-slate-700 disabled:cursor-not-allowed disabled:opacity-60"
            >
              {{ carregando ? 'A registar...' : 'Registar saída →' }}
            </button>
          </div>

        </form>
      </section>

      <!-- PAINEL LATERAL -->
      <aside class="space-y-4">

        <div class="rounded-2xl bg-slate-800 p-6 text-white shadow-sm">
          <span class="text-2xl">💸</span>
          <p class="mt-4 text-sm text-slate-300">Total de despesas</p>
          <h2 class="mt-2 text-2xl font-extrabold">
            {{ formatarValor(totalSaidas) }}
          </h2>
          <p class="mt-2 text-xs text-slate-400">
            Todos os movimentos registados.
          </p>
        </div>

        <div class="rounded-2xl border border-slate-200 bg-white p-5">
          <h3 class="mb-4 font-bold text-slate-800">Regras de registo</h3>

          <div class="space-y-4 text-xs text-slate-500">
            <p>✓ Todas as despesas devem ter uma finalidade identificada.</p>
            <p>✓ Pagamentos salariais ficam associados ao trabalhador.</p>
            <p>✓ Os pagamentos a grupos são distribuídos individualmente.</p>
            <p>✓ Não são permitidos movimentos sem associação.</p>
          </div>
        </div>

        <div class="rounded-2xl border border-blue-100 bg-blue-50 p-5">
          <p class="text-sm font-bold text-blue-800">Integração financeira</p>
          <p class="mt-2 text-xs leading-6 text-blue-700">
            Os pagamentos da Gestão Salarial aparecem automaticamente nesta página.
            As saídas são associadas à conta financeira da escola seleccionada.
          </p>
        </div>

      </aside>
    </div>
  </div>
</template>
