
<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAlunosStore } from '../../stores/alunos'
import { useTrabalhadoresStore } from '../../stores/trabalhadores'
import { useFinanceiroStore } from '../../stores/financeiro'

const router = useRouter()

const alunosStore = useAlunosStore()
const trabalhadoresStore = useTrabalhadoresStore()
const financeiroStore = useFinanceiroStore()

const notificacao = ref(null)
const carregando = ref(false)
const pesquisaAluno = ref('')

const categorias = [
  'Matrícula',
  'Confirmação de matrícula',
  'Propinas',
  'Taxas de provas',
  'Actividades escolares',
  'Emissão de certificados',
  'Declarações',
  'Cartões de estudante',
  'Venda de uniformes/material',
  'Excursões',
  'Aluguer de espaços',
  'Doações e patrocínios',
  'Outros serviços/entradas'
]

const metodosPagamento = [
  'Dinheiro',
  'Transferência bancária',
  'Multicaixa',
  'TPA',
  'Depósito bancário',
  'Outro'
]

const tiposAssociacao = [
  { valor: 'aluno', titulo: 'Aluno individual', descricao: 'Associar a um aluno específico', icone: '👨‍🎓' },
  { valor: 'grupo', titulo: 'Grupo de alunos', descricao: 'Associar a vários alunos', icone: '👥' },
  { valor: 'turma', titulo: 'Turma ou classe', descricao: 'Associar a uma turma ou classe', icone: '🏫' },
  { valor: 'trabalhador', titulo: 'Trabalhador', descricao: 'Associar a um trabalhador', icone: '👨‍💼' },
  { valor: 'encarregado', titulo: 'Encarregado', descricao: 'Associar a um encarregado', icone: '👪' },
  { valor: 'entidade', titulo: 'Entidade externa', descricao: 'Associar a uma entidade', icone: '🏢' },
  { valor: 'outra', titulo: 'Outra origem', descricao: 'Identificar outra origem', icone: '📌' }
]

const novoRegisto = ref({
  categoria: '',
  descricao: '',
  valor: '',
  data: new Date().toISOString().slice(0, 10),
  metodoPagamento: 'Dinheiro',
  contaFinanceiraId: '',
  tipoAssociacao: '',
  associacao: '',
  alunoId: '',
  alunosIds: [],
  valoresPorAluno: {},
  turma: '',
  classe: '',
  trabalhadorId: '',
  nomeEncarregado: '',
  contactoEncarregado: '',
  entidade: '',
  outraOrigem: ''
})

const alunosDisponiveis = computed(() =>
  alunosStore.alunos.map(aluno => ({
    id: Number(aluno.id),
    nome: aluno.nomeCompleto,
    processo: aluno.numeroProcesso,
    classe: aluno.classe,
    turma: aluno.turma,
    nivelEnsino: aluno.nivelEnsino
  }))
)

const trabalhadoresDisponiveis = computed(() =>
  trabalhadoresStore.trabalhadores
    .filter(trabalhador => trabalhador.estado?.toUpperCase() !== 'INACTIVO')
    .map(trabalhador => ({
      id: Number(trabalhador.id),
      nome: trabalhador.nomeCompleto,
      numero: trabalhador.numeroFuncionario,
      cargo: trabalhador.cargo
    }))
)

const contasDisponiveis = computed(() =>
  financeiroStore.contasFinanceiras.filter(
    conta => conta.estado?.toUpperCase() === 'ACTIVA'
  )
)

const registos = computed(() => financeiroStore.entradas)
const totalEntradas = computed(() => financeiroStore.totalEntradas)
const quantidadeEntradas = computed(() => financeiroStore.quantidadeEntradas)

const alunosFiltrados = computed(() => {
  const pesquisa = pesquisaAluno.value.trim().toLowerCase()

  if (!pesquisa) return alunosDisponiveis.value

  return alunosDisponiveis.value.filter(aluno =>
    `${aluno.nome} ${aluno.processo} ${aluno.classe} ${aluno.turma}`
      .toLowerCase()
      .includes(pesquisa)
  )
})

const alunosSelecionados = computed(() => {
  let ids = []

  if (novoRegisto.value.tipoAssociacao === 'aluno') {
    ids = novoRegisto.value.alunoId
      ? [Number(novoRegisto.value.alunoId)]
      : []
  } else if (['grupo', 'turma'].includes(novoRegisto.value.tipoAssociacao)) {
    ids = novoRegisto.value.alunosIds.map(Number)
  }

  return alunosDisponiveis.value.filter(aluno => ids.includes(aluno.id))
})

const totalValoresIndividuais = computed(() =>
  alunosSelecionados.value.reduce((total, aluno) =>
    total + Number(novoRegisto.value.valoresPorAluno[aluno.id] || 0), 0
  )
)

const diferencaValores = computed(() =>
  Number(novoRegisto.value.valor || 0) - totalValoresIndividuais.value
)

const valoresIndividuaisValidos = computed(() => {
  if (!['aluno', 'grupo', 'turma'].includes(novoRegisto.value.tipoAssociacao)) {
    return true
  }

  if (!alunosSelecionados.value.length) return false

  const todosPreenchidos = alunosSelecionados.value.every(aluno =>
    Number(novoRegisto.value.valoresPorAluno[aluno.id] || 0) > 0
  )

  return todosPreenchidos && Math.abs(diferencaValores.value) < 0.01
})

