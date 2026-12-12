
<script setup>
import { ref } from 'vue'
import axios from 'axios'
import { useRouter } from 'vue-router'

const router = useRouter()

const nome = ref('')
const email = ref('')
const senha = ref('')
const confirmarSenha = ref('')

const mostrarSenha = ref(false)
const mostrarConfirmacao = ref(false)
const carregando = ref(false)
const erro = ref('')
const sucesso = ref('')

const criarConta = async () => {
  erro.value = ''
  sucesso.value = ''

  if (!nome.value.trim() || !email.value || !senha.value || !confirmarSenha.value) {
    erro.value = 'Preencha todos os campos.'
    return
  }

  if (senha.value.length < 8) {
    erro.value = 'A senha deve ter pelo menos 8 caracteres.'
    return
  }

  if (senha.value !== confirmarSenha.value) {
    erro.value = 'As senhas não coincidem.'
    return
  }

  carregando.value = true

  try {
    const resposta = await axios.post(
      'http://localhost:8080/api/auth/register',
     {
  nomeCompleto: nome.value.trim(),
  email: email.value.trim(),
  senha: senha.value
}
    )

    sucesso.value =
      resposta.data?.message ||
      'Conta criada com sucesso! Já podes iniciar sessão.'

    nome.value = ''
    email.value = ''
    senha.value = ''
    confirmarSenha.value = ''

  } catch (error) {
    erro.value =
      error.response?.data?.message ||
      error.response?.data?.error ||
      'Não foi possível criar a conta. Verifique os dados.'

  } finally {
    carregando.value = false
  }
}
</script>

