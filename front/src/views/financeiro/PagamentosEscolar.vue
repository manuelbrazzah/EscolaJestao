
<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'

import { useAlunosStore } from '../../stores/alunos'
import { useMatriculasStore } from '../../stores/matricula'
import { usePrecarioStore } from '../../stores/precario'
import { useFinanceiroStore } from '../../stores/financeiro'

const router = useRouter()

const alunosStore = useAlunosStore()
const matriculasStore = useMatriculasStore()
const precarioStore = usePrecarioStore()
const financeiroStore = useFinanceiroStore()

// ESTADOS
const pesquisa = ref('')
const classeSelecionada = ref('Todas')
const situacaoSelecionada = ref('Todas')

const mostrarFicha = ref(false)
const mostrarPagamento = ref(false)

const alunoSelecionado = ref(null)
const obrigacaoSelecionada = ref(null)

const notificacao = ref('')
const tipoNotificacao = ref('sucesso')
const carregando = ref(false)
const processandoPagamento = ref(false)
const obrigacaoEmEdicao = ref(null)
const dataVencimentoEdicao = ref('')
const guardandoVencimento = ref(false)

const novoPagamento = ref({
  valor: '',
  data: new Date().toISOString().slice(0, 10),
  metodo: 'Numerário',
  referencia: '',
  contaFinanceiraId: ''
})

// FORMATACAO
const formatarValor = valor =>
  new Intl.NumberFormat('pt-AO', {
    style: 'currency',
    currency: 'AOA',
    maximumFractionDigits: 0
  }).format(Number(valor || 0))

const formatarData = data => {
  if (!data) return '—'

  return new Date(`${data}T00:00:00`).toLocaleDateString('pt-PT')
}

// CONTAS FINANCEIRAS ACTIVAS
const contasDisponiveis = computed(() =>
  (financeiroStore.contasFinanceiras || []).filter(conta =>
    String(conta.estado || '').toUpperCase() === 'ACTIVA'
  )
)

// IDENTIFICACAO DOS ALUNOS
const alunos = computed(() => {
  return alunosStore.alunos.map(aluno => {
    const obrigacoes = financeiroStore.obrigacoes
      .filter(item => Number(item.alunoId) === Number(aluno.id))
      .map(item => ({
        ...item,
        devido: Number(item.valorFinal || 0),
        pago: Number(item.pago || 0),
        pagamentos: item.pagamentos || []
      }))

    return {
      ...aluno,
      nome: aluno.nomeCompleto || aluno.nome || '',
      processo: aluno.numeroProcesso || aluno.processo || '',
      classe: aluno.classe || '',
      turma: aluno.turma || '',
      obrigacoes
    }
  })
})

// PRECARIO
function precoEstaAtivo(preco) {
  return preco.ativo === true ||
    preco.ativo === 1 ||
    preco.ativo === '1'
}

function procurarPrecoConfirmacao(matricula) {
  const classe = matricula.classe
  const nivel = matricula.nivelEnsino
  const cursoId = matricula.curso?.id ?? matricula.cursoId

  const precariosAtivos = precarioStore.precarios.filter(preco =>
    precoEstaAtivo(preco) &&
    preco.classe === classe &&
    preco.nivelEnsino === nivel
  )

  if (cursoId !== undefined && cursoId !== null) {
    const precoCurso = precariosAtivos.find(preco => {
      const idPrecoCurso = preco.curso?.id ?? preco.cursoId
      return Number(idPrecoCurso) === Number(cursoId)
    })

    if (precoCurso) {
      return Number(precoCurso.precoConfirmacao || 0)
    }
  }

  const precoGeral = precariosAtivos.find(preco => {
    const idPrecoCurso = preco.curso?.id ?? preco.cursoId
    return idPrecoCurso === null || idPrecoCurso === undefined
  })

  return Number(precoGeral?.precoConfirmacao || 0)
}

// GERAR OBRIGACOES A PARTIR DAS MATRICULAS
async function sincronizarObrigacoes() {
  for (const matricula of matriculasStore.matriculas) {
    const alunoId = matricula.aluno?.id ?? matricula.alunoId

    if (!alunoId) continue

    const aluno = alunosStore.alunos.find(
      item => Number(item.id) === Number(alunoId)
    )

    if (!aluno) continue

    const anoLectivo = matricula.anoLectivo || ''
    const origemId = matricula.id

    const precoMatricula = Number(matricula.precoAplicado || 0)

    if (precoMatricula > 0) {
      await financeiroStore.adicionarObrigacao({
        alunoId,
        alunoNome: aluno.nomeCompleto || aluno.nome,
        origemId,
        origemTipo: 'matricula',
        categoria: 'Matrícula',
        descricao: `Matrícula ${anoLectivo}`.trim(),
        valorOriginal: precoMatricula,
        desconto: 0,
        vencimento: '',
        anoLectivo,
        matriculaId: matricula.id
      })
    }

    const precoConfirmacao = procurarPrecoConfirmacao(matricula)

    if (precoConfirmacao > 0) {
      await financeiroStore.adicionarObrigacao({
        alunoId,
        alunoNome: aluno.nomeCompleto || aluno.nome,
        origemId,
        origemTipo: 'matricula',
        categoria: 'Confirmação de matrícula',
        descricao: `Confirmação de matrícula ${anoLectivo}`.trim(),
        valorOriginal: precoConfirmacao,
        desconto: 0,
        vencimento: '',
        anoLectivo,
        matriculaId: matricula.id
      })
    }
  }
}