function formatarValor(valor) {
  return Number(valor || 0).toLocaleString('pt-AO', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  }) + ' Kz'
}

function mostrarNotificacao(mensagem, tipo = 'sucesso') {
  notificacao.value = { mensagem, tipo }

  setTimeout(() => {
    notificacao.value = null
  }, 3500)
}

function obterAssociacao() {
  const dados = novoRegisto.value

  switch (dados.tipoAssociacao) {
    case 'aluno': {
      const aluno = alunosDisponiveis.value.find(
        item => item.id === Number(dados.alunoId)
      )
      return aluno ? `${aluno.nome} (${aluno.processo})` : ''
    }

    case 'grupo':
      return `${alunosSelecionados.value.length} aluno(s)`

    case 'turma':
      return `${dados.classe} - Turma ${dados.turma}`

    case 'trabalhador': {
      const trabalhador = trabalhadoresDisponiveis.value.find(
        item => item.id === Number(dados.trabalhadorId)
      )
      return trabalhador ? trabalhador.nome : ''
    }

    case 'encarregado':
      return dados.nomeEncarregado.trim()

    case 'entidade':
      return dados.entidade.trim()

    case 'outra':
      return dados.outraOrigem.trim()

    default:
      return ''
  }
}

function validarAssociacao() {
  const dados = novoRegisto.value

  if (!dados.tipoAssociacao) {
    mostrarNotificacao('Seleccione o tipo de associação.', 'erro')
    return false
  }

  if (['aluno', 'grupo', 'turma'].includes(dados.tipoAssociacao)) {
    if (!alunosSelecionados.value.length) {
      mostrarNotificacao('Seleccione pelo menos um aluno.', 'erro')
      return false
    }

    if (!valoresIndividuaisValidos.value) {
      mostrarNotificacao(
        'A soma dos valores individuais deve corresponder ao total da entrada.',
        'erro'
      )
      return false
    }
  }

  if (dados.tipoAssociacao === 'trabalhador' && !dados.trabalhadorId) {
    mostrarNotificacao('Seleccione o trabalhador associado.', 'erro')
    return false
  }

  if (dados.tipoAssociacao === 'encarregado' && !dados.nomeEncarregado.trim()) {
    mostrarNotificacao('Indique o nome do encarregado.', 'erro')
    return false
  }

  if (dados.tipoAssociacao === 'entidade' && !dados.entidade.trim()) {
    mostrarNotificacao('Indique o nome da entidade.', 'erro')
    return false
  }

  if (dados.tipoAssociacao === 'outra' && !dados.outraOrigem.trim()) {
    mostrarNotificacao('Identifique a origem desta entrada.', 'erro')
    return false
  }

  if (dados.tipoAssociacao === 'turma' && (!dados.classe || !dados.turma)) {
    mostrarNotificacao('Seleccione a classe e a turma.', 'erro')
    return false
  }

  return true
}

function mudarTipoAssociacao(tipo) {
  novoRegisto.value.tipoAssociacao = tipo
  novoRegisto.value.associacao = ''
  novoRegisto.value.alunoId = ''
  novoRegisto.value.alunosIds = []
  novoRegisto.value.valoresPorAluno = {}
  novoRegisto.value.trabalhadorId = ''
  novoRegisto.value.nomeEncarregado = ''
  novoRegisto.value.contactoEncarregado = ''
  novoRegisto.value.entidade = ''
  novoRegisto.value.outraOrigem = ''
  novoRegisto.value.classe = ''
  novoRegisto.value.turma = ''
  pesquisaAluno.value = ''
}

function selecionarAlunoIndividual() {
  const id = Number(novoRegisto.value.alunoId)

  novoRegisto.value.valoresPorAluno = id
    ? {
        [id]: novoRegisto.value.valor || ''
      }
    : {}
}

function sincronizarValorAluno() {
  if (novoRegisto.value.tipoAssociacao !== 'aluno') return

  const id = Number(novoRegisto.value.alunoId)
  if (!id) return

  novoRegisto.value.valoresPorAluno[id] = novoRegisto.value.valor
}

function alternarAluno(id) {
  const numeroId = Number(id)
  const ids = novoRegisto.value.alunosIds

  if (ids.includes(numeroId)) {
    novoRegisto.value.alunosIds = ids.filter(item => item !== numeroId)

    const valores = { ...novoRegisto.value.valoresPorAluno }
    delete valores[numeroId]
    novoRegisto.value.valoresPorAluno = valores
  } else {
    novoRegisto.value.alunosIds.push(numeroId)
    novoRegisto.value.valoresPorAluno[numeroId] = ''
  }
}

