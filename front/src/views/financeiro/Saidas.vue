<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

const categorias = [
  'Salários', 'Subsídios e horas extras', 'Electricidade', 'Água',
  'Internet e comunicação', 'Produtos de limpeza', 'Material de escritório',
  'Manutenção', 'Equipamentos', 'Eventos escolares', 'Transporte',
  'Alimentação', 'Livros e manuais', 'Material desportivo',
  'Impressão e fotocópias', 'Outras despesas'
]

const tiposAssociacao = [
  { valor: 'trabalhador', nome: 'Trabalhador', icone: '👨‍💼' },
  { valor: 'fornecedor', nome: 'Fornecedor', icone: '🏢' },
  { valor: 'servico', nome: 'Serviço', icone: '⚡' },
  { valor: 'evento', nome: 'Evento', icone: '🎓' },
  { valor: 'equipamento', nome: 'Equipamento', icone: '💻' },
  { valor: 'grupo', nome: 'Grupo de trabalhadores', icone: '👥' },
  { valor: 'outra', nome: 'Outra finalidade', icone: '📌' }
]

const metodosPagamento = [
  'Dinheiro', 'Transferência bancária', 'Multicaixa', 'TPA', 'Cheque', 'Outro'
]

const trabalhadoresDisponiveis = ref([
  { id: 1, nome: 'António Francisco', funcao: 'Professor' },
  { id: 2, nome: 'Maria Domingos', funcao: 'Secretária' },
  { id: 3, nome: 'Pedro Sebastião', funcao: 'Contabilista' }
])

const fornecedoresDisponiveis = ref([
  { id: 1, nome: 'Comercial Kiala', actividade: 'Material escolar' },
  { id: 2, nome: 'Electro Serviços', actividade: 'Equipamentos eléctricos' },
  { id: 3, nome: 'Limpa Tudo', actividade: 'Produtos de limpeza' }
])

const formularioInicial = () => ({
  categoria: '',
  descricao: '',
  valor: '',
  data: new Date().toISOString().slice(0, 10),
  metodo: 'Dinheiro',
  referencia: '',
  tipoAssociacao: '',
  trabalhadorId: '',
  trabalhadoresIds: [],
  fornecedorId: '',
  servico: '',
  evento: '',
  equipamento: '',
  outraFinalidade: '',
  observacoes: ''
})

const novaSaida = ref(formularioInicial())
const pesquisaTrabalhador = ref('')
const pesquisaHistorico = ref('')
const filtroCategoria = ref('')
const erro = ref('')
const notificacao = ref('')

const registos = ref([
  {
    id: 1,
    categoria: 'Electricidade',
    descricao: 'Pagamento da factura de energia',
    valor: 45000,
    data: '2026-12-09',
    metodo: 'Transferência bancária',
    associacao: 'Serviço de electricidade'
  },
  {
    id: 2,
    categoria: 'Produtos de limpeza',
    descricao: 'Compra de produtos de limpeza',
    valor: 18000,
    data: '2026-12-10',
    metodo: 'Dinheiro',
    associacao: 'Limpa Tudo'
  }
])

const totalSaidas = computed(() =>
  registos.value.reduce((total, item) => total + item.valor, 0)
)

const trabalhadoresFiltrados = computed(() => {
  const pesquisa = pesquisaTrabalhador.value.toLowerCase()

  return trabalhadoresDisponiveis.value.filter(trabalhador =>
    `${trabalhador.nome} ${trabalhador.funcao}`.toLowerCase().includes(pesquisa)
  )
})

const trabalhadoresSelecionados = computed(() =>
  trabalhadoresDisponiveis.value.filter(trabalhador =>
    novaSaida.value.trabalhadoresIds.includes(trabalhador.id)
  )
)

const registosFiltrados = computed(() =>
  registos.value.filter(item => {
    const pesquisa = `${item.descricao} ${item.categoria} ${item.associacao}`
      .toLowerCase()
      .includes(pesquisaHistorico.value.toLowerCase())

    const categoria = !filtroCategoria.value ||
      item.categoria === filtroCategoria.value

    return pesquisa && categoria
  })
)