// CARREGAR DADOS
async function carregarDados() {
  carregando.value = true

  try {
    await Promise.all([
      alunosStore.carregarAlunos(),
      matriculasStore.carregarMatriculas(),
      precarioStore.carregarPrecarios(),
      financeiroStore.carregarContasFinanceiras()
    ])

    const resultado = await financeiroStore.carregarObrigacoes()

    if (!resultado?.sucesso) {
      throw new Error(resultado?.mensagem || 'Erro ao carregar obrigações.')
    }

    const pagamentos = await financeiroStore.carregarPagamentosEscolares()

    if (!pagamentos?.sucesso) {
      throw new Error(pagamentos?.mensagem || 'Erro ao carregar pagamentos.')
    }

    await sincronizarObrigacoes()

  } catch (erro) {
    console.error('Erro ao carregar pagamentos escolares:', erro)

    mostrarNotificacao(
      erro.message || 'Não foi possível carregar os dados escolares.',
      'erro'
    )
  } finally {
    carregando.value = false
  }
}

onMounted(carregarDados)

// CALCULOS
const obterDevido = aluno =>
  aluno.obrigacoes.reduce(
    (total, item) => total + Number(item.devido || 0), 0
  )

const obterPago = aluno =>
  aluno.obrigacoes.reduce(
    (total, item) => total + Number(item.pago || 0), 0
  )

const obterSaldo = aluno =>
  Math.max(obterDevido(aluno) - obterPago(aluno), 0)

const obterEstado = obrigacao => financeiroStore.obterEstadoObrigacao(obrigacao)

const obterSituacao = aluno => {
  const obrigacoesEmDivida = aluno.obrigacoes.filter(item =>
    Number(item.pago || 0) < Number(item.devido || 0)
  )

  if (obrigacoesEmDivida.some(item =>
    ['Vencido', 'Parcial vencido'].includes(obterEstado(item))
  )) return 'Vencido'

  const devido = obterDevido(aluno)
  const pago = obterPago(aluno)

  if (devido === 0 || pago === 0) return 'Pendente'
  if (pago < devido) return 'Parcial'
  return 'Pago'
}

const classeEstado = estado => estado.toLowerCase().replaceAll(' ', '-')

function iniciarEdicaoVencimento(obrigacao) {
  obrigacaoEmEdicao.value = obrigacao.id
  dataVencimentoEdicao.value = obrigacao.dataVencimento || obrigacao.vencimento || ''
}

function cancelarEdicaoVencimento() {
  obrigacaoEmEdicao.value = null
  dataVencimentoEdicao.value = ''
}

async function guardarVencimento(obrigacao) {
  if (!dataVencimentoEdicao.value) {
    mostrarNotificacao('Seleccione a data limite desta obrigação.', 'erro')
    return
  }

  guardandoVencimento.value = true
  try {
    const resultado = await financeiroStore.atualizarObrigacao(
      obrigacao.id,
      { vencimento: dataVencimentoEdicao.value }
    )

    if (!resultado?.sucesso) {
      mostrarNotificacao(resultado?.mensagem || 'Não foi possível actualizar o prazo.', 'erro')
      return
    }

    cancelarEdicaoVencimento()
    mostrarNotificacao('Prazo da obrigação actualizado com sucesso.')
  } catch (erro) {
    console.error('Erro ao actualizar prazo:', erro)
    mostrarNotificacao(erro.message || 'Erro ao actualizar o prazo.', 'erro')
  } finally {
    guardandoVencimento.value = false
  }
}

const totalDevido = computed(() =>
  alunos.value.reduce(
    (total, aluno) => total + obterDevido(aluno), 0
  )
)

const totalPago = computed(() =>
  alunos.value.reduce(
    (total, aluno) => total + obterPago(aluno), 0
  )
)

const totalDivida = computed(() =>
  Math.max(totalDevido.value - totalPago.value, 0)
)

const alunosPendentes = computed(() =>
  alunos.value.filter(aluno => obterSaldo(aluno) > 0).length
)

// FILTROS
const classesDisponiveis = computed(() => [
  ...new Set(
    alunos.value
      .map(aluno => aluno.classe)
      .filter(Boolean)
  )
])

const alunosFiltrados = computed(() => {
  return alunos.value.filter(aluno => {
    const termo = pesquisa.value.toLowerCase()

    const correspondePesquisa =
      aluno.nome.toLowerCase().includes(termo) ||
      aluno.processo.toLowerCase().includes(termo)

    const correspondeClasse =
      classeSelecionada.value === 'Todas' ||
      aluno.classe === classeSelecionada.value

    const correspondeSituacao =
      situacaoSelecionada.value === 'Todas' ||
      obterSituacao(aluno) === situacaoSelecionada.value

    return correspondePesquisa &&
      correspondeClasse &&
      correspondeSituacao
  })
})

