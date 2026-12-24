
import { defineStore } from 'pinia'
import api from '../services/api.js'

export const usePrecarioStore = defineStore('precario', {
  state: () => ({
    precarios: [],
    carregando: false,
    erro: null
  }),

  getters: {
    totalPrecarios: (state) => state.precarios.length,

    precariosActivos: (state) =>
      state.precarios.filter(item => item.ativo === true),

    precariosInactivos: (state) =>
      state.precarios.filter(item => item.ativo === false)
  },

  actions: {
    // =====================================================
    // NORMALIZAR DADOS RECEBIDOS DO BACKEND
    // =====================================================

    normalizarPrecario(dados) {
      return {
        ...dados,

        cursoId: dados.curso?.id
          ? String(dados.curso.id)
          : '',

        cursoNome: dados.curso?.nome || '',

        historico: Array.isArray(dados.historico)
          ? dados.historico.map(item => ({
              id: item.id,
              valorAnterior: Number(item.valorAnterior || 0),
              valorNovo: Number(item.valorNovo || 0),
              data: item.data
            }))
          : [],

        valor: Number(dados.valor || 0),
        ativo: dados.ativo === true
      }
    },

    // =====================================================
    // PREPARAR DADOS PARA O BACKEND
    // =====================================================

    prepararDados(dados) {
      const payload = {
        nome: dados.nome,
        categoria: dados.categoria,
        descricao: dados.descricao || '',
        nivelEnsino: dados.nivelEnsino,
        abrangencia: dados.abrangencia,
        classe: dados.classe || null,
        valor: Number(dados.valor),
        periodicidade: dados.periodicidade,
        ativo: dados.ativo
      }

      if (
        ['curso', 'classe_curso'].includes(dados.abrangencia) &&
        dados.cursoId
      ) {
        payload.curso = {
          id: Number(dados.cursoId)
        }
      } else {
        payload.curso = null
      }

      return payload
    },

    // =====================================================
    // CARREGAR TODOS OS PREÇÁRIOS
    // =====================================================

    async carregarPrecarios() {
      this.carregando = true
      this.erro = null

      try {
        const resposta = await api.get('/precarios')

        this.precarios = Array.isArray(resposta.data)
          ? resposta.data.map(item => this.normalizarPrecario(item))
          : []

        return this.precarios
      } catch (erro) {
        this.erro =
          erro.response?.data?.message ||
          erro.response?.data?.error ||
          'Não foi possível carregar o Preçário.'

        console.error('Erro ao carregar Preçário:', erro)

        throw erro
      } finally {
        this.carregando = false
      }
    },

    // =====================================================
    // ADICIONAR SERVIÇO
    // =====================================================

    async adicionarPrecario(dados) {
      this.erro = null

      try {
        const payload = this.prepararDados(dados)

        const resposta = await api.post('/precarios', payload)

        const novoPrecario = this.normalizarPrecario(resposta.data)

        this.precarios.unshift(novoPrecario)

        return novoPrecario
      } catch (erro) {
        this.erro =
          erro.response?.data?.message ||
          erro.response?.data?.error ||
          'Não foi possível adicionar o serviço.'

        console.error('Erro ao adicionar Preçário:', erro)

        throw erro
      }
    },

    // =====================================================
    // ACTUALIZAR SERVIÇO
    // =====================================================

    async atualizarPrecario(id, dados) {
      this.erro = null

      try {
        const payload = this.prepararDados(dados)

        const resposta = await api.put(
          `/precarios/${id}`,
          payload
        )

        const actualizado = this.normalizarPrecario(resposta.data)

        const indice = this.precarios.findIndex(
          item => String(item.id) === String(id)
        )

        if (indice !== -1) {
          this.precarios.splice(indice, 1, actualizado)
        }

        return actualizado
      } catch (erro) {
        this.erro =
          erro.response?.data?.message ||
          erro.response?.data?.error ||
          'Não foi possível actualizar o serviço.'

        console.error('Erro ao actualizar Preçário:', erro)

        throw erro
      }
    },

    // =====================================================
    // ELIMINAR SERVIÇO
    // =====================================================

    async eliminarPrecario(id) {
      this.erro = null

      try {
        await api.delete(`/precarios/${id}`)

        this.precarios = this.precarios.filter(
          item => String(item.id) !== String(id)
        )

        return true
      } catch (erro) {
        this.erro =
          erro.response?.data?.message ||
          erro.response?.data?.error ||
          'Não foi possível eliminar o serviço.'

        console.error('Erro ao eliminar Preçário:', erro)

        throw erro
      }
    },

    // =====================================================
    // ACTUALIZAR ESTADO ACTIVO / INACTIVO
    // =====================================================

    async alternarEstado(id) {
      const servico = this.precarios.find(
        item => String(item.id) === String(id)
      )

      if (!servico) {
        throw new Error('Serviço não encontrado.')
      }

      return this.atualizarPrecario(id, {
        ...servico,
        cursoId: servico.cursoId,
        ativo: !servico.ativo
      })
    }
  }
})
