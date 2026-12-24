

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import api from '../services/api.js'
import { usePrecarioStore } from '../stores/precario'
import Notificacao from '../components/Notificacao.vue'

const precarioStore = usePrecarioStore()

const notificacao = ref(null)
const cursos = ref([])

const servicos = computed(() => precarioStore.precarios)

const carregandoCursos = ref(false)

const pesquisa = ref('')
const filtroNivel = ref('Todos')
const filtroCategoria = ref('Todas')
const filtroEstado = ref('Todos')

const mostrarFormulario = ref(false)
const mostrarFicha = ref(false)
const mostrarConfirmacao = ref(false)

const servicoSelecionado = ref(null)
const servicoEmEdicao = ref(null)
const idParaEliminar = ref(null)

const categorias = [
  'Serviços académicos',
  'Documentação',
  'Produtos escolares',
  'Actividades e serviços adicionais'
]

const periodicidades = [
  'Único',
  'Mensal',
  'Trimestral',
  'Semestral',
  'Anual'
]

const niveis = ['Primário', 'I Ciclo', 'II Ciclo']

const classesPorNivel = {
  'Primário': [
    '1ª Classe', '2ª Classe', '3ª Classe',
    '4ª Classe', '5ª Classe', '6ª Classe'
  ],
  'I Ciclo': [
    '7ª Classe', '8ª Classe', '9ª Classe'
  ],
  'II Ciclo': [
    '10ª Classe', '11ª Classe',
    '12ª Classe', '13ª Classe'
  ]
}

const formularioInicial = () => ({
  nome: '',
  categoria: '',
  descricao: '',
  nivelEnsino: '',
  abrangencia: 'nivel',
  classe: '',
  cursoId: '',
  valor: '',
  periodicidade: 'Único',
  ativo: true
})

const formulario = ref(formularioInicial())

const classesDisponiveis = computed(() => {
  return classesPorNivel[formulario.value.nivelEnsino] || []
})

const cursosDisponiveis = computed(() => {
  return cursos.value.filter(curso => curso.ativo !== false)
})

const exigeClasse = computed(() => {
  return ['classe', 'classe_curso'].includes(formulario.value.abrangencia)
})

const exigeCurso = computed(() => {
  return ['curso', 'classe_curso'].includes(formulario.value.abrangencia)
})

const servicosFiltrados = computed(() => {
  const termo = pesquisa.value.trim().toLowerCase()

  return servicos.value.filter(servico => {
    const correspondePesquisa =
      !termo ||
      (servico.nome || '').toLowerCase().includes(termo) ||
      (servico.codigo || '').toLowerCase().includes(termo) ||
      (servico.categoria || '').toLowerCase().includes(termo) ||
      (servico.classe || '').toLowerCase().includes(termo) ||
      (servico.nivelEnsino || '').toLowerCase().includes(termo) ||
      (servico.cursoNome || '').toLowerCase().includes(termo)

    const correspondeNivel =
      filtroNivel.value === 'Todos' ||
      servico.nivelEnsino === filtroNivel.value

    const correspondeCategoria =
      filtroCategoria.value === 'Todas' ||
      servico.categoria === filtroCategoria.value

    const correspondeEstado =
      filtroEstado.value === 'Todos' ||
      (filtroEstado.value === 'Activos' && servico.ativo) ||
      (filtroEstado.value === 'Inactivos' && !servico.ativo)

    return (
      correspondePesquisa &&
      correspondeNivel &&
      correspondeCategoria &&
      correspondeEstado
    )
  })
})

const totalServicos = computed(() => servicos.value.length)

const totalAtivos = computed(() =>
  servicos.value.filter(servico => servico.ativo).length
)

const totalInativos = computed(() =>
  servicos.value.filter(servico => !servico.ativo).length
)

const totalCategorias = computed(() =>
  new Set(servicos.value.map(servico => servico.categoria)).size
)

function notificar(mensagem, tipo = 'sucesso') {
  notificacao.value?.notificar(mensagem, tipo)
}

function mensagemErro(erro, alternativa) {
  return (
    erro?.response?.data?.message ||
    erro?.response?.data?.error ||
    erro?.message ||
    alternativa
  )
}

function formatarValor(valor) {
  return new Intl.NumberFormat('pt-AO', {
    maximumFractionDigits: 2
  }).format(Number(valor || 0)) + ' Kz'
}

function formatarData(data) {
  if (!data) return '—'

  return new Date(data).toLocaleString('pt-AO', {
    dateStyle: 'short',
    timeStyle: 'short'
  })
}