const formatarValor = valor =>
  new Intl.NumberFormat('pt-AO', {
    style: 'currency',
    currency: 'AOA',
    maximumFractionDigits: 2
  }).format(valor)

const formatarData = data =>
  data ? new Date(`${data}T00:00:00`).toLocaleDateString('pt-PT') : '-'

const obterAssociacao = () => {
  const dados = novaSaida.value

  if (dados.tipoAssociacao === 'trabalhador') {
    const trabalhador = trabalhadoresDisponiveis.value.find(
      item => item.id === Number(dados.trabalhadorId)
    )
    return trabalhador ? trabalhador.nome : ''
  }

  if (dados.tipoAssociacao === 'fornecedor') {
    const fornecedor = fornecedoresDisponiveis.value.find(
      item => item.id === Number(dados.fornecedorId)
    )
    return fornecedor ? fornecedor.nome : ''
  }

  if (dados.tipoAssociacao === 'servico') return dados.servico.trim()
  if (dados.tipoAssociacao === 'evento') return dados.evento.trim()
  if (dados.tipoAssociacao === 'equipamento') return dados.equipamento.trim()

  if (dados.tipoAssociacao === 'grupo') {
    return `${dados.trabalhadoresIds.length} trabalhadores associados`
  }

  if (dados.tipoAssociacao === 'outra') {
    return dados.outraFinalidade.trim()
  }

  return ''
}

const validarAssociacao = () => {
  const dados = novaSaida.value

  if (!dados.tipoAssociacao) return 'Seleccione o tipo de associação.'

  if (dados.tipoAssociacao === 'trabalhador' && !dados.trabalhadorId) {
    return 'Seleccione o trabalhador.'
  }

  if (dados.tipoAssociacao === 'grupo' && !dados.trabalhadoresIds.length) {
    return 'Seleccione pelo menos um trabalhador.'
  }

  if (dados.tipoAssociacao === 'fornecedor' && !dados.fornecedorId) {
    return 'Seleccione o fornecedor.'
  }

  if (dados.tipoAssociacao === 'servico' && !dados.servico.trim()) {
    return 'Identifique o serviço associado.'
  }

  if (dados.tipoAssociacao === 'evento' && !dados.evento.trim()) {
    return 'Identifique o evento associado.'
  }

  if (dados.tipoAssociacao === 'equipamento' && !dados.equipamento.trim()) {
    return 'Identifique o equipamento associado.'
  }

  if (dados.tipoAssociacao === 'outra' && !dados.outraFinalidade.trim()) {
    return 'Descreva a finalidade da despesa.'
  }

  return ''
}

const mudarTipoAssociacao = () => {
  novaSaida.value.trabalhadorId = ''
  novaSaida.value.trabalhadoresIds = []
  novaSaida.value.fornecedorId = ''
  novaSaida.value.servico = ''
  novaSaida.value.evento = ''
  novaSaida.value.equipamento = ''
  novaSaida.value.outraFinalidade = ''
  erro.value = ''
}

const alternarTrabalhador = id => {
  const ids = novaSaida.value.trabalhadoresIds

  novaSaida.value.trabalhadoresIds = ids.includes(id)
    ? ids.filter(item => item !== id)
    : [...ids, id]
}

const limparFormulario = () => {
  novaSaida.value = formularioInicial()
  pesquisaTrabalhador.value = ''
  erro.value = ''
}

