
<script setup>
import { ref, computed, onMounted } from 'vue'
import axios from 'axios'

const utilizadores = ref([])
const carregando = ref(false)
const erro = ref('')
const sucesso = ref('')
const pesquisa = ref('')
const filtro = ref('TODOS')

const token = localStorage.getItem('token')

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  headers: {
    Authorization: `Bearer ${token}`
  }
})

const total = computed(() => utilizadores.value.length)

const pendentes = computed(() =>
  utilizadores.value.filter(u => u.estado === 'PENDENTE').length
)

const activos = computed(() =>
  utilizadores.value.filter(u => u.estado === 'ACTIVO').length
)

const bloqueados = computed(() =>
  utilizadores.value.filter(u => u.estado === 'BLOQUEADO').length
)

const utilizadoresFiltrados = computed(() => {
  return utilizadores.value.filter(u => {
    const correspondePesquisa =
      u.nomeCompleto.toLowerCase().includes(pesquisa.value.toLowerCase()) ||
      u.email.toLowerCase().includes(pesquisa.value.toLowerCase())

    const correspondeEstado =
      filtro.value === 'TODOS' || u.estado === filtro.value

    return correspondePesquisa && correspondeEstado
  })
})

const carregarUtilizadores = async () => {
  carregando.value = true
  erro.value = ''

  try {
    const resposta = await api.get('/usuarios')
    utilizadores.value = resposta.data
  } catch (error) {
    erro.value =
      error.response?.data?.message ||
      'Não foi possível carregar os utilizadores.'
  } finally {
    carregando.value = false
  }
}

const aprovarUtilizador = async (utilizador) => {
  const perfil = utilizador.perfil || 'SECRETARIA'

  try {
    const resposta = await api.put(
      `/usuarios/${utilizador.id}/aprovar`,
      { perfil }
    )

    actualizarUtilizador(resposta.data)
    sucesso.value = 'Conta aprovada com sucesso!'
  } catch (error) {
    erro.value =
      error.response?.data?.message ||
      'Não foi possível aprovar esta conta.'
  }
}

const bloquearUtilizador = async (utilizador) => {
  try {
    const resposta = await api.put(
      `/usuarios/${utilizador.id}/bloquear`
    )

    actualizarUtilizador(resposta.data)
    sucesso.value = 'Conta bloqueada com sucesso!'
  } catch (error) {
    erro.value = 'Não foi possível bloquear esta conta.'
  }
}

const reactivarUtilizador = async (utilizador) => {
  try {
    const resposta = await api.put(
      `/usuarios/${utilizador.id}/reactivar`
    )

    actualizarUtilizador(resposta.data)
    sucesso.value = 'Conta reactivada com sucesso!'
  } catch (error) {
    erro.value = 'Não foi possível reactivar esta conta.'
  }
}

const actualizarUtilizador = (actualizado) => {
  const indice = utilizadores.value.findIndex(
    u => u.id === actualizado.id
  )

  if (indice !== -1) {
    utilizadores.value[indice] = actualizado
  }

  erro.value = ''
  setTimeout(() => {
    sucesso.value = ''
  }, 3500)
}

const mudarPerfil = (utilizador, perfil) => {
  utilizador.perfil = perfil
}

const estadoClasse = (estado) => {
  return {
    PENDENTE: 'bg-amber-50 text-amber-700',
    ACTIVO: 'bg-emerald-50 text-emerald-700',
    BLOQUEADO: 'bg-red-50 text-red-700'
  }[estado] || 'bg-slate-100 text-slate-600'
}

onMounted(carregarUtilizadores)
</script>

