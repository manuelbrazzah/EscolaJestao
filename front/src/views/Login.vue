
<script setup>
import { ref } from 'vue'
import axios from 'axios'
import { useRouter } from 'vue-router'

const router = useRouter()

const email = ref('')
const senha = ref('')
const mostrarSenha = ref(false)
const carregando = ref(false)
const erro = ref('')

const fazerLogin = async () => {
  erro.value = ''

  if (!email.value || !senha.value) {
    erro.value = 'Preencha todos os campos.'
    return
  }

  carregando.value = true

  try {
    const resposta = await axios.post(
      'http://localhost:8080/api/auth/login',
      {
        email: email.value,
        senha: senha.value
      }
    )


    
   if (!resposta.data.token) {
  erro.value = 'O servidor não devolveu um token válido.'
  return
}

localStorage.setItem('token', resposta.data.token)
localStorage.setItem('perfil', resposta.data.perfil)

router.push('/')

  } catch (error) {
    erro.value =
      error.response?.data?.message ||
      error.response?.data ||
      'Não foi possível iniciar sessão. Verifique os seus dados.'
  } finally {
    carregando.value = false
  }
}
</script>

<template>
  <div class="min-h-screen flex bg-slate-50">

    <!-- Lado esquerdo -->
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
          Gestão inteligente,
          <span class="text-cyan-400">educação</span>
          organizada.
        </h2>

        <p class="text-slate-300 mt-6 text-lg leading-relaxed">
          Centralize alunos, professores, matrículas e pagamentos
          numa única plataforma.
        </p>
      </div>

      <p class="text-slate-500 text-sm">
        © 2026 Jasmy. Todos os direitos reservados.
      </p>
    </div>

    <!-- Lado direito -->
    <div class="flex-1 flex items-center justify-center px-6 py-12">

      <div class="w-full max-w-md">

        <div class="lg:hidden mb-10 text-center">
          <h1 class="text-3xl font-black text-slate-900">
            JASMY<span class="text-cyan-500">.</span>
          </h1>
          <p class="text-slate-500 text-sm mt-1">
            Sistema de Gestão Escolar
          </p>
        </div>

        <div class="mb-9">
          <span class="text-cyan-600 text-sm font-bold uppercase tracking-widest">
            Bem-vindo de volta
          </span>

          <h2 class="text-3xl font-bold text-slate-900 mt-3">
            Iniciar sessão
          </h2>

          <p class="text-slate-500 mt-2">
            Introduza os seus dados para aceder à plataforma.
          </p>
        </div>

        <form @submit.prevent="fazerLogin" class="space-y-6">

          <div>
            <label class="block text-sm font-semibold text-slate-700 mb-2">
              Endereço de email
            </label>

            <input
              v-model="email"
              type="email"
              placeholder="exemplo@email.com"
              autocomplete="username"
              class="w-full px-4 py-3.5 rounded-xl border border-slate-200 bg-white outline-none focus:border-cyan-500 focus:ring-4 focus:ring-cyan-500/10 transition"
            />
          </div>

          <div>
            <div class="flex justify-between mb-2">
              <label class="text-sm font-semibold text-slate-700">
                Senha
              </label>

              <router-link
                to="/recuperar-senha"
                class="text-sm font-semibold text-cyan-600 hover:text-cyan-700"
              >
                Esqueceu a senha?
              </router-link>
            </div>

            <div class="relative">
              <input
                v-model="senha"
                :type="mostrarSenha ? 'text' : 'password'"
                placeholder="Introduza a sua senha"
                autocomplete="current-password"
                class="w-full px-4 py-3.5 pr-20 rounded-xl border border-slate-200 bg-white outline-none focus:border-cyan-500 focus:ring-4 focus:ring-cyan-500/10 transition"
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

          <div
            v-if="erro"
            class="p-4 rounded-xl bg-red-50 border border-red-100 text-red-600 text-sm"
          >
            {{ erro }}
          </div>

          <button
            type="submit"
            :disabled="carregando"
            class="w-full py-3.5 rounded-xl bg-slate-900 hover:bg-cyan-600 text-white font-bold transition duration-300 shadow-lg shadow-slate-900/10 disabled:opacity-60 disabled:cursor-not-allowed"
          >
            {{ carregando ? 'A verificar...' : 'Entrar na plataforma' }}
          </button>

        </form>

        <div class="mt-8 text-center text-sm text-slate-500">
          Ainda não possui uma conta?

          <router-link
            to="/criar-conta"
            class="font-bold text-cyan-600 hover:text-cyan-700"
          >
            Criar conta
          </router-link>
        </div>

        <div class="mt-12 border-t border-slate-200 pt-6 text-center">
          <p class="text-xs text-slate-400">
            Ambiente seguro · Jasmy Gestão Escolar
          </p>
        </div>

      </div>
    </div>

  </div>
</template>