function selecionarTurma() {
  const { classe, turma } = novoRegisto.value

  if (!classe || !turma) {
    novoRegisto.value.alunosIds = []
    novoRegisto.value.valoresPorAluno = {}
    return
  }

  const alunosDaTurma = alunosDisponiveis.value.filter(aluno =>
    aluno.classe === classe && aluno.turma === turma
  )

  novoRegisto.value.alunosIds = alunosDaTurma.map(aluno => aluno.id)

  const valores = {}
  alunosDaTurma.forEach(aluno => {
    valores[aluno.id] = novoRegisto.value.valoresPorAluno[aluno.id] || ''
  })

  novoRegisto.value.valoresPorAluno = valores
}

function limparFormulario() {
  novoRegisto.value = {
    categoria: '',
    descricao: '',
    valor: '',
    data: new Date().toISOString().slice(0, 10),
    metodoPagamento: 'Dinheiro',
    contaFinanceiraId: '',
    tipoAssociacao: '',
    associacao: '',
    alunoId: '',
    alunosIds: [],
    valoresPorAluno: {},
    turma: '',
    classe: '',
    trabalhadorId: '',
    nomeEncarregado: '',
    contactoEncarregado: '',
    entidade: '',
    outraOrigem: ''
  }

  pesquisaAluno.value = ''
}

async function registarEntrada() {
  if (carregando.value) return

  const dados = novoRegisto.value

  if (
    !dados.categoria ||
    !dados.descricao.trim() ||
    Number(dados.valor) <= 0 ||
    !dados.data
  ) {
    mostrarNotificacao('Preencha correctamente os dados da entrada.', 'erro')
    return
  }

  if (!dados.contaFinanceiraId) {
    mostrarNotificacao('Seleccione a conta financeira que recebeu o dinheiro.', 'erro')
    return
  }

  if (!validarAssociacao()) return

  const associacao = obterAssociacao()

  if (!associacao) {
    mostrarNotificacao('A entrada deve estar associada a uma origem identificável.', 'erro')
    return
  }

  const movimento = {
    tipo: 'ENTRADA',
    categoria: dados.categoria,
    descricao: dados.descricao.trim(),
    valor: Number(dados.valor),
    data: dados.data,
    metodoPagamento: dados.metodoPagamento,
    contaFinanceiraId: Number(dados.contaFinanceiraId),
    tipoAssociacao: dados.tipoAssociacao,
    associacao,
    alunoId: dados.tipoAssociacao === 'aluno'
      ? Number(dados.alunoId)
      : alunosSelecionados.value.length === 1
        ? alunosSelecionados.value[0].id
        : null,
    alunoIds: alunosSelecionados.value.map(aluno => aluno.id),
    valoresIndividuais: alunosSelecionados.value.map(aluno => ({
      alunoId: aluno.id,
      nome: aluno.nome,
      valor: Number(dados.valoresPorAluno[aluno.id] || 0)
    })),
    trabalhadorId: dados.trabalhadorId
      ? Number(dados.trabalhadorId)
      : null,
    origem: 'manual'
  }

  carregando.value = true

  try {
    const resultado = await financeiroStore.registarEntrada(movimento)

    if (!resultado?.sucesso) {
      mostrarNotificacao(
        resultado?.mensagem || 'Não foi possível registar a entrada.',
        'erro'
      )
      return
    }

    mostrarNotificacao('Entrada registada com sucesso!')
    limparFormulario()
  } catch (erro) {
    console.error('Erro ao registar entrada:', erro)
    mostrarNotificacao(
      erro.response?.data?.mensagem ||
      erro.response?.data?.message ||
      erro.message ||
      'Ocorreu um erro ao registar a entrada.',
      'erro'
    )
  } finally {
    carregando.value = false
  }
}

function voltar() {
  router.push('/pagamentos')
}

onMounted(async () => {
  try {
    await Promise.all([
      alunosStore.carregarAlunos(),
      trabalhadoresStore.carregarTrabalhadores(),
      financeiroStore.carregarContasFinanceiras(),
      financeiroStore.carregarMovimentos()
    ])
  } catch (erro) {
    console.error('Erro ao carregar dados:', erro)
    mostrarNotificacao(
      'Não foi possível carregar todos os dados necessários.',
      'erro'
    )
  }
})
</script>