function nomeDoCurso(cursoId) {
  const curso = cursos.value.find(
    item => String(item.id) === String(cursoId)
  )

  return curso?.nome || 'Curso não encontrado'
}

function obterAbrangencia(servico) {
  const partes = [servico.nivelEnsino]

  if (servico.classe) partes.push(servico.classe)
  if (servico.cursoNome) partes.push(servico.cursoNome)

  return partes.join(' • ')
}

async function carregarCursos() {
  carregandoCursos.value = true

  try {
    const resposta = await api.get('/cursos')
    cursos.value = Array.isArray(resposta.data) ? resposta.data : []
  } catch (erro) {
    console.error('Erro ao carregar cursos:', erro)
    notificar(
      'Não foi possível carregar os cursos. Verifica a ligação à API.',
      'erro'
    )
  } finally {
    carregandoCursos.value = false
  }
}

async function carregarServicos() {
  try {
    await precarioStore.carregarPrecarios()
  } catch (erro) {
    console.error('Erro ao carregar preçário:', erro)
    notificar(
      mensagemErro(erro, 'Não foi possível carregar o preçário.'),
      'erro'
    )
  }
}

function abrirNovoFormulario() {
  servicoEmEdicao.value = null
  formulario.value = formularioInicial()
  mostrarFormulario.value = true
}

function abrirEdicao(servico) {
  servicoEmEdicao.value = servico.id

  formulario.value = {
    nome: servico.nome || '',
    categoria: servico.categoria || '',
    descricao: servico.descricao || '',
    nivelEnsino: servico.nivelEnsino || '',
    abrangencia: servico.abrangencia || 'nivel',
    classe: servico.classe || '',
    cursoId: servico.cursoId ? String(servico.cursoId) : '',
    valor: servico.valor,
    periodicidade: servico.periodicidade || 'Único',
    ativo: servico.ativo !== false
  }

  mostrarFicha.value = false
  mostrarFormulario.value = true
}

function fecharFormulario() {
  mostrarFormulario.value = false
  servicoEmEdicao.value = null
  formulario.value = formularioInicial()
}

function validarFormulario() {
  const dados = formulario.value

  if (!dados.nome.trim()) {
    notificar('Informe o nome do serviço ou produto.', 'erro')
    return false
  }

  if (!dados.categoria) {
    notificar('Seleccione uma categoria.', 'erro')
    return false
  }

  if (!dados.nivelEnsino) {
    notificar('Seleccione o nível de ensino.', 'erro')
    return false
  }

  if (exigeClasse.value && !dados.classe) {
    notificar('Seleccione a classe correspondente.', 'erro')
    return false
  }

  if (exigeCurso.value && !dados.cursoId) {
    notificar('Seleccione o curso correspondente.', 'erro')
    return false
  }

  if (
    exigeCurso.value &&
    dados.nivelEnsino !== 'II Ciclo'
  ) {
    notificar(
      'A selecção de curso só está disponível para o II Ciclo.',
      'erro'
    )
    return false
  }

  if (
    dados.valor === '' ||
    !Number.isFinite(Number(dados.valor)) ||
    Number(dados.valor) <= 0
  ) {
    notificar('Informe um preço válido, superior a zero.', 'erro')
    return false
  }

  return true
}

async function guardarServico() {
  if (!validarFormulario()) return

  const dados = formulario.value

  const curso = exigeCurso.value
    ? cursos.value.find(
        item => String(item.id) === String(dados.cursoId)
      )
    : null

  const dadosServico = {
    nome: dados.nome.trim(),
    categoria: dados.categoria,
    descricao: dados.descricao.trim(),
    nivelEnsino: dados.nivelEnsino,
    abrangencia: dados.abrangencia,
    classe: exigeClasse.value ? dados.classe : '',
    cursoId: exigeCurso.value ? Number(dados.cursoId) : null,
    cursoNome: curso?.nome || '',
    valor: Number(dados.valor),
    periodicidade: dados.periodicidade,
    ativo: dados.ativo
  }

  try {
    if (servicoEmEdicao.value) {
      const id = servicoEmEdicao.value

      const existente = servicos.value.find(
        item => String(item.id) === String(id)
      )

      if (!existente) {
        notificar('O registo seleccionado já não existe.', 'erro')
        return
      }

      await precarioStore.atualizarPrecario(id, dadosServico)

      servicoSelecionado.value = servicos.value.find(
        item => String(item.id) === String(id)
      ) || null

      notificar('Serviço actualizado com sucesso!')
    } else {
      await precarioStore.adicionarPrecario(dadosServico)

      notificar('Serviço adicionado com sucesso!')
    }

    fecharFormulario()
  } catch (erro) {
    console.error('Erro ao guardar serviço:', erro)

    notificar(
      mensagemErro(erro, 'Não foi possível guardar o serviço.'),
      'erro'
    )
  }
}

