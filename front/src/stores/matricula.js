
import { defineStore } from 'pinia'
import { ref } from 'vue'
import api from '../services/api'

export const useMatriculasStore = defineStore('matriculas', () => {
  const matriculas = ref([])
  const carregando = ref(false)
  const erro = ref(null)

  async function carregarMatriculas() {
    carregando.value = true
    erro.value = null

    try {
      const resposta = await api.get('/matriculas')
      matriculas.value = resposta.data
      return resposta.data
    } catch (e) {
      erro.value = e.response?.data?.message || 'Erro ao carregar matrículas.'
      console.error(erro.value)
      throw e
    } finally {
      carregando.value = false
    }
  }

  async function adicionarMatricula(dados) {
    const resposta = await api.post('/matriculas', dados)
    matriculas.value.push(resposta.data)
    return resposta.data
  }

  async function atualizarMatricula(id, dados) {
    const resposta = await api.put(`/matriculas/${id}`, dados)

    const index = matriculas.value.findIndex(
      m => Number(m.id) === Number(id)
    )

    if (index !== -1) matriculas.value[index] = resposta.data

    return resposta.data
  }

  async function eliminarMatricula(id) {
    await api.delete(`/matriculas/${id}`)

    matriculas.value = matriculas.value.filter(
      m => Number(m.id) !== Number(id)
    )

    return true
  }

  return {
    matriculas,
    carregando,
    erro,
    carregarMatriculas,
    adicionarMatricula,
    atualizarMatricula,
    eliminarMatricula
  }
})