<template>
  <div class="pagina-entradas">
    <header class="cabecalho">
      <div>
        <button class="voltar" @click="voltar">← Voltar ao financeiro</button>
        <span class="subtitulo">GESTÃO FINANCEIRA</span>
        <h1>Registar entrada</h1>
        <p>Registe valores recebidos e associe cada entrada à sua origem.</p>
      </div>

      <div class="cabecalho-icone">↙</div>
    </header>

    <div v-if="notificacao" class="notificacao" :class="notificacao.tipo">
      <span>{{ notificacao.tipo === 'sucesso' ? '✓' : '!' }}</span>
      {{ notificacao.mensagem }}
    </div>

    <section class="resumo">
      <div class="resumo-card">
        <div class="resumo-icone verde">↙</div>
        <div>
          <span>Total de entradas</span>
          <strong>{{ formatarValor(totalEntradas) }}</strong>
        </div>
      </div>

      <div class="resumo-card">
        <div class="resumo-icone azul">▤</div>
        <div>
          <span>Registos efectuados</span>
          <strong>{{ quantidadeEntradas }}</strong>
        </div>
      </div>

      <div class="resumo-card">
        <div class="resumo-icone roxo">✓</div>
        <div>
          <span>Associações obrigatórias</span>
          <strong>100%</strong>
        </div>
      </div>
    </section>

    <main class="conteudo">
      <section class="formulario-card">
        <div class="secao-titulo">
          <div>
            <h2>Dados da entrada</h2>
            <p>Preencha as informações do valor recebido.</p>
          </div>
          <span class="etiqueta">Nova entrada</span>
        </div>

        <form @submit.prevent="registarEntrada">
          <div class="campos-grid">
            <div class="campo">
              <label>Categoria <span>*</span></label>
              <select v-model="novoRegisto.categoria" required>
                <option value="">Seleccione a categoria</option>
                <option v-for="categoria in categorias" :key="categoria" :value="categoria">
                  {{ categoria }}
                </option>
              </select>
            </div>

            <div class="campo">
              <label>Valor recebido (Kz) <span>*</span></label>
              <input
                v-model="novoRegisto.valor"
                type="number"
                min="0.01"
                step="0.01"
                placeholder="Ex.: 15000"
                required
                @input="sincronizarValorAluno"
              />
            </div>

            <div class="campo campo-largo">
              <label>Descrição <span>*</span></label>
              <input
                v-model="novoRegisto.descricao"
                type="text"
                placeholder="Descreva o motivo desta entrada"
                required
              />
            </div>

            <div class="campo">
              <label>Data da entrada <span>*</span></label>
              <input v-model="novoRegisto.data" type="date" required />
            </div>

            <div class="campo">
              <label>Método de pagamento <span>*</span></label>
              <select v-model="novoRegisto.metodoPagamento" required>
                <option v-for="metodo in metodosPagamento" :key="metodo" :value="metodo">
                  {{ metodo }}
                </option>
              </select>
            </div>

            <div class="campo">
              <label>Conta financeira de destino <span>*</span></label>
              <select v-model="novoRegisto.contaFinanceiraId" required>
                <option value="">Seleccione a conta que recebeu o dinheiro</option>
                <option
                  v-for="conta in contasDisponiveis"
                  :key="conta.id"
                  :value="conta.id"
                >
                  {{ conta.nome }}{{ conta.banco ? ' — ' + conta.banco : '' }}
                </option>
              </select>
              <small v-if="!contasDisponiveis.length" style="color: #c34444;">
                Não existem contas financeiras activas disponíveis.
              </small>
            </div>
          </div>

          <div class="separador"></div>

          <div class="secao-titulo associacao-titulo">
            <div>
              <h2>Associação da entrada</h2>
              <p>É obrigatório identificar a origem do dinheiro recebido.</p>
            </div>
            <span class="obrigatorio">Obrigatório *</span>
          </div>

          <div class="tipos-associacao">
            <button
              v-for="tipo in tiposAssociacao"
              :key="tipo.valor"
              type="button"
              class="tipo-card"
              :class="{ seleccionado: novoRegisto.tipoAssociacao === tipo.valor }"
              @click="mudarTipoAssociacao(tipo.valor)"
            >
              <span class="tipo-icone">{{ tipo.icone }}</span>
              <strong>{{ tipo.titulo }}</strong>
              <small>{{ tipo.descricao }}</small>
            </button>
          </div>

          <div v-if="novoRegisto.tipoAssociacao === 'aluno'" class="associacao-box">
            <h3>Seleccionar aluno</h3>
            <p>Escolha o aluno ao qual esta entrada está associada.</p>

            <input
              v-model="pesquisaAluno"
              class="pesquisa"
              type="search"
              placeholder="Pesquisar por nome ou número de processo..."
            />

            <div class="lista-seleccao">
              <button
                v-for="aluno in alunosFiltrados"
                :key="aluno.id"
                type="button"
                class="item-seleccao"
                :class="{ activo: Number(novoRegisto.alunoId) === aluno.id }"
                @click="novoRegisto.alunoId = aluno.id; selecionarAlunoIndividual()"
              >
                <div>
                  <strong>{{ aluno.nome }}</strong>
                  <small>{{ aluno.processo }} · {{ aluno.classe }} · Turma {{ aluno.turma }}</small>
                </div>
                <span>{{ Number(novoRegisto.alunoId) === aluno.id ? '✓' : '+' }}</span>
              </button>

              <p v-if="!alunosFiltrados.length" class="sem-resultados">
                Nenhum aluno encontrado.
              </p>
            </div>
          </div>

          <div v-if="novoRegisto.tipoAssociacao === 'grupo'" class="associacao-box">
            <h3>Seleccionar alunos</h3>
            <p>Seleccione todos os alunos que fazem parte desta entrada.</p>

            <input
              v-model="pesquisaAluno"
              class="pesquisa"
              type="search"
              placeholder="Pesquisar aluno..."
            />

            <div class="lista-seleccao">
              <button
                v-for="aluno in alunosFiltrados"
                :key="aluno.id"
                type="button"
                class="item-seleccao"
                :class="{ activo: novoRegisto.alunosIds.includes(aluno.id) }"
                @click="alternarAluno(aluno.id)"
              >
                <div>
                  <strong>{{ aluno.nome }}</strong>
                  <small>{{ aluno.processo }} · {{ aluno.classe }} · Turma {{ aluno.turma }}</small>
                </div>
                <span>{{ novoRegisto.alunosIds.includes(aluno.id) ? '✓' : '+' }}</span>
              </button>

              <p v-if="!alunosFiltrados.length" class="sem-resultados">
                Nenhum aluno encontrado.
              </p>
            </div>

            <div class="seleccionados">
              {{ novoRegisto.alunosIds.length }} aluno(s) seleccionado(s)
            </div>
          </div>

          <div v-if="novoRegisto.tipoAssociacao === 'turma'" class="associacao-box">
            <h3>Seleccionar turma</h3>
            <p>Escolha a classe e a turma para carregar os respectivos alunos.</p>

            <div class="campos-grid">
              <div class="campo">
                <label>Classe</label>
                <select v-model="novoRegisto.classe" @change="selecionarTurma">
                  <option value="">Seleccione a classe</option>
                  <option v-for="numero in 13" :key="numero" :value="`${numero}ª Classe`">
                    {{ numero }}ª Classe
                  </option>
                </select>
              </div>

              <div class="campo">
                <label>Turma</label>
                <select v-model="novoRegisto.turma" @change="selecionarTurma">
                  <option value="">Seleccione a turma</option>
                  <option v-for="turma in ['A', 'B', 'C', 'D', 'E']" :key="turma" :value="turma">
                    Turma {{ turma }}
                  </option>
                </select>
              </div>
            </div>

            <div class="seleccionados">
              {{ alunosSelecionados.length }} aluno(s) encontrados nesta turma
            </div>
          </div>

          <div v-if="novoRegisto.tipoAssociacao === 'trabalhador'" class="associacao-box">
            <h3>Seleccionar trabalhador</h3>
            <p>Escolha o trabalhador associado a esta entrada.</p>

            <select v-model="novoRegisto.trabalhadorId">
              <option value="">Seleccione o trabalhador</option>
              <option
                v-for="trabalhador in trabalhadoresDisponiveis"
                :key="trabalhador.id"
                :value="trabalhador.id"
              >
                {{ trabalhador.nome }} — {{ trabalhador.cargo }}
              </option>
            </select>
          </div>

          <div v-if="novoRegisto.tipoAssociacao === 'encarregado'" class="associacao-box">
            <h3>Dados do encarregado</h3>
            <div class="campos-grid">
              <div class="campo">
                <label>Nome do encarregado</label>
                <input v-model="novoRegisto.nomeEncarregado" placeholder="Nome completo" />
              </div>
              <div class="campo">
                <label>Contacto</label>
                <input v-model="novoRegisto.contactoEncarregado" placeholder="Contacto telefónico" />
              </div>
            </div>
          </div>

          <div v-if="novoRegisto.tipoAssociacao === 'entidade'" class="associacao-box">
            <h3>Dados da entidade</h3>
            <div class="campo">
              <label>Nome da entidade</label>
              <input v-model="novoRegisto.entidade" placeholder="Nome da entidade externa" />
            </div>
          </div>

          <div v-if="novoRegisto.tipoAssociacao === 'outra'" class="associacao-box">
            <h3>Identificar outra origem</h3>
            <div class="campo">
              <label>Descrição da origem</label>
              <input v-model="novoRegisto.outraOrigem" placeholder="Identifique a origem desta entrada" />
            </div>
          </div>

          <div
            v-if="['aluno', 'grupo', 'turma'].includes(novoRegisto.tipoAssociacao) && alunosSelecionados.length"
            class="associacao-box valores-alunos"
          >
            <div class="valores-header">
              <div>
                <h3>Valores por aluno</h3>
                <p>Indique quanto foi recebido de cada aluno.</p>
              </div>
              <span>{{ alunosSelecionados.length }} aluno(s)</span>
            </div>

            <div
              v-for="aluno in alunosSelecionados"
              :key="aluno.id"
              class="valor-aluno-linha"
            >
              <div class="valor-aluno-info">
                <strong>{{ aluno.nome }}</strong>
                <small>{{ aluno.processo }} · {{ aluno.classe }} · Turma {{ aluno.turma }}</small>
              </div>

              <div class="valor-aluno-input">
                <input
                  v-model="novoRegisto.valoresPorAluno[aluno.id]"
                  type="number"
                  min="0.01"
                  step="0.01"
                  placeholder="Valor em Kz"
                />
                <small>Kz</small>
              </div>
            </div>

            <div class="valores-resumo">
              <div>
                <span>Total da entrada</span>
                <strong>{{ formatarValor(novoRegisto.valor) }}</strong>
              </div>
              <div>
                <span>Total distribuído</span>
                <strong>{{ formatarValor(totalValoresIndividuais) }}</strong>
              </div>
              <div>
                <span>Diferença</span>
                <strong :class="Math.abs(diferencaValores) < 0.01 ? 'valor-certo' : 'valor-erro'">
                  {{ formatarValor(diferencaValores) }}
                </strong>
              </div>
            </div>

            <p
              v-if="Math.abs(diferencaValores) < 0.01 && Number(novoRegisto.valor) > 0"
              class="distribuicao-certa"
            >
              ✓ Os valores individuais correspondem ao total.
            </p>

            <p v-else class="distribuicao-aviso">
              ⚠ A soma dos valores individuais deve corresponder ao total da entrada.
            </p>
          </div>

          <div class="acoes-formulario">
            <button type="button" class="btn-limpar" @click="limparFormulario">
              Limpar formulário
            </button>

            <button type="submit" class="btn-registar" :disabled="carregando || !contasDisponiveis.length">
              {{ carregando ? 'A registar...' : '✓ Registar entrada' }}
            </button>
          </div>
        </form>
      </section>

      <aside class="painel-lateral">
        <div class="painel-info">
          <div class="painel-icone">ℹ</div>
          <h3>Associações obrigatórias</h3>
          <p>Todos os movimentos financeiros devem estar ligados a uma origem identificável.</p>
          <ul>
            <li>Aluno ou grupo de alunos</li>
            <li>Turma ou classe</li>
            <li>Trabalhador ou encarregado</li>
            <li>Entidade ou outra origem</li>
          </ul>
        </div>

        <div class="painel-info painel-nota">
          <h3>Distribuição individual</h3>
          <p>Quando uma entrada envolve vários alunos, cada um pode ter um valor diferente. A soma deve corresponder ao total recebido.</p>
        </div>
      </aside>
    </main>

    <section class="historico-card">
      <div class="secao-titulo">
        <div>
          <h2>Entradas recentes</h2>
          <p>Histórico dos valores registados.</p>
        </div>
        <span class="contador">{{ registos.length }} registo(s)</span>
      </div>

      <div v-if="registos.length" class="tabela-container">
        <table>
          <thead>
            <tr>
              <th>Data</th>
              <th>Categoria</th>
              <th>Descrição</th>
              <th>Associação</th>
              <th>Método</th>
              <th>Valor</th>
            </tr>
          </thead>

          <tbody>
            <tr v-for="registo in registos" :key="registo.id">
              <td>{{ registo.data }}</td>
              <td><span class="categoria-tag">{{ registo.categoria }}</span></td>
              <td>{{ registo.descricao }}</td>
              <td>
                <strong>{{ registo.associacao || '—' }}</strong>
                <small v-if="registo.valoresIndividuais?.length" class="detalhe-alunos">
                  {{ registo.valoresIndividuais.length }} aluno(s) associado(s)
                </small>
              </td>
              <td>{{ registo.metodoPagamento }}</td>
              <td class="valor-tabela">{{ formatarValor(registo.valor) }}</td>
            </tr>
          </tbody>
        </table>
      </div>

      <div v-else class="estado-vazio">
        <span>▤</span>
        <h3>Ainda não existem entradas</h3>
        <p>Os movimentos registados aparecerão aqui.</p>
      </div>
    </section>
  </div>