// HISTORICO DO ALUNO
const historicoPagamentos = computed(() => {
  if (!alunoSelecionado.value) return []

  return alunoSelecionado.value.obrigacoes
    .flatMap(obrigacao =>
      (obrigacao.pagamentos || []).map(pagamento => ({
        ...pagamento,
        descricao: obrigacao.descricao
      }))
    )
    .sort((a, b) =>
      String(b.data).localeCompare(String(a.data))
    )
})

// NOTIFICACOES
let temporizadorNotificacao

const mostrarNotificacao = (mensagem, tipo = 'sucesso') => {
  notificacao.value = mensagem
  tipoNotificacao.value = tipo

  clearTimeout(temporizadorNotificacao)

  temporizadorNotificacao = setTimeout(() => {
    notificacao.value = ''
  }, 3500)
}

// FICHA FINANCEIRA
const abrirFicha = aluno => {
  alunoSelecionado.value = aluno
  mostrarFicha.value = true
  mostrarPagamento.value = false
}

const fecharFicha = () => {
  mostrarFicha.value = false
  mostrarPagamento.value = false
  alunoSelecionado.value = null
  obrigacaoSelecionada.value = null
}

const abrirPagamento = obrigacao => {
  obrigacaoSelecionada.value = obrigacao

  novoPagamento.value = {
    valor: '',
    data: new Date().toISOString().slice(0, 10),
    metodo: 'Numerário',
    referencia: '',
    contaFinanceiraId: ''
  }

  mostrarPagamento.value = true
}

const cancelarPagamento = () => {
  if (processandoPagamento.value) return

  mostrarPagamento.value = false
  obrigacaoSelecionada.value = null
}

// REGISTAR PAGAMENTO ESCOLAR
const confirmarPagamento = async () => {
  if (processandoPagamento.value) return

  if (!obrigacaoSelecionada.value || !alunoSelecionado.value) {
    return
  }

  const valor = Number(novoPagamento.value.valor)

  const saldo =
    Number(obrigacaoSelecionada.value.devido) -
    Number(obrigacaoSelecionada.value.pago)

  if (!Number.isFinite(valor) || valor <= 0) {
    mostrarNotificacao('Introduza um valor válido.', 'erro')
    return
  }

  if (valor > saldo + 0.01) {
    mostrarNotificacao(
      'O valor não pode ser superior à dívida.',
      'erro'
    )
    return
  }

  if (!novoPagamento.value.data || !novoPagamento.value.metodo) {
    mostrarNotificacao(
      'Preencha os campos obrigatórios.',
      'erro'
    )
    return
  }

  if (!novoPagamento.value.contaFinanceiraId) {
    mostrarNotificacao(
      'Seleccione a conta financeira de destino.',
      'erro'
    )
    return
  }

  const contaSelecionada = contasDisponiveis.value.find(
    conta =>
      Number(conta.id) === Number(novoPagamento.value.contaFinanceiraId)
  )

  if (!contaSelecionada) {
    mostrarNotificacao(
      'A conta financeira seleccionada não está activa.',
      'erro'
    )
    return
  }

  processandoPagamento.value = true

  try {
    const resultado = await financeiroStore.registarPagamentoEscolar({
      obrigacaoId: obrigacaoSelecionada.value.id,
      valor,
      data: novoPagamento.value.data,
      metodo: novoPagamento.value.metodo,
      referencia: novoPagamento.value.referencia,
      contaFinanceiraId: Number(novoPagamento.value.contaFinanceiraId)
    })

    if (!resultado?.sucesso) {
      mostrarNotificacao(
        resultado?.mensagem || 'Não foi possível registar o pagamento.',
        'erro'
      )
      return
    }

    const alunoAtualizado = alunos.value.find(
      aluno => Number(aluno.id) === Number(alunoSelecionado.value.id)
    )

    if (alunoAtualizado) {
      alunoSelecionado.value = alunoAtualizado
    }

    mostrarPagamento.value = false
    obrigacaoSelecionada.value = null

    mostrarNotificacao(
      resultado.mensagem || 'Pagamento registado com sucesso.'
    )

  } catch (erro) {
    console.error('Erro ao registar pagamento escolar:', erro)

    mostrarNotificacao(
      erro.message || 'Erro ao registar o pagamento escolar.',
      'erro'
    )
  } finally {
    processandoPagamento.value = false
  }
}

// LIMPAR FILTROS
const limparFiltros = () => {
  pesquisa.value = ''
  classeSelecionada.value = 'Todas'
  situacaoSelecionada.value = 'Todas'
}
</script>