<template>
  <div class="min-h-screen flex bg-slate-50">

    <!-- LADO ESQUERDO -->
    <div class="hidden lg:flex lg:w-1/2 bg-gradient-to-br from-slate-950 via-slate-900 to-blue-950 text-white flex-col justify-between p-14">

      <div>
        <h1 class="text-3xl font-black tracking-wider">
          JASMY<span class="text-cyan-400">.</span>
        </h1>

        <p class="text-slate-400 text-sm mt-2">
          Sistema de Gestão Escolar
        </p>
      </div>

      <div class="max-w-lg">
        <div class="w-16 h-1 bg-cyan-400 rounded-full mb-8"></div>

        <h2 class="text-5xl font-bold leading-tight">
          Faça parte de uma
          <span class="text-cyan-400">gestão escolar</span>
          mais inteligente.
        </h2>

        <p class="text-slate-300 mt-6 text-lg leading-relaxed">
          Crie a sua conta e tenha acesso a uma plataforma
          completa para gerir a sua instituição de ensino.
        </p>
      </div>

      <p class="text-slate-500 text-sm">
        © 2026 Jasmy. Todos os direitos reservados.
      </p>

    </div>

    <!-- LADO DIREITO -->
    <div class="flex-1 flex items-center justify-center px-6 py-10">

      <div class="w-full max-w-md">

        <!-- MARCA MOBILE -->
        <div class="lg:hidden mb-8 text-center">
          <h1 class="text-3xl font-black text-slate-900">
            JASMY<span class="text-cyan-500">.</span>
          </h1>

          <p class="text-slate-500 text-sm mt-1">
            Sistema de Gestão Escolar
          </p>
        </div>

        <!-- CABECALHO -->
        <div class="mb-7">

          <span class="text-cyan-600 text-sm font-bold uppercase tracking-widest">
            Bem-vindo ao Jasmy
          </span>

          <h2 class="text-3xl font-bold text-slate-900 mt-3">
            Criar conta
          </h2>

          <p class="text-slate-500 mt-2">
            Preencha os dados para criar a sua conta.
          </p>

        </div>

        <!-- FORMULARIO -->
        <form @submit.prevent="criarConta" class="space-y-4">

          <!-- NOME -->
          <div>
            <label class="block text-sm font-semibold text-slate-700 mb-2">
              Nome completo
            </label>

            <input
              v-model="nome"
              type="text"
              placeholder="Introduza o seu nome"
              autocomplete="name"
              class="w-full px-4 py-3 rounded-xl border border-slate-200 bg-white outline-none focus:border-cyan-500 focus:ring-4 focus:ring-cyan-500/10 transition"
            />
          </div>

          <!-- EMAIL -->
          <div>
            <label class="block text-sm font-semibold text-slate-700 mb-2">
              Endereço de email
            </label>

            <input
              v-model="email"
              type="email"
              placeholder="exemplo@email.com"
              autocomplete="email"
              class="w-full px-4 py-3 rounded-xl border border-slate-200 bg-white outline-none focus:border-cyan-500 focus:ring-4 focus:ring-cyan-500/10 transition"
            />
          </div>

          <!-- SENHA -->
          <div>
            <label class="block text-sm font-semibold text-slate-700 mb-2">
              Senha
            </label>

            <div class="relative">
              <input
                v-model="senha"
                :type="mostrarSenha ? 'text' : 'password'"
                placeholder="Mínimo de 8 caracteres"
                autocomplete="new-password"
                class="w-full px-4 py-3 pr-24 rounded-xl border border-slate-200 bg-white outline-none focus:border-cyan-500 focus:ring-4 focus:ring-cyan-500/10 transition"
              />

              <button
                type="button"
                @click="mostrarSenha = !mostrarSenha"
                class="absolute right-4 top-1/2 -translate-y-1/2 text-sm font-semibold text-slate-500 hover:text-cyan-600"
              >
                {{ mostrarSenha ? 'Ocultar' : 'Mostrar' }}
              </button>
            </div>
          </div>

          <!-- CONFIRMAR SENHA -->
          <div>
            <label class="block text-sm font-semibold text-slate-700 mb-2">
              Confirmar senha
            </label>

            <div class="relative">
              <input
                v-model="confirmarSenha"
                :type="mostrarConfirmacao ? 'text' : 'password'"
                placeholder="Repita a sua senha"
                autocomplete="new-password"
                class="w-full px-4 py-3 pr-24 rounded-xl border border-slate-200 bg-white outline-none focus:border-cyan-500 focus:ring-4 focus:ring-cyan-500/10 transition"
              />

              <button
                type="button"
                @click="mostrarConfirmacao = !mostrarConfirmacao"
                class="absolute right-4 top-1/2 -translate-y-1/2 text-sm font-semibold text-slate-500 hover:text-cyan-600"
              >
                {{ mostrarConfirmacao ? 'Ocultar' : 'Mostrar' }}
              </button>
            </div>
          </div>

          <!-- ERRO -->
          <div
            v-if="erro"
            class="p-4 rounded-xl bg-red-50 border border-red-100 text-red-600 text-sm"
            role="alert"
          >
            {{ erro }}
          </div>

          <!-- SUCESSO -->
          <div
            v-if="sucesso"
            class="p-4 rounded-xl bg-green-50 border border-green-100 text-green-700 text-sm"
            role="status"
          >
            {{ sucesso }}

            <button
              type="button"
              @click="router.push('/login')"
              class="block mt-2 font-bold text-cyan-700 hover:text-cyan-800"
            >
              Ir para o Login →
            </button>
          </div>

          <!-- BOTAO -->
          <button
            type="submit"
            :disabled="carregando"
            class="w-full py-3.5 rounded-xl bg-slate-900 hover:bg-cyan-600 text-white font-bold transition duration-300 shadow-lg shadow-slate-900/10 disabled:opacity-60 disabled:cursor-not-allowed"
          >
            {{ carregando ? 'A criar conta...' : 'Criar minha conta' }}
          </button>

        </form>

        <!-- LOGIN -->
        <div class="mt-7 text-center text-sm text-slate-500">
          Já possui uma conta?

          <router-link
            to="/login"
            class="font-bold text-cyan-600 hover:text-cyan-700"
          >
            Iniciar sessão
          </router-link>
        </div>

        <!-- RODAPE -->
        <div class="mt-9 border-t border-slate-200 pt-5 text-center">
          <p class="text-xs text-slate-400">
            Ambiente seguro · Jasmy Gestão Escolar
          </p>
        </div>

      </div>
    </div>

  </div>
</template>