</template>

<style scoped>
.pagina-entradas {
  padding: 28px;
  color: #243447;
  background: #f5f7fb;
  min-height: 100vh;
}

.cabecalho {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 25px;
}

.voltar {
  display: block;
  border: 0;
  background: transparent;
  color: #64748b;
  padding: 0;
  margin-bottom: 20px;
  cursor: pointer;
  font-size: 13px;
}

.voltar:hover {
  color: #193e53;
}

.subtitulo {
  color: #70a99f;
  font-size: 11px;
  font-weight: 800;
  letter-spacing: 1.5px;
}

.cabecalho h1 {
  margin: 7px 0;
  font-size: 29px;
  font-weight: 800;
  color: #193e53;
}

.cabecalho p,
.secao-titulo p {
  color: #8492a6;
  font-size: 13px;
  margin: 0;
}

.cabecalho-icone {
  width: 55px;
  height: 55px;
  border-radius: 16px;
  display: grid;
  place-items: center;
  background: #e4f4f0;
  color: #319b83;
  font-size: 28px;
}

.notificacao {
  padding: 14px 18px;
  border-radius: 10px;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13px;
  font-weight: 600;
}

.notificacao.sucesso {
  background: #e7f8f0;
  color: #16845c;
  border: 1px solid #c7eedc;
}