const registarSaida = () => {
  erro.value = ''
  const dados = novaSaida.value

  if (!dados.categoria || !dados.descricao.trim() ||
      !dados.valor || !dados.data) {
    erro.value = 'Preencha todos os campos obrigatórios.'
    return
  }

  if (Number(dados.valor) <= 0) {
    erro.value = 'O valor deve ser superior a zero.'
    return
  }

  const erroAssociacao = validarAssociacao()

  if (erroAssociacao) {
    erro.value = erroAssociacao
    return
  }

  const associacao = obterAssociacao()

  if (!associacao) {
    erro.value = 'Não foi possível identificar a finalidade da despesa.'
    return
  }

  const trabalhadorIds = dados.tipoAssociacao === 'trabalhador'
    ? [Number(dados.trabalhadorId)]
    : dados.tipoAssociacao === 'grupo'
      ? [...dados.trabalhadoresIds]
      : []

  registos.value.unshift({
    id: Date.now(),
    categoria: dados.categoria,
    descricao: dados.descricao.trim(),
    valor: Number(dados.valor),
    data: dados.data,
    metodo: dados.metodo,
    referencia: dados.referencia,
    tipoAssociacao: dados.tipoAssociacao,
    associacao,
    trabalhadorIds,
    fornecedorId: dados.tipoAssociacao === 'fornecedor'
      ? Number(dados.fornecedorId)
      : null,
    observacoes: dados.observacoes
  })

  notificacao.value = 'Saída registada com sucesso!'
  limparFormulario()

  setTimeout(() => {
    notificacao.value = ''
  }, 3500)
}
</script>

