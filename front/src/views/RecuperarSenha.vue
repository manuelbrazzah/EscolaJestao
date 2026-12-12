
<script setup>
import { ref } from 'vue'
import axios from 'axios'

const email = ref('')
const carregando = ref(false)
const erro = ref('')
const sucesso = ref('')

const recuperarSenha = async () => {
  erro.value = ''
  sucesso.value = ''

  if (!email.value.trim()) {
    erro.value = 'Introduza o seu endereço de email.'
    return
  }

  carregando.value = true

  try {
    const resposta = await axios.post(
      'http://localhost:8080/api/auth/recuperar-senha',
      {
        email: email.value.trim()
      }
    )

    sucesso.value =
      resposta.data?.message ||
      'Se o email estiver registado, receberá instruções para recuperar a senha.'

  } catch (error) {
    erro.value =
      error.response?.data?.message ||
      'Não foi possível processar o pedido. Tente novamente.'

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
          A sua conta está
          <span class="text-cyan-400">sempre ao seu alcance.</span>
        </h2>

        <p class="text-slate-300 mt-6 text-lg leading-relaxed">
          Recupere o acesso à sua conta de forma simples
          e segura.
        </p>
      </div>

      <p class="text-slate-500 text-sm">
        © 2026 Jasmy. Todos os direitos reservados.
      </p>

    </div>

    <!-- LADO DIREITO -->
    <div class="flex-1 flex items-center justify-center px-6 py-12">

      <div class="w-full max-w-md">

        <!-- MARCA MOBILE -->
        <div class="lg:hidden mb-10 text-center">
          <h1 class="text-3xl font-black text-slate-900">
            JASMY<span class="text-cyan-500">.</span>
          </h1>

          <p class="text-slate-500 text-sm mt-1">
            Sistema de Gestão Escolar
          </p>
        </div>

        <!-- CABECALHO -->
        <div class="mb-9">

          <span class="text-cyan-600 text-sm font-bold uppercase tracking-widest">
            Recuperação de acesso
          </span>

          <h2 class="text-3xl font-bold text-slate-900 mt-3">
            Esqueceu a senha?
          </h2>

          <p class="text-slate-500 mt-3 leading-relaxed">
            Não se preocupe! Introduza o email associado
            à sua conta para iniciar a recuperação.
          </p>

        </div>

        <!-- FORMULARIO -->
        <form @submit.prevent="recuperarSenha" class="space-y-6">

          <div>
            <label class="block text-sm font-semibold text-slate-700 mb-2">
              Endereço de email
            </label>

            <input
              v-model="email"
              type="email"
              placeholder="exemplo@email.com"
              autocomplete="email"
              class="w-full px-4 py-3.5 rounded-xl border border-slate-200 bg-white outline-none focus:border-cyan-500 focus:ring-4 focus:ring-cyan-500/10 transition"
            />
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
          </div>

          <!-- BOTAO -->
          <button
            type="submit"
            :disabled="carregando"
            class="w-full py-3.5 rounded-xl bg-slate-900 hover:bg-cyan-600 text-white font-bold transition duration-300 shadow-lg shadow-slate-900/10 disabled:opacity-60 disabled:cursor-not-allowed"
          >
            {{ carregando ? 'A processar...' : 'Recuperar minha senha' }}
          </button>

        </form>

        <!-- VOLTAR AO LOGIN -->
        <div class="mt-8 text-center text-sm text-slate-500">

          <router-link
            to="/login"
            class="font-bold text-cyan-600 hover:text-cyan-700"
          >
            ← Voltar para o Login
          </router-link>

        </div>

        <!-- RODAPE -->
        <div class="mt-12 border-t border-slate-200 pt-6 text-center">
          <p class="text-xs text-slate-400">
            Ambiente seguro · Jasmy Gestão Escolar
          </p>
        </div>

      </div>
    </div>

  </div>
</template>