function abrirFicha(servico) {
  servicoSelecionado.value = servico
  mostrarFicha.value = true
}

function confirmarEliminacao(servico) {
  idParaEliminar.value = servico.id
  mostrarConfirmacao.value = true
}

async function eliminarServico() {
  if (!idParaEliminar.value) return

  try {
    await precarioStore.eliminarPrecario(idParaEliminar.value)

    mostrarConfirmacao.value = false
    mostrarFicha.value = false
    servicoSelecionado.value = null
    idParaEliminar.value = null

    notificar('Registo eliminado com sucesso.')
  } catch (erro) {
    console.error('Erro ao eliminar serviço:', erro)

    notificar(
      mensagemErro(erro, 'Não foi possível eliminar o registo.'),
      'erro'
    )
  }
}

async function alternarEstado(servico) {
  try {
    await precarioStore.alternarEstado(servico.id)

    if (
      servicoSelecionado.value &&
      String(servicoSelecionado.value.id) === String(servico.id)
    ) {
      servicoSelecionado.value = servicos.value.find(
        item => String(item.id) === String(servico.id)
      ) || null
    }

    const actualizado = servicos.value.find(
      item => String(item.id) === String(servico.id)
    )

    notificar(
      actualizado?.ativo
        ? 'Serviço activado com sucesso.'
        : 'Serviço desactivado com sucesso.'
    )
  } catch (erro) {
    console.error('Erro ao alterar estado:', erro)

    notificar(
      mensagemErro(erro, 'Não foi possível alterar o estado do serviço.'),
      'erro'
    )
  }
}

watch(
  () => formulario.value.nivelEnsino,
  (novoNivel, nivelAnterior) => {
    if (novoNivel !== nivelAnterior) {
      formulario.value.classe = ''
      formulario.value.cursoId = ''

      if (
        novoNivel !== 'II Ciclo' &&
        ['curso', 'classe_curso'].includes(formulario.value.abrangencia)
      ) {
        formulario.value.abrangencia = 'nivel'
      }
    }
  }
)

watch(
  () => formulario.value.abrangencia,
  (novaAbrangencia, anterior) => {
    if (novaAbrangencia !== anterior) {
      if (!['classe', 'classe_curso'].includes(novaAbrangencia)) {
        formulario.value.classe = ''
      }

      if (!['curso', 'classe_curso'].includes(novaAbrangencia)) {
        formulario.value.cursoId = ''
      }
    }
  }
)

onMounted(async () => {
  await Promise.all([
    carregarServicos(),
    carregarCursos()
  ])
})
</script>