<template>
  <div class="saidas-page">

    <header class="page-header">
      <div>
        <button class="voltar" @click="router.push('/pagamentos')">
          ← Voltar ao financeiro
        </button>
        <h1>Registo de saídas</h1>
        <p>Gestão de despesas e identificação do destino do dinheiro.</p>
      </div>
      <div class="header-icon">↙</div>
    </header>

     <aside class="painel-lateral">
        <div class="painel-card destaque">
          <span class="painel-icone">💸</span>
          <p>Total de despesas registadas</p>
          <h2>{{ formatarValor(totalSaidas) }}</h2>
          <small>Saídas demonstrativas</small>
        </div>

        <div class="painel-card">
          <h3>Regras de registo</h3>
          <div class="regra">
            <span>✓</span>
            <p>Todas as despesas devem ter uma finalidade identificada.</p>
          </div>
          <div class="regra">
            <span>✓</span>
            <p>Pagamentos a trabalhadores devem identificar os beneficiários.</p>
          </div>
          <div class="regra">
            <span>✓</span>
            <p>Fornecedores e serviços devem estar identificados.</p>
          </div>
        </div>

        <div class="painel-card informacao">
          <span>ℹ️</span>
          <div>
            <strong>Dados demonstrativos</strong>
            <p>Os dados desta versão ficam apenas na memória do navegador. A integração com a API será feita posteriormente.</p>
          </div>
        </div>
      </aside>

    <section class="resumo">
      

      <div class="resumo-card">
        <span>Quantidade de registos</span>
        <strong>{{ registos.length }}</strong>
        <small>Saídas registadas</small>
      </div>

      <div class="resumo-card">
        <span>Associações obrigatórias</span>
        <strong>100%</strong>
        <small>Todas as despesas identificadas</small>
      </div>
    </section>

    <div v-if="notificacao" class="notificacao">
      ✓ {{ notificacao }}
    </div>

    <!-- PRIMEIRO: HISTÓRICO DE SAÍDAS -->
    <section class="tabela-card">
      <div class="tabela-header">
        <div>
          <h2>Saídas recentes</h2>
          <p>Histórico dos movimentos registados.</p>
        </div>

        <div class="filtros">
          <input v-model="pesquisaHistorico" placeholder="Pesquisar..." />

          <select v-model="filtroCategoria">
            <option value="">Todas as categorias</option>
            <option v-for="categoria in categorias" :key="categoria">
              {{ categoria }}
            </option>
          </select>
        </div>
      </div>

      <div class="tabela-scroll">
        <table>
          <thead>
            <tr>
              <th>Descrição</th>
              <th>Categoria</th>
              <th>Associação</th>
              <th>Data</th>
              <th>Método</th>
              <th>Valor</th>
            </tr>
          </thead>

          <tbody>
            <tr v-for="item in registosFiltrados" :key="item.id">
              <td><strong>{{ item.descricao }}</strong></td>
              <td><span class="categoria-tag">{{ item.categoria }}</span></td>
              <td>{{ item.associacao }}</td>
              <td>{{ formatarData(item.data) }}</td>
              <td>{{ item.metodo }}</td>
              <td class="valor">{{ formatarValor(item.valor) }}</td>
            </tr>

            <tr v-if="registosFiltrados.length === 0">
              <td colspan="6" class="vazio-tabela">
                Nenhuma saída encontrada.
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>

    <!-- DEPOIS: FORMULÁRIO DE REGISTO -->
    <div class="conteudo">

      <section class="formulario-card">
        <div class="card-titulo">
          <div>
            <h2>Nova saída</h2>
            <p>Preencha os dados da despesa.</p>
          </div>
          <span class="etiqueta">SAÍDA</span>
        </div>

        <form @submit.prevent="registarSaida">

          <div class="secao-titulo">
            <span>01</span>
            <div>
              <h3>Dados da despesa</h3>
              <p>Identifique o valor e a natureza da despesa.</p>
            </div>
          </div>

          <div class="campo">
            <label>Categoria <b>*</b></label>
            <select v-model="novaSaida.categoria">
              <option value="">Seleccione a categoria</option>
              <option v-for="categoria in categorias" :key="categoria">
                {{ categoria }}
              </option>
            </select>
          </div>

          <div class="campo">
            <label>Descrição <b>*</b></label>
            <input
              v-model="novaSaida.descricao"
              placeholder="Ex.: Pagamento da factura de electricidade"
            />
          </div>

          <div class="campos-duplos">
            <div class="campo">
              <label>Valor (Kz) <b>*</b></label>
              <input
                v-model="novaSaida.valor"
                type="number"
                min="1"
                step="0.01"
                placeholder="0,00"
              />
            </div>

            <div class="campo">
              <label>Data <b>*</b></label>
              <input v-model="novaSaida.data" type="date" />
            </div>
          </div>

          <div class="campos-duplos">
            <div class="campo">
              <label>Método de pagamento</label>
              <select v-model="novaSaida.metodo">
                <option v-for="metodo in metodosPagamento" :key="metodo">
                  {{ metodo }}
                </option>
              </select>
            </div>

            <div class="campo">
              <label>Referência</label>
              <input
                v-model="novaSaida.referencia"
                placeholder="Nº de comprovativo"
              />
            </div>
          </div>

          <div class="separador"></div>

          <div class="secao-titulo">
            <span>02</span>
            <div>
              <h3>Associação obrigatória</h3>
              <p>Quem recebeu ou qual foi a finalidade desta despesa?</p>
            </div>
          </div>

          <div class="campo">
            <label>Tipo de associação <b>*</b></label>

            <div class="tipos-associacao">
              <button
                v-for="tipo in tiposAssociacao"
                :key="tipo.valor"
                type="button"
                class="tipo-opcao"
                :class="{ ativo: novaSaida.tipoAssociacao === tipo.valor }"
                @click="novaSaida.tipoAssociacao = tipo.valor; mudarTipoAssociacao()"
              >
                <span>{{ tipo.icone }}</span>
                <small>{{ tipo.nome }}</small>
              </button>
            </div>
          </div>

          <div v-if="novaSaida.tipoAssociacao === 'trabalhador'" class="associacao-box">
            <div class="campo">
              <label>Trabalhador <b>*</b></label>
              <select v-model="novaSaida.trabalhadorId">
                <option value="">Seleccione o trabalhador</option>
                <option
                  v-for="trabalhador in trabalhadoresDisponiveis"
                  :key="trabalhador.id"
                  :value="trabalhador.id"
                >
                  {{ trabalhador.nome }} — {{ trabalhador.funcao }}
                </option>
              </select>
            </div>
          </div>

          <div v-if="novaSaida.tipoAssociacao === 'grupo'" class="associacao-box">
            <div class="campo">
              <label>Pesquisar trabalhador</label>
              <input
                v-model="pesquisaTrabalhador"
                placeholder="Nome ou função..."
              />
            </div>

            <div class="contador-selecionados">
              {{ novaSaida.trabalhadoresIds.length }} trabalhador(es) seleccionado(s)
            </div>

            <div class="lista-pessoas">
              <button
                v-for="trabalhador in trabalhadoresFiltrados"
                :key="trabalhador.id"
                type="button"
                class="pessoa-opcao"
                :class="{ selecionado: novaSaida.trabalhadoresIds.includes(trabalhador.id) }"
                @click="alternarTrabalhador(trabalhador.id)"
              >
                <span class="avatar">👨‍💼</span>
                <span class="pessoa-info">
                  <strong>{{ trabalhador.nome }}</strong>
                  <small>{{ trabalhador.funcao }}</small>
                </span>
                <span>
                  {{ novaSaida.trabalhadoresIds.includes(trabalhador.id) ? '✓' : '+' }}
                </span>
              </button>
            </div>

            <div v-if="trabalhadoresSelecionados.length" class="selecionados">
              <strong>Trabalhadores associados:</strong>
              <span v-for="pessoa in trabalhadoresSelecionados" :key="pessoa.id">
                {{ pessoa.nome }}
              </span>
            </div>
          </div>

          <div v-if="novaSaida.tipoAssociacao === 'fornecedor'" class="associacao-box">
            <div class="campo">
              <label>Fornecedor <b>*</b></label>
              <select v-model="novaSaida.fornecedorId">
                <option value="">Seleccione o fornecedor</option>
                <option
                  v-for="fornecedor in fornecedoresDisponiveis"
                  :key="fornecedor.id"
                  :value="fornecedor.id"
                >
                  {{ fornecedor.nome }} — {{ fornecedor.actividade }}
                </option>
              </select>
            </div>
          </div>

          <div v-if="novaSaida.tipoAssociacao === 'servico'" class="associacao-box">
            <div class="campo">
              <label>Serviço <b>*</b></label>
              <select v-model="novaSaida.servico">
                <option value="">Seleccione o serviço</option>
                <option>Electricidade</option>
                <option>Abastecimento de água</option>
                <option>Internet</option>
                <option>Telefone</option>
                <option>Transporte escolar</option>
                <option>Recolha de resíduos</option>
                <option>Outro serviço identificado</option>
              </select>
            </div>
          </div>

          <div v-if="novaSaida.tipoAssociacao === 'evento'" class="associacao-box">
            <div class="campo">
              <label>Nome do evento <b>*</b></label>
              <input
                v-model="novaSaida.evento"
                placeholder="Ex.: Cerimónia de encerramento do ano lectivo"
              />
            </div>
          </div>

          <div v-if="novaSaida.tipoAssociacao === 'equipamento'" class="associacao-box">
            <div class="campo">
              <label>Equipamento ou finalidade <b>*</b></label>
              <input
                v-model="novaSaida.equipamento"
                placeholder="Ex.: Aquisição de 5 computadores"
              />
            </div>
          </div>

          <div v-if="novaSaida.tipoAssociacao === 'outra'" class="associacao-box">
            <div class="campo">
              <label>Identificação da finalidade <b>*</b></label>
              <input
                v-model="novaSaida.outraFinalidade"
                placeholder="Descreva concretamente a finalidade"
              />
            </div>
          </div>

          <div class="separador"></div>

          <div class="campo">
            <label>Observações</label>
            <textarea
              v-model="novaSaida.observacoes"
              rows="3"
              placeholder="Informações adicionais..."
            ></textarea>
          </div>

          <div v-if="erro" class="erro">⚠ {{ erro }}</div>

          <div class="acoes">
            <button type="button" class="btn-secundario" @click="limparFormulario">
              Limpar
            </button>
            <button type="submit" class="btn-principal">
              Registar saída →
            </button>
          </div>
        </form>
      </section>

     

    </div>
  </div>