<template>
  <div class="pagamentos-page">

    <!-- NOTIFICAÇÃO -->
    <transition name="notificacao">
      <div
        v-if="notificacao"
        class="notificacao"
        :class="tipoNotificacao"
      >
        <span>{{ notificacao }}</span>
        <button @click="notificacao = ''">×</button>
      </div>
    </transition>

    <!-- CABEÇALHO -->
    <header class="cabecalho">
      <div>
        <button class="voltar" @click="router.push('/pagamentos')">
          <span>←</span> Voltar
        </button>

        <h1>Pagamentos Escolares</h1>
        <p>Controlo das obrigações, pagamentos e dívidas dos alunos.</p>
      </div>

      <div class="icone-header">💳</div>
    </header>

    <!-- RESUMO -->
    <section class="resumo">
      <div class="card-resumo">
        <div class="card-icone azul">📋</div>
        <div>
          <span>Total de obrigações</span>
          <h2>{{ formatarValor(totalDevido) }}</h2>
          <small>Valores previstos</small>
        </div>
      </div>

      <div class="card-resumo">
        <div class="card-icone verde">✓</div>
        <div>
          <span>Total recebido</span>
          <h2>{{ formatarValor(totalPago) }}</h2>
          <small>Pagamentos confirmados</small>
        </div>
      </div>

      <div class="card-resumo">
        <div class="card-icone vermelho">!</div>
        <div>
          <span>Total em dívida</span>
          <h2>{{ formatarValor(totalDivida) }}</h2>
          <small>Valores por liquidar</small>
        </div>
      </div>

      <div class="card-resumo">
        <div class="card-icone laranja">👥</div>
        <div>
          <span>Alunos com dívida</span>
          <h2>{{ alunosPendentes }}</h2>
          <small>Com pagamentos pendentes</small>
        </div>
      </div>
    </section>

    <!-- LISTAGEM -->
    <section class="painel">
      <div class="painel-topo">
        <div>
          <h2>Controlo financeiro dos alunos</h2>
          <p>Consulte as obrigações e a situação financeira de cada aluno.</p>
        </div>

        <span class="contador">
          {{ alunosFiltrados.length }} alunos
        </span>
      </div>

      <!-- FILTROS -->
      <div class="filtros">
        <div class="campo-pesquisa">
          <span>⌕</span>
          <input
            v-model="pesquisa"
            type="text"
            placeholder="Pesquisar por nome ou número de processo..."
          />
        </div>

        <select v-model="classeSelecionada">
          <option value="Todas">Todas as classes</option>
          <option
            v-for="classe in classesDisponiveis"
            :key="classe"
            :value="classe"
          >
            {{ classe }}
          </option>
        </select>

        <select v-model="situacaoSelecionada">
          <option value="Todas">Todas as situações</option>
          <option value="Pago">Pago</option>
          <option value="Parcial">Parcial</option>
          <option value="Vencido">Vencido</option>
          <option value="Pendente">Pendente</option>
        </select>

        <button class="limpar" @click="limparFiltros">
          Limpar
        </button>
      </div>

      <!-- TABELA -->
      <div class="tabela-scroll">
        <table>
          <thead>
            <tr>
              <th>Aluno</th>
              <th>Nº Processo</th>
              <th>Classe / Turma</th>
              <th>Total devido</th>
              <th>Total pago</th>
              <th>Em dívida</th>
              <th>Situação</th>
              <th>Acções</th>
            </tr>
          </thead>

          <tbody>
            <tr v-for="aluno in alunosFiltrados" :key="aluno.id">
              <td>
                <div class="aluno-coluna">
                  <div class="avatar">
                    {{ aluno.nome.charAt(0) }}
                  </div>
                  <strong>{{ aluno.nome }}</strong>
                </div>
              </td>

              <td>{{ aluno.processo }}</td>
              <td>{{ aluno.classe }} / {{ aluno.turma }}</td>
              <td>{{ formatarValor(obterDevido(aluno)) }}</td>

              <td class="verde">
                {{ formatarValor(obterPago(aluno)) }}
              </td>

              <td class="vermelho">
                {{ formatarValor(obterSaldo(aluno)) }}
              </td>

              <td>
                <span
                  class="estado"
                  :class="obterSituacao(aluno).toLowerCase()"
                >
                  {{ obterSituacao(aluno) }}
                </span>
              </td>

              <td>
                <button class="btn-detalhes" @click="abrirFicha(aluno)">
                  Ver detalhes
                </button>
              </td>
            </tr>

            <tr v-if="alunosFiltrados.length === 0">
              <td colspan="8" class="vazio">
                Nenhum aluno encontrado.
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>

    <!-- MODAL DA FICHA FINANCEIRA -->
    <div
      v-if="mostrarFicha && alunoSelecionado"
      class="modal-fundo"
      @click.self="fecharFicha"
    >
      <div class="modal ficha-modal">

        <div class="modal-cabecalho">
          <div>
            <h2>Ficha financeira</h2>
            <p>Informações financeiras do aluno</p>
          </div>

          <button class="fechar" @click="fecharFicha">×</button>
        </div>

        <!-- IDENTIFICAÇÃO -->
        <div class="identificacao">
          <div class="avatar grande">
            {{ alunoSelecionado.nome.charAt(0) }}
          </div>

          <div>
            <h3>{{ alunoSelecionado.nome }}</h3>
            <p>
              {{ alunoSelecionado.processo }} ·
              {{ alunoSelecionado.classe }} ·
              Turma {{ alunoSelecionado.turma }}
            </p>
          </div>
        </div>

        <!-- RESUMO DO ALUNO -->
        <div class="aluno-resumo">
          <div>
            <span>Total devido</span>
            <strong>{{ formatarValor(obterDevido(alunoSelecionado)) }}</strong>
          </div>

          <div>
            <span>Total pago</span>
            <strong class="verde">
              {{ formatarValor(obterPago(alunoSelecionado)) }}
            </strong>
          </div>

          <div>
            <span>Saldo em dívida</span>
            <strong class="vermelho">
              {{ formatarValor(obterSaldo(alunoSelecionado)) }}
            </strong>
          </div>
        </div>

        <!-- OBRIGAÇÕES -->
        <section class="obrigacoes">
          <div class="secao-titulo">
            <div>
              <h3>Obrigações escolares</h3>
              <p>Valores devidos pelo aluno.</p>
            </div>
          </div>

          <div
            v-for="obrigacao in alunoSelecionado.obrigacoes"
            :key="obrigacao.id"
            class="obrigacao-card"
          >
            <div class="obrigacao-info">
              <div>
                <h4>{{ obrigacao.descricao }}</h4>
                <span>{{ obrigacao.categoria }}</span>
              </div>

              <span class="estado" :class="classeEstado(obterEstado(obrigacao))">
                {{ obterEstado(obrigacao) }}
              </span>
            </div>

            <div class="valores-obrigacao">
              <div>
                <span>Devido</span>
                <strong>{{ formatarValor(obrigacao.devido) }}</strong>
              </div>

              <div>
                <span>Pago</span>
                <strong class="verde">
                  {{ formatarValor(obrigacao.pago) }}
                </strong>
              </div>

              <div>
                <span>Em falta</span>
                <strong class="vermelho">
                  {{ formatarValor(obrigacao.devido - obrigacao.pago) }}
                </strong>
              </div>
            </div>

            <div class="barra-progresso">
              <div
                :style="{
                  width: `${Math.min(
                    (obrigacao.pago / obrigacao.devido) * 100,
                    100
                  )}%`
                }"
              ></div>
            </div>

            <div class="prazo-obrigacao">
              <div>
                <small>Prazo de pagamento</small>
                <strong>{{ formatarData(obrigacao.dataVencimento || obrigacao.vencimento) === '—' ? 'Sem prazo definido' : formatarData(obrigacao.dataVencimento || obrigacao.vencimento) }}</strong>
                <small
                  v-if="financeiroStore.obterDiasEmAtraso(obrigacao) > 0"
                  class="aviso-atraso"
                >
                  Em atraso há {{ financeiroStore.obterDiasEmAtraso(obrigacao) }} dia(s)
                </small>
              </div>

              <button
                class="btn-prazo"
                @click="iniciarEdicaoVencimento(obrigacao)"
              >
                {{ obrigacao.dataVencimento || obrigacao.vencimento ? 'Alterar prazo' : 'Definir prazo' }}
              </button>
            </div>

            <div v-if="obrigacaoEmEdicao === obrigacao.id" class="editar-prazo">
              <div class="campo">
                <label>Data limite de pagamento *</label>
                <input v-model="dataVencimentoEdicao" type="date" required />
              </div>
              <div class="form-accoes">
                <button type="button" class="btn-cancelar" @click="cancelarEdicaoVencimento" :disabled="guardandoVencimento">Cancelar</button>
                <button type="button" class="btn-confirmar" @click="guardarVencimento(obrigacao)" :disabled="guardandoVencimento">
                  {{ guardandoVencimento ? 'A guardar...' : 'Guardar prazo' }}
                </button>
              </div>
            </div>

            <div class="obrigacao-rodape">
              <small>Saldo: {{ formatarValor(Math.max(obrigacao.devido - obrigacao.pago, 0)) }}</small>
              <button
                v-if="obrigacao.pago < obrigacao.devido"
                class="btn-pagar"
                @click="abrirPagamento(obrigacao)"
              >
                + Registar pagamento
              </button>
            </div>
          </div>
        </section>

        <!-- HISTÓRICO -->
        <section class="historico">
          <div class="secao-titulo">
            <div>
              <h3>Histórico de pagamentos</h3>
              <p>Todos os pagamentos efectuados pelo aluno.</p>
            </div>

            <span class="contador">
              {{ historicoPagamentos.length }} registos
            </span>
          </div>

          <div v-if="historicoPagamentos.length === 0" class="historico-vazio">
            Ainda não existem pagamentos registados para este aluno.
          </div>

          <div v-else class="tabela-scroll">
            <table>
              <thead>
                <tr>
                  <th>Data</th>
                  <th>Obrigação</th>
                  <th>Valor pago</th>
                  <th>Método</th>
                  <th>Referência</th>
                </tr>
              </thead>

              <tbody>
                <tr
                  v-for="(pagamento, index) in historicoPagamentos"
                  :key="index"
                >
                  <td>{{ formatarData(pagamento.data) }}</td>
                  <td>{{ pagamento.descricao }}</td>
                  <td class="verde">
                    {{ formatarValor(pagamento.valor) }}
                  </td>
                  <td>{{ pagamento.metodo }}</td>
                  <td>{{ pagamento.referencia || '—' }}</td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>

        <!-- FORMULÁRIO DE PAGAMENTO -->
        <section v-if="mostrarPagamento" class="pagamento-form">

          <div class="form-titulo">
            <div>
              <h3>Registar pagamento</h3>
              <p>{{ obrigacaoSelecionada?.descricao }}</p>
            </div>

            <button
              class="fechar"
              @click="cancelarPagamento"
              :disabled="processandoPagamento"
            >
              ×
            </button>
          </div>

          <div class="saldo-aviso">
            <span>Saldo por liquidar</span>
            <strong>
              {{
                formatarValor(
                  obrigacaoSelecionada.devido -
                  obrigacaoSelecionada.pago
                )
              }}
            </strong>
          </div>

          <form @submit.prevent="confirmarPagamento">
            <div class="form-grid">

              <div class="campo">
                <label>Valor a pagar (Kz) *</label>
                <input
                  v-model="novoPagamento.valor"
                  type="number"
                  min="1"
                  :max="
                    obrigacaoSelecionada.devido -
                    obrigacaoSelecionada.pago
                  "
                  placeholder="Introduza o valor"
                  required
                />
              </div>

              <div class="campo">
                <label>Data do pagamento *</label>
                <input
                  v-model="novoPagamento.data"
                  type="date"
                  required
                />
              </div>

              <div class="campo">
                <label>Método de pagamento *</label>
                <select v-model="novoPagamento.metodo" required>
                  <option value="Numerário">Numerário</option>
                  <option value="Multicaixa">Multicaixa</option>
                  <option value="Transferência">Transferência</option>
                  <option value="Depósito bancário">Depósito bancário</option>
                </select>
              </div>

              <div class="campo">
                <label>Conta financeira de destino *</label>

                <select
                  v-model="novoPagamento.contaFinanceiraId"
                  required
                >
                  <option value="" disabled>
                    Seleccione a conta de destino
                  </option>

                  <option
                    v-for="conta in contasDisponiveis"
                    :key="conta.id"
                    :value="String(conta.id)"
                  >
                    {{ conta.nome }} — Saldo:
                    {{ formatarValor(conta.saldoActual) }}
                  </option>
                </select>

                <small
                  v-if="contasDisponiveis.length === 0"
                  class="aviso-conta"
                >
                  Não existem contas financeiras activas.
                </small>
              </div>

              <div class="campo">
                <label>Referência</label>
                <input
                  v-model="novoPagamento.referencia"
                  type="text"
                  placeholder="Número de referência"
                />
              </div>

            </div>

            <div class="form-accoes">
              <button
                type="button"
                class="btn-cancelar"
                @click="cancelarPagamento"
                :disabled="processandoPagamento"
              >
                Cancelar
              </button>

              <button
                type="submit"
                class="btn-confirmar"
                :disabled="processandoPagamento || contasDisponiveis.length === 0"
              >
                {{
                  processandoPagamento
                    ? 'A registar pagamento...'
                    : 'Confirmar pagamento'
                }}
              </button>
            </div>
          </form>
        </section>

      </div>
    </div>

  </div>
