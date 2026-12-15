
import { defineStore } from 'pinia'
import { ref } from 'vue'
import api from '../services/api'

export const useAlunosStore = defineStore('alunos', () => {

  const alunos = ref([])
  const carregando = ref(false)
  const erro = ref(null)

  // Listar alunos do MySQL
  async function carregarAlunos() {
    carregando.value = true
    erro.value = null

    try {
      const resposta = await api.get('/alunos')
      alunos.value = resposta.data
      return resposta.data

    } catch (e) {
      erro.value = e.response?.data?.message || 'Erro ao carregar alunos.'
      console.error(erro.value)
      throw e

    } finally {
      carregando.value = false
    }
  }

  // Registar aluno
  async function adicionarAluno(dados) {
    try {
      const resposta = await api.post('/alunos', dados)
      alunos.value.push(resposta.data)
      return resposta.data

    } catch (e) {
      console.error('Erro ao registar aluno:', e)
      throw e
    }
  }

  // Actualizar aluno
  async function atualizarAluno(id, dados) {
    try {
      const resposta = await api.put(`/alunos/${id}`, dados)

      const index = alunos.value.findIndex(
        a => Number(a.id) === Number(id)
      )

      if (index !== -1) {
        alunos.value[index] = resposta.data
      }

      return resposta.data

    } catch (e) {
      console.error('Erro ao actualizar aluno:', e)
      throw e
    }
  }

  // Eliminar aluno
  async function eliminarAluno(id) {
    try {
      await api.delete(`/alunos/${id}`)

      alunos.value = alunos.value.filter(
        a => Number(a.id) !== Number(id)
      )

      return true

    } catch (e) {
      console.error('Erro ao eliminar aluno:', e)
      throw e
    }
  }

  return {
    alunos,
    carregando,
    erro,
    carregarAlunos,
    adicionarAluno,
    atualizarAluno,
    eliminarAluno
  }
})