</template>

<style scoped>
* { box-sizing: border-box; }

.saidas-page {
  padding: 65px 28px 28px;
  color: #172b4d;
  background: #f5f7fb;
  min-height: 100%;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
}

.voltar {
  border: none;
  background: transparent;
  color: #64748b;
  cursor: pointer;
  font-weight: 600;
  margin-bottom: 12px;
}

.page-header h1 { font-size: 27px; font-weight: 800; margin: 0; }

.page-header p, .card-titulo p, .secao-titulo p, .tabela-header p {
  color: #8491a5;
  font-size: 13px;
  margin: 6px 0 0;
}

.header-icon {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  display: grid;
  place-items: center;
  background: #fff0e9;
  color: #d46b36;
  font-size: 25px;
}

.resumo {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  margin-bottom: 22px;
}

.resumo-card, .formulario-card, .painel-card, .tabela-card {
  background: white;
  border: 1px solid #e9edf4;
  border-radius: 14px;
}

.resumo-card { padding: 20px; }
.resumo-card span { display: block; font-size: 12px; color: #8290a5; }
.resumo-card strong { display: block; font-size: 23px; margin: 9px 0 5px; }
.resumo-card small { color: #a0aaba; font-size: 11px; }

.conteudo {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 290px;
  gap: 20px;
  align-items: start;
}

.formulario-card { padding: 25px; }

.card-titulo {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 28px;
}

.card-titulo h2, .tabela-header h2 {
  font-size: 19px;
  margin: 0;
  font-weight: 800;
}

.etiqueta {
  background: #fff0e9;
  color: #d46b36;
  padding: 7px 12px;
  border-radius: 7px;
  font-size: 10px;
  font-weight: 800;
}

.secao-titulo {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 25px 0 18px;
}

.secao-titulo > span {
  background: #eaf0ff;
  color: #315cbb;
  border-radius: 9px;
  width: 35px;
  height: 35px;
  display: grid;
  place-items: center;
  font-size: 12px;
  font-weight: 800;
}

.secao-titulo h3 { font-size: 14px; margin: 0; }

.campo {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 17px;
}

.campo label { font-size: 12px; font-weight: 700; color: #465670; }
.campo label b { color: #e05252; }

.campo input, .campo select, .campo textarea,
.filtros input, .filtros select {
  width: 100%;
  padding: 12px 13px;
  border: 1px solid #e0e6ef;
  border-radius: 8px;
  outline: none;
  font: inherit;
  font-size: 12px;
  color: #34445e;
  background: white;
}

.campo input:focus, .campo select:focus, .campo textarea:focus {
  border-color: #4169c8;
  box-shadow: 0 0 0 3px #4169c81a;
}

.campos-duplos {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 15px;
}

.separador { height: 1px; background: #edf0f5; margin: 25px 0; }

.tipos-associacao {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 9px;
}

.tipo-opcao {
  min-height: 85px;
  border: 1px solid #e1e7f0;
  border-radius: 10px;
  background: white;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  gap: 7px;
  color: #53647d;
}

.tipo-opcao span { font-size: 21px; }
.tipo-opcao small { font-size: 10px; font-weight: 700; }

.tipo-opcao.ativo {
  border-color: #d46b36;
  background: #fff5ef;
  color: #c15d2a;
}

.associacao-box {
  background: #f7f9fd;
  border: 1px solid #e8edf5;
  border-radius: 11px;
  padding: 16px;
  margin-top: 12px;
}

.lista-pessoas {
  display: flex;
  flex-direction: column;
  gap: 7px;
  max-height: 230px;
  overflow-y: auto;
}

.pessoa-opcao {
  display: flex;
  align-items: center;
  gap: 10px;
  text-align: left;
  width: 100%;
  padding: 10px;
  border: 1px solid #e8edf5;
  border-radius: 9px;
  background: white;
  cursor: pointer;
  color: #34445e;
}

.pessoa-opcao.selecionado {
  border-color: #d46b36;
  background: #fff5ef;
}

.avatar {
  width: 34px;
  height: 34px;
  border-radius: 9px;
  background: #edf2fa;
  display: grid;
  place-items: center;
}

.pessoa-info { display: flex; flex-direction: column; gap: 4px; flex: 1; }
.pessoa-info strong { font-size: 12px; }
.pessoa-info small { font-size: 10px; color: #8b98aa; }

.contador-selecionados {
  color: #c15d2a;
  font-size: 12px;
  font-weight: 800;
  margin-bottom: 12px;
}

.selecionados {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
  margin-top: 12px;
}

.selecionados strong { width: 100%; font-size: 11px; }

.selecionados span {
  background: #fff0e9;
  color: #c15d2a;
  border-radius: 20px;
  padding: 5px 9px;
  font-size: 10px;
}

.acoes {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 25px;
}

.btn-secundario, .btn-principal {
  border: none;
  border-radius: 8px;
  padding: 12px 19px;
  cursor: pointer;
  font-weight: 700;
  font-size: 12px;
}

.btn-secundario { background: #edf1f6; color: #53647d; }
.btn-principal { background: #1c3970; color: white; }
.btn-principal:hover { background: #284c8e; }

.painel-lateral { display: flex; flex-direction: column; gap: 15px; }
.painel-card { padding: 19px; }

.painel-card.destaque {
  background: linear-gradient(135deg, #783f2c, #bd7047);
  color: white;
  border: none;
}

.painel-icone { font-size: 23px; }
.painel-card.destaque p { font-size: 12px; opacity: .8; margin: 15px 0 7px; }
.painel-card.destaque h2 { font-size: 23px; margin: 0 0 8px; }
.painel-card.destaque small { font-size: 10px; opacity: .7; }
.painel-card h3 { font-size: 14px; margin: 0 0 17px; }

.regra {
  display: flex;
  align-items: flex-start;
  gap: 9px;
  margin-bottom: 14px;
}

.regra span { color: #15945b; font-weight: 800; }

.regra p {
  margin: 0;
  font-size: 11px;
  line-height: 1.6;
  color: #64748b;
}

.painel-card.informacao {
  display: flex;
  gap: 10px;
  background: #fff9e9;
  border-color: #f5e8c4;
}

.informacao > span { font-size: 18px; }
.informacao strong { font-size: 11px; }
.informacao p { font-size: 10px; line-height: 1.6; color: #8b7950; }

.notificacao {
  background: #e8f8ef;
  color: #16834e;
  padding: 13px 16px;
  border-radius: 9px;
  margin-bottom: 18px;
  font-size: 13px;
  font-weight: 700;
}

.erro {
  background: #fff0f0;
  color: #c53c3c;
  border: 1px solid #ffd7d7;
  border-radius: 8px;
  padding: 12px;
  font-size: 12px;
  margin-top: 15px;
}

.tabela-card { margin-top: 22px; padding: 22px; }

.tabela-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 15px;
  margin-bottom: 20px;
}

.filtros { display: flex; gap: 9px; }
.filtros input, .filtros select { width: 180px; padding: 9px; }
.tabela-scroll { overflow-x: auto; }

table { width: 100%; border-collapse: collapse; min-width: 750px; }

th {
  text-align: left;
  color: #8996a9;
  font-size: 10px;
  text-transform: uppercase;
  padding: 13px 10px;
  background: #f8f9fc;
}

td {
  padding: 15px 10px;
  border-bottom: 1px solid #edf0f5;
  font-size: 11px;
  color: #58677e;
}

td strong { color: #34445e; }

.categoria-tag {
  background: #fff0e9;
  color: #c15d2a;
  padding: 5px 8px;
  border-radius: 5px;
  font-size: 10px;
}

.valor { color: #c15d2a; font-weight: 800; white-space: nowrap; }
.vazio-tabela { text-align: center; padding: 30px; }

@media(max-width: 1050px) {
  .conteudo { grid-template-columns: 1fr; }
  .painel-lateral { display: grid; grid-template-columns: repeat(2, 1fr); }
  .painel-card.informacao { grid-column: span 2; }
}

@media(max-width: 700px) {
  .saidas-page { padding: 45px 15px 15px; }
  .resumo { grid-template-columns: 1fr; }
  .campos-duplos { grid-template-columns: 1fr; }
  .tipos-associacao { grid-template-columns: repeat(2, 1fr); }
  .painel-lateral { display: flex; }
  .painel-card.informacao { grid-column: auto; }
  .tabela-header { align-items: flex-start; flex-direction: column; }
  .filtros { width: 100%; flex-direction: column; }
  .filtros input, .filtros select { width: 100%; }
  .acoes { flex-direction: column-reverse; }
  .acoes button { width: 100%; }
}
</style>