<template>
  <div class="min-h-screen bg-slate-50 p-5 md:p-8">

    <!-- CABECALHO -->
    <div class="mb-8 flex flex-wrap items-center justify-between gap-4">
      <div>
        <p class="text-sm font-semibold text-cyan-700">
          ADMINISTRAÇÃO / UTILIZADORES
        </p>
        <h1 class="mt-2 text-3xl font-bold text-slate-900">
          Gestão de Utilizadores
        </h1>
        <p class="mt-1 text-sm text-slate-500">
          Gere contas, aprova acessos e atribui perfis.
        </p>
      </div>

      <button
        @click="carregarUtilizadores"
        :disabled="carregando"
        class="rounded-xl bg-slate-900 px-5 py-3 text-sm font-semibold text-white hover:bg-slate-800 disabled:opacity-50"
      >
        ↻ Actualizar
      </button>
    </div>

    <!-- NOTIFICACOES -->
    <div
      v-if="erro"
      class="mb-5 rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-700"
    >
      {{ erro }}
      <button @click="erro = ''" class="float-right font-bold">×</button>
    </div>

    <div
      v-if="sucesso"
      class="mb-5 rounded-xl border border-emerald-200 bg-emerald-50 p-4 text-sm text-emerald-700"
    >
      {{ sucesso }}
    </div>

    <!-- INDICADORES -->
    <div class="mb-8 grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">

      <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
        <p class="text-sm text-slate-500">Total de contas</p>
        <h2 class="mt-3 text-3xl font-bold text-slate-900">{{ total }}</h2>
        <p class="mt-2 text-xs text-slate-400">Utilizadores registados</p>
      </div>

      <div class="rounded-2xl border border-amber-100 bg-white p-5 shadow-sm">
        <p class="text-sm text-slate-500">Pendentes</p>
        <h2 class="mt-3 text-3xl font-bold text-amber-600">{{ pendentes }}</h2>
        <p class="mt-2 text-xs text-slate-400">Aguardam aprovação</p>
      </div>

      <div class="rounded-2xl border border-emerald-100 bg-white p-5 shadow-sm">
        <p class="text-sm text-slate-500">Activos</p>
        <h2 class="mt-3 text-3xl font-bold text-emerald-600">{{ activos }}</h2>
        <p class="mt-2 text-xs text-slate-400">Contas autorizadas</p>
      </div>

      <div class="rounded-2xl border border-red-100 bg-white p-5 shadow-sm">
        <p class="text-sm text-slate-500">Bloqueados</p>
        <h2 class="mt-3 text-3xl font-bold text-red-600">{{ bloqueados }}</h2>
        <p class="mt-2 text-xs text-slate-400">Contas suspensas</p>
      </div>

    </div>

    <!-- TABELA -->
    <div class="overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm">

      <div class="flex flex-col justify-between gap-4 border-b border-slate-100 p-5 lg:flex-row lg:items-center">

        <div>
          <h2 class="font-bold text-slate-900">Lista de utilizadores</h2>
          <p class="mt-1 text-xs text-slate-500">
            Consulta e administra as contas do sistema.
          </p>
        </div>

        <div class="flex flex-col gap-3 sm:flex-row">
          <input
            v-model="pesquisa"
            type="text"
            placeholder="Pesquisar nome ou email..."
            class="rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none focus:border-cyan-500"
          />

          <select
            v-model="filtro"
            class="rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none focus:border-cyan-500"
          >
            <option value="TODOS">Todos os estados</option>
            <option value="PENDENTE">Pendentes</option>
            <option value="ACTIVO">Activos</option>
            <option value="BLOQUEADO">Bloqueados</option>
          </select>
        </div>
      </div>

      <div class="overflow-x-auto">

        <table class="w-full min-w-[850px] text-left">
          <thead class="bg-slate-50 text-xs uppercase text-slate-500">
            <tr>
              <th class="px-6 py-4">Utilizador</th>
              <th class="px-6 py-4">Perfil</th>
              <th class="px-6 py-4">Estado</th>
              <th class="px-6 py-4 text-right">Acções</th>
            </tr>
          </thead>

          <tbody class="divide-y divide-slate-100">

            <tr v-if="carregando">
              <td colspan="4" class="p-10 text-center text-slate-500">
                A carregar utilizadores...
              </td>
            </tr>

            <tr
              v-else-if="utilizadoresFiltrados.length === 0"
            >
              <td colspan="4" class="p-10 text-center text-slate-400">
                Nenhum utilizador encontrado.
              </td>
            </tr>

            <tr
              v-for="u in utilizadoresFiltrados"
              :key="u.id"
              class="hover:bg-slate-50"
            >
              <td class="px-6 py-5">
                <p class="font-semibold text-slate-800">
                  {{ u.nomeCompleto }}
                </p>
                <p class="mt-1 text-xs text-slate-500">
                  {{ u.email }}
                </p>
              </td>

              <td class="px-6 py-5">
                <select
                  v-if="u.estado === 'PENDENTE'"
                  v-model="u.perfil"
                  class="rounded-lg border border-slate-200 bg-white px-3 py-2 text-sm"
                >
                  <option :value="null" disabled>Escolher perfil</option>
                  <option value="SECRETARIA">Secretaria</option>
                  <option value="ADMIN">Administrador</option>
                </select>

                <span v-else class="text-sm font-medium text-slate-600">
                  {{ u.perfil || 'Sem perfil' }}
                </span>
              </td>

              <td class="px-6 py-5">
                <span
                  class="rounded-full px-3 py-1.5 text-xs font-semibold"
                  :class="estadoClasse(u.estado)"
                >
                  {{ u.estado }}
                </span>
              </td>

              <td class="px-6 py-5">
                <div class="flex justify-end gap-2">

                  <button
                    v-if="u.estado === 'PENDENTE'"
                    @click="aprovarUtilizador(u)"
                    :disabled="!u.perfil"
                    class="rounded-lg bg-emerald-600 px-3 py-2 text-xs font-semibold text-white hover:bg-emerald-700 disabled:opacity-40"
                  >
                    Aprovar
                  </button>

                  <button
                    v-if="u.estado === 'ACTIVO'"
                    @click="bloquearUtilizador(u)"
                    class="rounded-lg bg-red-50 px-3 py-2 text-xs font-semibold text-red-600 hover:bg-red-100"
                  >
                    Bloquear
                  </button>

                  <button
                    v-if="u.estado === 'BLOQUEADO'"
                    @click="reactivarUtilizador(u)"
                    class="rounded-lg bg-emerald-50 px-3 py-2 text-xs font-semibold text-emerald-700 hover:bg-emerald-100"
                  >
                    Reactivar
                  </button>

                </div>
              </td>
            </tr>

          </tbody>
        </table>
      </div>

      <div class="border-t border-slate-100 px-6 py-4 text-xs text-slate-400">
        {{ utilizadoresFiltrados.length }} utilizador(es) apresentado(s)
      </div>

    </div>
  </div>
</template>