.notificacao.erro {
  background: #fff0ef;
  color: #c34444;
  border: 1px solid #f5d0cd;
}

.resumo {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 18px;
  margin-bottom: 24px;
}

.resumo-card {
  background: #fff;
  padding: 22px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  gap: 15px;
  border: 1px solid #edf0f5;
}

.resumo-icone {
  width: 46px;
  height: 46px;
  border-radius: 12px;
  display: grid;
  place-items: center;
  font-size: 23px;
  font-weight: 700;
}

.resumo-icone.verde {
  color: #239b78;
  background: #e5f7ef;
}

.resumo-icone.azul {
  color: #4385c7;
  background: #eaf3fc;
}

.resumo-icone.roxo {
  color: #8063bd;
  background: #f0ebfa;
}

.resumo-card span {
  display: block;
  color: #8995a6;
  font-size: 12px;
  margin-bottom: 7px;
}

.resumo-card strong {
  color: #193e53;
  font-size: 19px;
  font-weight: 800;
}

.conteudo {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 290px;
  gap: 20px;
  align-items: start;
}

.formulario-card,
.historico-card {
  background: #fff;
  border: 1px solid #edf0f5;
  border-radius: 15px;
  padding: 25px;
}

.secao-titulo {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 15px;
  margin-bottom: 23px;
}

