
import { defineStore } from 'pinia'
import { ref } from 'vue'
import api from '../services/api'

export const useTrabalhadoresStore = defineStore('trabalhadores', () => {

  const trabalhadores = ref([])
  const carregando = ref(false)
  const erro = ref(null)

  // Listar trabalhadores do MySQL
  async function carregarTrabalhadores() {
    carregando.value = true
    erro.value = null

    try {
      const resposta = await api.get('/trabalhadores')
      trabalhadores.value = resposta.data
      return resposta.data

    } catch (e) {
      erro.value = e.response?.data?.message || 'Erro ao carregar trabalhadores.'
      console.error(erro.value)
      throw e

    } finally {
      carregando.value = false
    }
  }

  // Registar trabalhador
  async function adicionarTrabalhador(dados) {
    try {
      const resposta = await api.post('/trabalhadores', dados)

      trabalhadores.value.push(resposta.data)

      return resposta.data

    } catch (e) {
      console.error('Erro ao registar trabalhador:', e)
      throw e
    }
  }

  // Actualizar trabalhador
  async function atualizarTrabalhador(id, dados) {
    try {
      const resposta = await api.put(`/trabalhadores/${id}`, dados)

      const index = trabalhadores.value.findIndex(
        t => Number(t.id) === Number(id)
      )

      if (index !== -1) {
        trabalhadores.value[index] = resposta.data
      }

      return resposta.data

    } catch (e) {
      console.error('Erro ao actualizar trabalhador:', e)
      throw e
    }
  }

  // Actualizar salário
  async function atualizarSalario(id, dados) {
    try {
      const resposta = await api.put(
        `/trabalhadores/${id}/salario`,
        dados
      )

      const index = trabalhadores.value.findIndex(
        t => Number(t.id) === Number(id)
      )

      if (index !== -1) {
        trabalhadores.value[index] = resposta.data
      }

      return resposta.data

    } catch (e) {
      console.error('Erro ao actualizar salário:', e)
      throw e
    }
  }

  // Alterar estado
  async function alterarEstado(id) {
    try {
      const resposta = await api.patch(
        `/trabalhadores/${id}/estado`
      )

      const index = trabalhadores.value.findIndex(
        t => Number(t.id) === Number(id)
      )

      if (index !== -1) {
        trabalhadores.value[index] = resposta.data
      }

      return resposta.data

    } catch (e) {
      console.error('Erro ao alterar estado:', e)
      throw e
    }
  }

  // Eliminar trabalhador
  async function eliminarTrabalhador(id) {
    try {
      await api.delete(`/trabalhadores/${id}`)

      trabalhadores.value = trabalhadores.value.filter(
        t => Number(t.id) !== Number(id)
      )

      return true

    } catch (e) {
      console.error('Erro ao eliminar trabalhador:', e)
      throw e
    }
  }

  return {
    trabalhadores,
    carregando,
    erro,
    carregarTrabalhadores,
    adicionarTrabalhador,
    atualizarTrabalhador,
    atualizarSalario,
    alterarEstado,
    eliminarTrabalhador
  }
})