</template>

<style scoped>
.pagamentos-page {
  min-height: 100vh;
  padding: 65px 28px 35px;
  background: #f5f7fb;
  color: #172b4d;
}

.cabecalho {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
}

.voltar {
  border: none;
  background: transparent;
  color: #315cbb;
  font-size: 13px;
  cursor: pointer;
  margin-bottom: 12px;
}

.voltar span {
  font-size: 18px;
  margin-right: 5px;
}

.cabecalho h1 {
  font-size: 25px;
  margin: 0 0 7px;
  font-weight: 700;
}

.cabecalho p {
  color: #8290a5;
  font-size: 13px;
  margin: 0;
}

.icone-header {
  width: 52px;
  height: 52px;
  display: grid;
  place-items: center;
  border-radius: 14px;
  background: #e9efff;
  font-size: 24px;
}

.resumo {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 22px;
}

.card-resumo {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 20px;
  background: white;
  border: 1px solid #e9edf4;
  border-radius: 12px;
}

.card-icone {
  width: 43px;
  height: 43px;
  border-radius: 11px;
  display: grid;
  place-items: center;
  font-size: 19px;
  flex-shrink: 0;
}

.azul {
  background: #e9efff;
  color: #315cbb;
}

.verde {
  color: #15945b !important;
}