.secao-titulo h2 {
  font-size: 17px;
  color: #193e53;
  margin: 0 0 6px;
  font-weight: 800;
}

.etiqueta,
.contador {
  padding: 7px 12px;
  border-radius: 20px;
  color: #238b70;
  background: #e8f7f1;
  font-size: 11px;
  font-weight: 700;
  white-space: nowrap;
}

.campos-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
}

.campo {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.campo-largo {
  grid-column: 1 / -1;
}

.campo label {
  font-size: 12px;
  font-weight: 700;
  color: #506176;
}

.campo label span {
  color: #e45d5d;
}

.campo input,
.campo select,
.associacao-box select,
.associacao-box input {
  width: 100%;
  height: 44px;
  padding: 0 13px;
  border: 1px solid #e1e7ef;
  border-radius: 8px;
  outline: none;
  color: #34465a;
  background: #fff;
  font-size: 13px;
  transition: border-color .2s, box-shadow .2s;
}

.campo input:focus,
.campo select:focus,
.associacao-box select:focus,
.associacao-box input:focus {
  border-color: #70cfc3;
  box-shadow: 0 0 0 3px rgba(112, 207, 195, .13);
}

.separador {
  height: 1px;
  background: #edf0f5;
  margin: 27px 0;
}

.associacao-titulo {
  margin-bottom: 17px;
}

.obrigatorio {
  color: #d47754;
  background: #fff3ed;
  padding: 7px 11px;
  border-radius: 20px;
  font-size: 11px;
  font-weight: 700;
}

.tipos-associacao {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 11px;
}

.tipo-card {
  padding: 15px 12px;
  min-height: 125px;
  border: 1px solid #e7ebf1;
  background: #fff;
  border-radius: 11px;
  text-align: left;
  cursor: pointer;
  transition: .2s;
}

.tipo-card:hover {
  border-color: #8acfc3;
  transform: translateY(-2px);
}

.tipo-card.seleccionado {
  background: #f0faf7;
  border: 1.5px solid #55bba5;
  box-shadow: 0 0 0 2px rgba(85, 187, 165, .08);
}

.tipo-icone {
  display: block;
  font-size: 22px;
  margin-bottom: 9px;
}

.tipo-card strong {
  display: block;
  color: #30485d;
  font-size: 12px;
  margin-bottom: 5px;
}

.tipo-card small {
  color: #8995a6;
  font-size: 10px;
  line-height: 1.4;
}

.associacao-box {
  background: #f8fafc;
  border: 1px solid #e8edf2;
  padding: 19px;
  border-radius: 11px;
  margin-top: 18px;
}

.associacao-box h3 {
  color: #193e53;
  font-size: 14px;
  font-weight: 800;
  margin: 0 0 6px;
}

.associacao-box > p {
  color: #8492a6;
  font-size: 12px;
  margin: 0 0 14px;
}

.pesquisa {
  margin-bottom: 12px;
}

.lista-seleccao {
  max-height: 250px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 7px;
}

.item-seleccao {
  border: 1px solid #e8edf2;
  background: #fff;
  border-radius: 8px;
  padding: 11px 13px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  cursor: pointer;
  text-align: left;
}

.item-seleccao:hover,
.item-seleccao.activo {
  border-color: #70cfc3;
  background: #f0faf7;
}

.item-seleccao strong {
  display: block;
  color: #354c60;
  font-size: 12px;
  margin-bottom: 4px;
}

.item-seleccao small {
  display: block;
  color: #929eac;
  font-size: 10px;
}

.item-seleccao > span {
  width: 25px;
  height: 25px;
  display: grid;
  place-items: center;
  border-radius: 50%;
  background: #e5f6f0;
  color: #239b78;
  font-weight: 800;
}

.sem-resultados {
  padding: 15px;
  text-align: center;
  color: #8a97a7;
  font-size: 12px;
}

.seleccionados {
  margin-top: 12px;
  color: #238b70;
  font-size: 12px;
  font-weight: 700;
}

.valores-alunos {
  background: #fff;
  border-color: #dcece8;
}

.valores-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin-bottom: 15px;
}

.valores-header h3 {
  margin-bottom: 5px;
}

.valores-header p {
  margin: 0;
  color: #8492a6;
  font-size: 11px;
}

.valores-header > span {
  background: #e8f7f1;
  color: #238b70;
  border-radius: 20px;
  padding: 7px 11px;
  font-size: 10px;
  font-weight: 700;
  white-space: nowrap;
}

.valor-aluno-linha {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 15px;
  padding: 13px 0;
  border-bottom: 1px solid #edf1f4;
}

.valor-aluno-info strong {
  display: block;
  color: #354c60;
  font-size: 12px;
  margin-bottom: 5px;
}

.valor-aluno-info small {
  color: #929eac;
  font-size: 10px;
}

.valor-aluno-input {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 180px;
}

.valor-aluno-input input {
  min-width: 0;
  height: 38px;
  text-align: right;
}

.valor-aluno-input small {
  color: #8492a6;
  font-size: 10px;
}

