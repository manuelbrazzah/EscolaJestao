
import { defineStore } from 'pinia'
import { ref } from 'vue'
import api from '../services/api'

export const usePrecarioStore = defineStore('precario', () => {
  const precarios = ref([])
  const carregando = ref(false)
  const erro = ref(null)

  async function carregarPrecarios() {
    carregando.value = true
    erro.value = null

    try {
      const resposta = await api.get('/precarios')
      precarios.value = resposta.data
      return resposta.data
    } catch (e) {
      erro.value = e.response?.data?.message || 'Erro ao carregar preçários.'
      console.error(erro.value)
      throw e
    } finally {
      carregando.value = false
    }
  }

  async function adicionarPrecario(dados) {
    const resposta = await api.post('/precarios', dados)
    precarios.value.push(resposta.data)
    return resposta.data
  }

  async function atualizarPrecario(id, dados) {
    const resposta = await api.put(`/precarios/${id}`, dados)

    const index = precarios.value.findIndex(
      p => Number(p.id) === Number(id)
    )

    if (index !== -1) precarios.value[index] = resposta.data

    return resposta.data
  }

  async function eliminarPrecario(id) {
    await api.delete(`/precarios/${id}`)

    precarios.value = precarios.value.filter(
      p => Number(p.id) !== Number(id)
    )

    return true
  }

  return {
    precarios,
    carregando,
    erro,
    carregarPrecarios,
    adicionarPrecario,
    atualizarPrecario,
    eliminarPrecario
  }
})