.card-icone.verde {
  background: #e3f7ed;
}

.vermelho {
  color: #dc4d4d !important;
}

.card-icone.vermelho {
  background: #ffeded;
}

.laranja {
  color: #d88a25;
}

.card-icone.laranja {
  background: #fff3df;
}

.card-resumo span {
  display: block;
  color: #8290a5;
  font-size: 11px;
  margin-bottom: 6px;
}

.card-resumo h2 {
  font-size: 18px;
  margin: 0 0 5px;
  font-weight: 700;
}

.card-resumo small {
  color: #a1aaba;
  font-size: 10px;
}

.painel {
  background: white;
  border: 1px solid #e9edf4;
  border-radius: 13px;
  padding: 22px;
}

.painel-topo {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.painel-topo h2 {
  font-size: 17px;
  margin: 0 0 6px;
}

.painel-topo p {
  color: #8995a8;
  font-size: 12px;
  margin: 0;
}

.contador {
  background: #edf2ff;
  color: #315cbb;
  padding: 7px 11px;
  border-radius: 20px;
  font-size: 11px;
  white-space: nowrap;
}

.filtros {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.campo-pesquisa {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 0 12px;
  border: 1px solid #e4e9f1;
  border-radius: 8px;
}

.campo-pesquisa span {
  color: #8b99ad;
  font-size: 20px;
}

.campo-pesquisa input {
  width: 100%;
  border: none;
  outline: none;
  padding: 11px 0;
  font-size: 12px;
}

.filtros select {
  min-width: 145px;
  padding: 10px;
  border: 1px solid #e4e9f1;
  border-radius: 8px;
  color: #53647c;
  outline: none;
  background: white;
  font-size: 12px;
}

.limpar {
  border: none;
  background: #f0f3f8;
  color: #53647c;
  padding: 0 15px;
  border-radius: 8px;
  cursor: pointer;
  font-size: 12px;
}

.tabela-scroll {
  width: 100%;
  overflow-x: auto;
}

table {
  width: 100%;
  border-collapse: collapse;
  white-space: nowrap;
}

thead {
  background: #f7f9fc;
}

th {
  padding: 13px 12px;
  text-align: left;
  color: #8491a5;
  font-size: 10px;
  font-weight: 600;
}

td {
  padding: 14px 12px;
  border-bottom: 1px solid #edf0f5;
  font-size: 11px;
  color: #53647c;
}

.aluno-coluna {
  display: flex;
  align-items: center;
  gap: 9px;
}

.aluno-coluna strong {
  color: #263b5b;
  font-size: 11px;
}

.avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  background: #e9efff;
  color: #315cbb;
  font-weight: 700;
  flex-shrink: 0;
}

.avatar.grande {
  width: 48px;
  height: 48px;
  font-size: 18px;
}

.estado {
  display: inline-block;
  padding: 5px 9px;
  border-radius: 20px;
  font-size: 10px;
  font-weight: 600;
}

.estado.pago {
  color: #15945b;
  background: #e3f7ed;
}

.estado.parcial {
  color: #c48620;
  background: #fff4df;
}

.estado.pendente {
  color: #d64c4c;
  background: #ffeded;
}

.btn-detalhes {
  border: none;
  background: #edf2ff;
  color: #315cbb;
  padding: 8px 11px;
  border-radius: 6px;
  font-size: 10px;
  cursor: pointer;
}

.vazio {
  text-align: center;
  padding: 30px;
  color: #9aa5b5;
}

/* MODAL */
.modal-fundo {
  position: fixed;
  inset: 0;
  z-index: 1000;
  background: rgba(16, 30, 53, .55);
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
}

.modal {
  width: 100%;
  max-width: 900px;
  max-height: 92vh;
  overflow-y: auto;
  background: white;
  border-radius: 15px;
  padding: 25px;
  box-shadow: 0 15px 50px rgba(0, 0, 0, .15);
}

.modal-cabecalho,
.form-titulo {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.modal-cabecalho h2 {
  margin: 0 0 6px;
  font-size: 20px;
}

.modal-cabecalho p,
.form-titulo p {
  margin: 0;
  color: #8995a8;
  font-size: 12px;
}

.fechar {
  border: none;
  background: #f0f3f8;
  width: 30px;
  height: 30px;
  border-radius: 7px;
  font-size: 20px;
  cursor: pointer;
  color: #687991;
}

.fechar:disabled {
  opacity: .5;
  cursor: not-allowed;
}

.identificacao {
  display: flex;
  align-items: center;
  gap: 13px;
  margin: 24px 0;
  padding: 17px;
  background: #f7f9fc;
  border-radius: 10px;
}

.identificacao h3 {
  margin: 0 0 5px;
  font-size: 15px;
}

.identificacao p {
  margin: 0;
  color: #8995a8;
  font-size: 11px;
}

.aluno-resumo {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  margin-bottom: 25px;
}

.aluno-resumo > div {
  padding: 15px;
  border: 1px solid #e9edf4;
  border-radius: 9px;
}

.aluno-resumo span,
.valores-obrigacao span {
  display: block;
  color: #8995a8;
  font-size: 10px;
  margin-bottom: 7px;
}

.aluno-resumo strong {
  font-size: 15px;
}

.secao-titulo {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.secao-titulo h3 {
  font-size: 15px;
  margin: 0 0 5px;
}

.secao-titulo p {
  font-size: 11px;
  color: #8995a8;
  margin: 0;
}

.obrigacao-card {
  padding: 16px;
  border: 1px solid #e9edf4;
  border-radius: 10px;
  margin-bottom: 12px;
}

.obrigacao-info,
.obrigacao-rodape {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
}

.obrigacao-info h4 {
  font-size: 12px;
  margin: 0 0 5px;
}

.obrigacao-info > div > span {
  font-size: 10px;
  color: #8995a8;
}

.valores-obrigacao {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  margin: 17px 0 12px;
}

.valores-obrigacao strong {
  font-size: 12px;
}

.barra-progresso {
  height: 6px;
  background: #edf0f5;
  border-radius: 10px;
  overflow: hidden;
  margin-bottom: 13px;
}

.barra-progresso div {
  height: 100%;
  background: #15945b;
  border-radius: 10px;
}

.obrigacao-rodape small {
  color: #8995a8;
  font-size: 10px;
}

.btn-pagar {
  border: none;
  background: #edf2ff;
  color: #315cbb;
  padding: 8px 11px;
  border-radius: 6px;
  font-size: 10px;
  cursor: pointer;
}


.prazo-obrigacao {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  padding: 12px;
  margin: 10px 0 12px;
  background: #f7f9fc;
  border-radius: 8px;
}

.prazo-obrigacao small,
.prazo-obrigacao strong {
  display: block;
}

.prazo-obrigacao small {
  color: #8995a8;
  font-size: 10px;
  margin-bottom: 4px;
}

.prazo-obrigacao strong {
  color: #263b5b;
  font-size: 12px;
}

.prazo-obrigacao .aviso-atraso {
  color: #dc4d4d;
  margin-top: 5px;
  font-weight: 600;
}

.btn-prazo {
  border: 1px solid #dce5f8;
  background: white;
  color: #315cbb;
  padding: 8px 11px;
  border-radius: 6px;
  font-size: 10px;
  cursor: pointer;
  white-space: nowrap;
}

.editar-prazo {
  padding: 13px;
  margin-bottom: 12px;
  border: 1px solid #dce5f8;
  border-radius: 8px;
  background: #f9fbff;
}

.estado.vencido,
.estado.parcial-vencido {
  color: #c0392b;
  background: #ffe5e1;
}

.historico {
  margin-top: 27px;
}

.historico-vazio {
  padding: 20px;
  background: #f7f9fc;
  border-radius: 9px;
  color: #8491a5;
  font-size: 12px;
  text-align: center;
}

.historico table {
  min-width: 600px;
}

/* FORMULÁRIO */
.pagamento-form {
  margin-top: 25px;
  padding: 20px;
  border: 1px solid #dce5f8;
  border-radius: 11px;
  background: #f9fbff;
}

.form-titulo {
  margin-bottom: 18px;
}

.form-titulo h3 {
  margin: 0 0 5px;
  font-size: 15px;
}

.saldo-aviso {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 13px;
  background: #edf2ff;
  border-radius: 8px;
  margin-bottom: 17px;
  font-size: 11px;
  color: #53647c;
}

.saldo-aviso strong {
  color: #315cbb;
  font-size: 14px;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.campo label {
  display: block;
  font-size: 11px;
  color: #53647c;
  margin-bottom: 7px;
}

.campo input,
.campo select {
  width: 100%;
  padding: 11px;
  border: 1px solid #e0e6ef;
  border-radius: 7px;
  outline: none;
  background: white;
  font-size: 12px;
  color: #263b5b;
  box-sizing: border-box;
}

.campo input:focus,
.campo select:focus {
  border-color: #315cbb;
}

.aviso-conta {
  display: block;
  color: #dc4d4d;
  font-size: 10px;
  margin-top: 6px;
}

.form-accoes {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
}

.btn-cancelar,
.btn-confirmar {
  padding: 10px 16px;
  border-radius: 7px;
  border: none;
  cursor: pointer;
  font-size: 11px;
}

.btn-cancelar {
  background: #edf0f5;
  color: #53647c;
}

.btn-confirmar {
  background: #1c3970;
  color: white;
}

.btn-confirmar:disabled,
.btn-cancelar:disabled {
  opacity: .6;
  cursor: not-allowed;
}

/* NOTIFICAÇÕES */
.notificacao {
  position: fixed;
  top: 22px;
  right: 25px;
  z-index: 2000;
  padding: 14px 18px;
  border-radius: 9px;
  display: flex;
  align-items: center;
  gap: 20px;
  color: white;
  font-size: 12px;
  box-shadow: 0 8px 25px rgba(0, 0, 0, .15);
}

.notificacao.sucesso {
  background: #15945b;
}

.notificacao.erro {
  background: #dc4d4d;
}

.notificacao button {
  border: none;
  background: transparent;
  color: white;
  font-size: 18px;
  cursor: pointer;
}

.notificacao-enter-active,
.notificacao-leave-active {
  transition: all .25s ease;
}

.notificacao-enter-from,
.notificacao-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

/* RESPONSIVIDADE */
@media(max-width: 1100px) {
  .resumo {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media(max-width: 750px) {
  .pagamentos-page {
    padding: 65px 15px 25px;
  }

  .filtros {
    flex-wrap: wrap;
  }

  .campo-pesquisa {
    flex-basis: 100%;
  }

  .filtros select {
    flex: 1;
  }

  .aluno-resumo {
    grid-template-columns: 1fr 1fr;
  }

  .form-grid {
    grid-template-columns: 1fr;
  }

  .modal {
    padding: 18px;
  }
}

@media(max-width: 480px) {
  .resumo {
    grid-template-columns: 1fr;
  }

  .cabecalho h1 {
    font-size: 21px;
  }

  .aluno-resumo {
    grid-template-columns: 1fr;
  }

  .valores-obrigacao {
    grid-template-columns: 1fr;
  }

  .obrigacao-rodape {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