.valores-resumo {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  margin-top: 18px;
}

.valores-resumo > div {
  padding: 12px;
  border-radius: 8px;
  background: #f6f8fa;
}

.valores-resumo span {
  display: block;
  color: #8794a4;
  font-size: 10px;
  margin-bottom: 7px;
}

.valores-resumo strong {
  color: #30485d;
  font-size: 12px;
}

.valor-certo {
  color: #15966c !important;
}

.valor-erro {
  color: #d14f4f !important;
}

.distribuicao-certa,
.distribuicao-aviso {
  padding: 10px 12px;
  border-radius: 7px;
  margin: 13px 0 0 !important;
  font-size: 11px !important;
}

.distribuicao-certa {
  color: #16845c !important;
  background: #eaf8f1;
}

.distribuicao-aviso {
  color: #a66a22 !important;
  background: #fff7e9;
}

.acoes-formulario {
  display: flex;
  justify-content: flex-end;
  gap: 11px;
  margin-top: 25px;
  padding-top: 20px;
  border-top: 1px solid #edf0f5;
}

.btn-limpar,
.btn-registar {
  min-height: 43px;
  padding: 0 18px;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 700;
  cursor: pointer;
  transition: .2s;
}

.btn-limpar {
  color: #64748b;
  border: 1px solid #e0e6ed;
  background: #fff;
}

.btn-limpar:hover {
  background: #f5f7fa;
}

.btn-registar {
  color: #fff;
  background: #193e53;
  border: 1px solid #193e53;
}

.btn-registar:hover {
  background: #24536e;
}

.btn-registar:disabled {
  opacity: .6;
  cursor: not-allowed;
}

.painel-lateral {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.painel-info {
  padding: 21px;
  background: #eaf6f3;
  border: 1px solid #d9eee8;
  border-radius: 13px;
}

.painel-icone {
  width: 34px;
  height: 34px;
  display: grid;
  place-items: center;
  border-radius: 9px;
  color: #238b70;
  background: #d4eee6;
  font-weight: 800;
  margin-bottom: 13px;
}

.painel-info h3 {
  color: #24566a;
  font-size: 14px;
  margin: 0 0 9px;
}

.painel-info p {
  color: #66818a;
  font-size: 11px;
  line-height: 1.7;
  margin: 0;
}

.painel-info ul {
  padding-left: 17px;
  margin: 14px 0 0;
  color: #52747a;
  font-size: 11px;
  line-height: 2;
}

.painel-nota {
  background: #f2effa;
  border-color: #e8e1f5;
}

.painel-nota h3 {
  color: #67548f;
}

.painel-nota p {
  color: #82769b;
}

.historico-card {
  margin-top: 22px;
}

.tabela-container {
  overflow-x: auto;
}

table {
  width: 100%;
  border-collapse: collapse;
  text-align: left;
}

thead {
  background: #f7f9fb;
}

th {
  color: #8190a1;
  font-size: 10px;
  font-weight: 800;
  text-transform: uppercase;
  letter-spacing: .4px;
  padding: 13px 12px;
  white-space: nowrap;
}

td {
  color: #506176;
  font-size: 11px;
  padding: 15px 12px;
  border-bottom: 1px solid #edf0f5;
}

.categoria-tag {
  display: inline-block;
  padding: 6px 9px;
  border-radius: 20px;
  color: #347d70;
  background: #e9f6f2;
  font-size: 10px;
  white-space: nowrap;
}

.valor-tabela {
  color: #16845c;
  font-weight: 800;
  white-space: nowrap;
}

.detalhe-alunos {
  display: block;
  color: #8b98a8;
  font-size: 10px;
  margin-top: 4px;
}

.estado-vazio {
  padding: 40px 15px;
  text-align: center;
}

.estado-vazio > span {
  color: #9aabb9;
  font-size: 32px;
}

.estado-vazio h3 {
  color: #40566a;
  font-size: 14px;
  margin: 10px 0 5px;
}

.estado-vazio p {
  color: #94a0af;
  font-size: 12px;
  margin: 0;
}

@media (max-width: 1100px) {
  .conteudo {
    grid-template-columns: 1fr;
  }

  .painel-lateral {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 750px) {
  .pagina-entradas {
    padding: 17px;
  }

  .resumo {
    grid-template-columns: 1fr;
  }

  .tipos-associacao {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .painel-lateral {
    grid-template-columns: 1fr;
  }

  .formulario-card,
  .historico-card {
    padding: 17px;
  }
}

@media (max-width: 520px) {
  .campos-grid {
    grid-template-columns: 1fr;
  }

  .campo-largo {
    grid-column: auto;
  }

  .tipos-associacao {
    grid-template-columns: 1fr 1fr;
  }

  .valores-resumo {
    grid-template-columns: 1fr;
  }

  .valor-aluno-linha {
    align-items: flex-start;
    flex-direction: column;
  }

  .valor-aluno-input {
    width: 100%;
  }

  .acoes-formulario {
    flex-direction: column-reverse;
  }

  .btn-limpar,
  .btn-registar {
    width: 100%;
  }

  .secao-titulo {
    align-items: flex-start;
  }
}
</style>