<template>
  <div class="min-h-screen bg-slate-50 p-4 md:p-6">
    <Notificacao ref="notificacao" />

    <!-- Cabeçalho -->
    <div class="mb-7 flex flex-col justify-between gap-4 md:flex-row md:items-center">
      <div>
        <p class="mb-1 text-sm font-semibold text-[#70a99f]">
          GESTÃO FINANCEIRA
        </p>
        <h1 class="text-2xl font-bold text-[#193e53] md:text-3xl">
          Gestão do Preçário
        </h1>
        <p class="mt-1 text-sm text-slate-500">
          Gere os preços dos serviços e produtos por nível, classe e curso.
        </p>
      </div>

      <button
        @click="abrirNovoFormulario"
        class="flex items-center justify-center gap-2 rounded-xl bg-[#193e53] px-5 py-3 text-sm font-semibold text-white shadow-sm transition hover:bg-[#24566f]"
      >
        <span class="text-lg">＋</span>
        Novo serviço / produto
      </button>
    </div>

    <!-- Resumo -->
    <div class="mb-7 grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">
      <div class="rounded-2xl border border-slate-100 bg-white p-5 shadow-sm">
        <div class="flex items-center justify-between">
          <p class="text-sm font-medium text-slate-500">Total de registos</p>
          <span class="rounded-xl bg-blue-50 px-3 py-2 text-xl">📋</span>
        </div>
        <p class="mt-3 text-3xl font-bold text-[#193e53]">{{ totalServicos }}</p>
        <p class="mt-1 text-xs text-slate-400">Serviços e produtos cadastrados</p>
      </div>

      <div class="rounded-2xl border border-slate-100 bg-white p-5 shadow-sm">
        <div class="flex items-center justify-between">
          <p class="text-sm font-medium text-slate-500">Registos activos</p>
          <span class="rounded-xl bg-emerald-50 px-3 py-2 text-xl">✓</span>
        </div>
        <p class="mt-3 text-3xl font-bold text-emerald-600">{{ totalAtivos }}</p>
        <p class="mt-1 text-xs text-slate-400">Disponíveis para utilização</p>
      </div>

      <div class="rounded-2xl border border-slate-100 bg-white p-5 shadow-sm">
        <div class="flex items-center justify-between">
          <p class="text-sm font-medium text-slate-500">Registos inactivos</p>
          <span class="rounded-xl bg-rose-50 px-3 py-2 text-xl">⊘</span>
        </div>
        <p class="mt-3 text-3xl font-bold text-rose-500">{{ totalInativos }}</p>
        <p class="mt-1 text-xs text-slate-400">Temporariamente indisponíveis</p>
      </div>

      <div class="rounded-2xl border border-slate-100 bg-white p-5 shadow-sm">
        <div class="flex items-center justify-between">
          <p class="text-sm font-medium text-slate-500">Categorias utilizadas</p>
          <span class="rounded-xl bg-amber-50 px-3 py-2 text-xl">▦</span>
        </div>
        <p class="mt-3 text-3xl font-bold text-amber-600">{{ totalCategorias }}</p>
        <p class="mt-1 text-xs text-slate-400">Categorias com registos</p>
      </div>
    </div>

    <!-- Informação -->
    <div class="mb-6 flex gap-3 rounded-xl border border-[#d8ebe7] bg-[#f0f8f6] p-4">
      <span class="text-xl">ℹ️</span>
      <div>
        <p class="text-sm font-semibold text-[#193e53]">
          Preços associados ao enquadramento escolar
        </p>
        <p class="mt-1 text-xs leading-5 text-slate-600">
          Cada registo deve estar associado a um nível de ensino. Pode ainda
          especificar uma classe e um curso, quando aplicável. Para o mesmo
          serviço, crie registos separados quando os preços forem diferentes.
        </p>
      </div>
    </div>

    <!-- Filtros -->
    <div class="mb-5 rounded-2xl border border-slate-100 bg-white p-4 shadow-sm">
      <div class="grid grid-cols-1 gap-3 md:grid-cols-2 xl:grid-cols-4">
        <div class="relative">
          <label class="mb-1.5 block text-xs font-semibold text-slate-600">
            Pesquisar
          </label>
          <input
            v-model="pesquisa"
            type="text"
            placeholder="Nome, código, classe ou curso..."
            class="w-full rounded-xl border border-slate-200 bg-slate-50 px-4 py-3 text-sm outline-none transition focus:border-[#70cfc3] focus:bg-white"
          />
        </div>

        <div>
          <label class="mb-1.5 block text-xs font-semibold text-slate-600">
            Nível de ensino
          </label>
          <select
            v-model="filtroNivel"
            class="w-full rounded-xl border border-slate-200 bg-slate-50 px-4 py-3 text-sm outline-none focus:border-[#70cfc3]"
          >
            <option value="Todos">Todos os níveis</option>
            <option v-for="nivel in niveis" :key="nivel" :value="nivel">
              {{ nivel }}
            </option>
          </select>
        </div>

        <div>
          <label class="mb-1.5 block text-xs font-semibold text-slate-600">
            Categoria
          </label>
          <select
            v-model="filtroCategoria"
            class="w-full rounded-xl border border-slate-200 bg-slate-50 px-4 py-3 text-sm outline-none focus:border-[#70cfc3]"
          >
            <option value="Todas">Todas as categorias</option>
            <option v-for="categoria in categorias" :key="categoria" :value="categoria">
              {{ categoria }}
            </option>
          </select>
        </div>

        <div>
          <label class="mb-1.5 block text-xs font-semibold text-slate-600">
            Estado
          </label>
          <select
            v-model="filtroEstado"
            class="w-full rounded-xl border border-slate-200 bg-slate-50 px-4 py-3 text-sm outline-none focus:border-[#70cfc3]"
          >
            <option value="Todos">Todos</option>
            <option value="Activos">Activos</option>
            <option value="Inactivos">Inactivos</option>
          </select>
        </div>
      </div>
    </div>

    <!-- Tabela -->
    <div class="overflow-hidden rounded-2xl border border-slate-100 bg-white shadow-sm">
      <div class="flex flex-col justify-between gap-2 border-b border-slate-100 px-5 py-4 sm:flex-row sm:items-center">
        <div>
          <h2 class="font-bold text-[#193e53]">Lista de serviços e produtos</h2>
          <p class="mt-1 text-xs text-slate-400">
            {{ servicosFiltrados.length }} registo(s) encontrado(s)
          </p>
        </div>
        <span class="text-xs text-slate-400">Valores em Kwanzas (Kz)</span>
      </div>

      <div v-if="servicosFiltrados.length" class="overflow-x-auto">
        <table class="w-full min-w-[950px] text-left">
          <thead class="bg-slate-50 text-xs uppercase tracking-wide text-slate-500">
            <tr>
              <th class="px-5 py-4 font-semibold">Código / Serviço</th>
              <th class="px-5 py-4 font-semibold">Categoria</th>
              <th class="px-5 py-4 font-semibold">Enquadramento</th>
              <th class="px-5 py-4 font-semibold">Periodicidade</th>
              <th class="px-5 py-4 text-right font-semibold">Preço</th>
              <th class="px-5 py-4 text-center font-semibold">Estado</th>
              <th class="px-5 py-4 text-center font-semibold">Acções</th>
            </tr>
          </thead>

          <tbody class="divide-y divide-slate-100">
            <tr
              v-for="servico in servicosFiltrados"
              :key="servico.id"
              class="transition hover:bg-slate-50/80"
            >
              <td class="px-5 py-4">
                <p class="text-xs font-semibold text-[#70a99f]">{{ servico.codigo }}</p>
                <p class="mt-1 font-semibold text-[#193e53]">{{ servico.nome }}</p>
                <p v-if="servico.descricao" class="mt-1 max-w-[220px] truncate text-xs text-slate-400">
                  {{ servico.descricao }}
                </p>
              </td>

              <td class="px-5 py-4">
                <span class="rounded-lg bg-slate-100 px-2.5 py-1.5 text-xs text-slate-600">
                  {{ servico.categoria }}
                </span>
              </td>

              <td class="px-5 py-4">
                <p class="text-sm font-medium text-slate-700">
                  {{ obterAbrangencia(servico) }}
                </p>
              </td>

              <td class="px-5 py-4 text-sm text-slate-600">
                {{ servico.periodicidade }}
              </td>

              <td class="px-5 py-4 text-right font-bold text-[#193e53]">
                {{ formatarValor(servico.valor) }}
              </td>

              <td class="px-5 py-4 text-center">
                <span
                  :class="servico.ativo
                    ? 'bg-emerald-50 text-emerald-700'
                    : 'bg-rose-50 text-rose-600'"
                  class="rounded-full px-3 py-1.5 text-xs font-semibold"
                >
                  {{ servico.ativo ? 'Activo' : 'Inactivo' }}
                </span>
              </td>

              <td class="px-5 py-4">
                <div class="flex items-center justify-center gap-1">
                  <button
                    @click="abrirFicha(servico)"
                    title="Ver detalhes"
                    class="rounded-lg p-2 text-slate-500 transition hover:bg-blue-50 hover:text-blue-700"
                  >
                    👁
                  </button>
                  <button
                    @click="abrirEdicao(servico)"
                    title="Editar"
                    class="rounded-lg p-2 text-slate-500 transition hover:bg-amber-50 hover:text-amber-700"
                  >
                    ✎
                  </button>
                  <button
                    @click="alternarEstado(servico)"
                    :title="servico.ativo ? 'Desactivar' : 'Activar'"
                    class="rounded-lg p-2 text-slate-500 transition hover:bg-emerald-50 hover:text-emerald-700"
                  >
                    {{ servico.ativo ? '⊘' : '✓' }}
                  </button>
                  <button
                    @click="confirmarEliminacao(servico)"
                    title="Eliminar"
                    class="rounded-lg p-2 text-slate-500 transition hover:bg-rose-50 hover:text-rose-700"
                  >
                    🗑
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <div v-else class="px-5 py-16 text-center">
        <div class="mx-auto mb-4 flex h-16 w-16 items-center justify-center rounded-2xl bg-slate-100 text-3xl">
          📋
        </div>
        <h3 class="font-semibold text-[#193e53]">Nenhum registo encontrado</h3>
        <p class="mx-auto mt-2 max-w-sm text-sm text-slate-400">
          Ainda não existem serviços para apresentar ou nenhum registo corresponde aos filtros.
        </p>
        <button
          @click="abrirNovoFormulario"
          class="mt-5 rounded-xl bg-[#193e53] px-5 py-2.5 text-sm font-semibold text-white transition hover:bg-[#24566f]"
        >
          Adicionar primeiro serviço
        </button>
      </div>
    </div>

    <!-- Modal: Novo / Editar -->
    <div
      v-if="mostrarFormulario"
      class="fixed inset-0 z-50 flex items-center justify-center overflow-y-auto bg-slate-950/50 p-3 backdrop-blur-sm"
      @click.self="fecharFormulario"
    >
      <div class="my-5 w-full max-w-3xl overflow-hidden rounded-2xl bg-white shadow-2xl">
        <div class="flex items-center justify-between bg-[#193e53] px-6 py-5 text-white">
          <div>
            <h2 class="text-lg font-bold">
              {{ servicoEmEdicao ? 'Editar serviço / produto' : 'Novo serviço / produto' }}
            </h2>
            <p class="mt-1 text-xs text-white/70">
              Preencha os dados e defina o enquadramento do preço.
            </p>
          </div>
          <button @click="fecharFormulario" class="rounded-lg px-3 py-2 text-xl transition hover:bg-white/10">
            ×
          </button>
        </div>

        <form @submit.prevent="guardarServico" class="space-y-5 p-6">
          <div class="grid grid-cols-1 gap-4 md:grid-cols-2">
            <div class="md:col-span-2">
              <label class="mb-1.5 block text-sm font-semibold text-slate-700">
                Nome do serviço ou produto *
              </label>
              <input
                v-model="formulario.nome"
                type="text"
                placeholder="Ex.: Matrícula, Propina, Uniforme..."
                class="w-full rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none focus:border-[#70cfc3] focus:ring-2 focus:ring-[#70cfc3]/20"
              />
            </div>

            <div>
              <label class="mb-1.5 block text-sm font-semibold text-slate-700">
                Categoria *
              </label>
              <select
                v-model="formulario.categoria"
                class="w-full rounded-xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none focus:border-[#70cfc3]"
              >
                <option value="">Seleccione a categoria</option>
                <option v-for="categoria in categorias" :key="categoria" :value="categoria">
                  {{ categoria }}
                </option>
              </select>
            </div>

            <div>
              <label class="mb-1.5 block text-sm font-semibold text-slate-700">
                Periodicidade *
              </label>
              <select
                v-model="formulario.periodicidade"
                class="w-full rounded-xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none focus:border-[#70cfc3]"
              >
                <option v-for="periodo in periodicidades" :key="periodo" :value="periodo">
                  {{ periodo }}
                </option>
              </select>
            </div>

            <div class="md:col-span-2">
              <label class="mb-1.5 block text-sm font-semibold text-slate-700">
                Descrição
              </label>
              <textarea
                v-model="formulario.descricao"
                rows="2"
                placeholder="Descrição adicional (opcional)"
                class="w-full resize-none rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none focus:border-[#70cfc3]"
              ></textarea>
            </div>
          </div>

          <div class="rounded-xl border border-[#d8ebe7] bg-[#f5faf9] p-4">
            <h3 class="mb-1 font-bold text-[#193e53]">Enquadramento escolar</h3>
            <p class="mb-4 text-xs text-slate-500">
              Todo preço deve estar associado a um nível de ensino.
            </p>

            <div class="grid grid-cols-1 gap-4 md:grid-cols-2">
              <div>
                <label class="mb-1.5 block text-sm font-semibold text-slate-700">
                  Nível de ensino *
                </label>
                <select
                  v-model="formulario.nivelEnsino"
                  class="w-full rounded-xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none focus:border-[#70cfc3]"
                >
                  <option value="">Seleccione o nível</option>
                  <option v-for="nivel in niveis" :key="nivel" :value="nivel">
                    {{ nivel }}
                  </option>
                </select>
              </div>

              <div>
                <label class="mb-1.5 block text-sm font-semibold text-slate-700">
                  Aplicação do preço *
                </label>
                <select
                  v-model="formulario.abrangencia"
                  class="w-full rounded-xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none focus:border-[#70cfc3]"
                >
                  <option value="nivel">Todo o nível</option>
                  <option value="classe">Classe específica</option>
                  <option value="curso" :disabled="formulario.nivelEnsino !== 'II Ciclo'">
                    Curso específico
                  </option>
                  <option value="classe_curso" :disabled="formulario.nivelEnsino !== 'II Ciclo'">
                    Classe e curso específicos
                  </option>
                </select>
              </div>

              <div v-if="exigeClasse">
                <label class="mb-1.5 block text-sm font-semibold text-slate-700">
                  Classe *
                </label>
                <select
                  v-model="formulario.classe"
                  :disabled="!formulario.nivelEnsino"
                  class="w-full rounded-xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none focus:border-[#70cfc3] disabled:bg-slate-100"
                >
                  <option value="">Seleccione a classe</option>
                  <option v-for="classe in classesDisponiveis" :key="classe" :value="classe">
                    {{ classe }}
                  </option>
                </select>
              </div>

              <div v-if="exigeCurso">
                <label class="mb-1.5 block text-sm font-semibold text-slate-700">
                  Curso *
                </label>
                <select
                  v-model="formulario.cursoId"
                  :disabled="carregandoCursos || !cursosDisponiveis.length"
                  class="w-full rounded-xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none focus:border-[#70cfc3] disabled:bg-slate-100"
                >
                  <option value="">
                    {{ carregandoCursos ? 'A carregar cursos...' : 'Seleccione o curso' }}
                  </option>
                  <option
                    v-for="curso in cursosDisponiveis"
                    :key="curso.id"
                    :value="String(curso.id)"
                  >
                    {{ curso.nome }}
                  </option>
                </select>
                <p v-if="!carregandoCursos && !cursosDisponiveis.length" class="mt-1 text-xs text-rose-500">
                  Não existem cursos activos disponíveis.
                </p>
              </div>
            </div>
          </div>

          <div class="grid grid-cols-1 gap-4 md:grid-cols-2">
            <div>
              <label class="mb-1.5 block text-sm font-semibold text-slate-700">
                Valor (Kz) *
              </label>
              <input
                v-model="formulario.valor"
                type="number"
                min="1"
                step="0.01"
                placeholder="Ex.: 1500"
                class="w-full rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none focus:border-[#70cfc3]"
              />
            </div>

            <div>
              <label class="mb-1.5 block text-sm font-semibold text-slate-700">
                Estado
              </label>
              <select
                v-model="formulario.ativo"
                class="w-full rounded-xl border border-slate-200 bg-white px-4 py-3 text-sm outline-none focus:border-[#70cfc3]"
              >
                <option :value="true">Activo</option>
                <option :value="false">Inactivo</option>
              </select>
            </div>
          </div>

          <div class="flex flex-col-reverse gap-3 border-t border-slate-100 pt-5 sm:flex-row sm:justify-end">
            <button
              type="button"
              @click="fecharFormulario"
              class="rounded-xl border border-slate-200 px-5 py-3 text-sm font-semibold text-slate-600 transition hover:bg-slate-50"
            >
              Cancelar
            </button>
            <button
              type="submit"
              class="rounded-xl bg-[#193e53] px-6 py-3 text-sm font-semibold text-white transition hover:bg-[#24566f]"
            >
              {{ servicoEmEdicao ? 'Guardar alterações' : 'Cadastrar serviço' }}
            </button>
          </div>
        </form>
      </div>
    </div>

    <!-- Modal: Detalhes -->
    <div
      v-if="mostrarFicha && servicoSelecionado"
      class="fixed inset-0 z-50 flex items-center justify-center overflow-y-auto bg-slate-950/50 p-3 backdrop-blur-sm"
      @click.self="mostrarFicha = false"
    >
      <div class="my-5 w-full max-w-xl overflow-hidden rounded-2xl bg-white shadow-2xl">
        <div class="flex items-center justify-between bg-[#193e53] px-6 py-5 text-white">
          <div>
            <p class="text-xs font-semibold text-[#70cfc3]">{{ servicoSelecionado.codigo }}</p>
            <h2 class="mt-1 text-lg font-bold">{{ servicoSelecionado.nome }}</h2>
          </div>
          <button @click="mostrarFicha = false" class="rounded-lg px-3 py-2 text-xl hover:bg-white/10">
            ×
          </button>
        </div>

        <div class="space-y-4 p-6">
          <div class="grid grid-cols-2 gap-3">
            <div class="rounded-xl bg-slate-50 p-4">
              <p class="text-xs text-slate-500">Preço definido</p>
              <p class="mt-1 text-lg font-bold text-[#193e53]">
                {{ formatarValor(servicoSelecionado.valor) }}
              </p>
            </div>
            <div class="rounded-xl bg-slate-50 p-4">
              <p class="text-xs text-slate-500">Periodicidade</p>
              <p class="mt-1 font-semibold text-[#193e53]">
                {{ servicoSelecionado.periodicidade }}
              </p>
            </div>
          </div>

          <div class="space-y-3">
            <div>
              <p class="text-xs text-slate-400">Categoria</p>
              <p class="mt-1 text-sm font-medium text-slate-700">{{ servicoSelecionado.categoria }}</p>
            </div>
            <div>
              <p class="text-xs text-slate-400">Enquadramento</p>
              <p class="mt-1 text-sm font-medium text-slate-700">
                {{ obterAbrangencia(servicoSelecionado) }}
              </p>
            </div>
            <div>
              <p class="text-xs text-slate-400">Descrição</p>
              <p class="mt-1 text-sm text-slate-700">
                {{ servicoSelecionado.descricao || 'Sem descrição.' }}
              </p>
            </div>
            <div>
              <p class="text-xs text-slate-400">Estado</p>
              <span
                :class="servicoSelecionado.ativo
                  ? 'bg-emerald-50 text-emerald-700'
                  : 'bg-rose-50 text-rose-600'"
                class="mt-1 inline-block rounded-full px-3 py-1 text-xs font-semibold"
              >
                {{ servicoSelecionado.ativo ? 'Activo' : 'Inactivo' }}
              </span>
            </div>
          </div>

          <div class="border-t border-slate-100 pt-4">
            <h3 class="mb-3 font-bold text-[#193e53]">Histórico de alterações do preço</h3>

            <div v-if="servicoSelecionado.historico?.length" class="max-h-48 space-y-3 overflow-y-auto">
              <div
                v-for="(item, indice) in servicoSelecionado.historico"
                :key="indice"
                class="rounded-xl bg-slate-50 p-3"
              >
                <p class="text-sm font-semibold text-slate-700">
                  {{ formatarValor(item.valorAnterior) }}
                  <span class="px-1 text-slate-400">→</span>
                  {{ formatarValor(item.valorNovo) }}
                </p>
                <p class="mt-1 text-xs text-slate-400">{{ formatarData(item.data) }}</p>
              </div>
            </div>

            <p v-else class="text-sm text-slate-400">
              Ainda não existem alterações de preço registadas.
            </p>
          </div>

          <div class="flex justify-end gap-3 border-t border-slate-100 pt-4">
            <button
              @click="mostrarFicha = false"
              class="rounded-xl border border-slate-200 px-4 py-2.5 text-sm font-semibold text-slate-600 hover:bg-slate-50"
            >
              Fechar
            </button>
            <button
              @click="abrirEdicao(servicoSelecionado)"
              class="rounded-xl bg-[#193e53] px-5 py-2.5 text-sm font-semibold text-white hover:bg-[#24566f]"
            >
              Editar
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Modal: Confirmar eliminação -->
    <div
      v-if="mostrarConfirmacao"
      class="fixed inset-0 z-[60] flex items-center justify-center bg-slate-950/50 p-4 backdrop-blur-sm"
      @click.self="mostrarConfirmacao = false"
    >
      <div class="w-full max-w-sm rounded-2xl bg-white p-6 text-center shadow-2xl">
        <div class="mx-auto flex h-14 w-14 items-center justify-center rounded-2xl bg-rose-50 text-2xl">
          🗑
        </div>
        <h2 class="mt-4 text-lg font-bold text-[#193e53]">Eliminar registo?</h2>
        <p class="mt-2 text-sm leading-6 text-slate-500">
          Esta operação irá remover o serviço ou produto do catálogo local.
          Não será possível recuperar este registo.
        </p>
        <div class="mt-6 flex gap-3">
          <button
            @click="mostrarConfirmacao = false"
            class="flex-1 rounded-xl border border-slate-200 px-4 py-3 text-sm font-semibold text-slate-600 hover:bg-slate-50"
          >
            Cancelar
          </button>
          <button
            @click="eliminarServico"
            class="flex-1 rounded-xl bg-rose-600 px-4 py-3 text-sm font-semibold text-white hover:bg-rose-700"
          >
            Eliminar
          </button>
        </div>
      </div>
    </div>
  </div>
</template>
