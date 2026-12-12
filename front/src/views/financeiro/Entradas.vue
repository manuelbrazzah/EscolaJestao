
<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

const categorias = [
  'Matrícula',
  'Confirmação de matrícula',
  'Propinas',
  'Taxas de provas',
  'Actividades escolares',
  'Emissão de certificados',
  'Declarações',
  'Cartões de estudante',
  'Venda de uniformes',
  'Venda de material escolar',
  'Excursões',
  'Aluguer de espaços',
  'Doações e patrocínios',
  'Outros serviços',
  'Outras entradas'
]

const tiposAssociacao = [
  { valor: 'aluno', nome: 'Aluno individual', icone: '👨‍🎓' },
  { valor: 'grupo', nome: 'Grupo de alunos', icone: '👥' },
  { valor: 'turma', nome: 'Turma ou classe', icone: '🏫' },
  { valor: 'trabalhador', nome: 'Trabalhador', icone: '👨‍💼' },
  { valor: 'encarregado', nome: 'Encarregado', icone: '👪' },
  { valor: 'entidade', nome: 'Entidade externa', icone: '🏢' },
  { valor: 'outra', nome: 'Outra origem', icone: '📌' }
]

const metodosPagamento = [
  'Dinheiro',
  'Transferência bancária',
  'Multicaixa',
  'TPA',
  'Depósito bancário',
  'Outro'
]

const alunosDisponiveis = ref([
  { id: 1, nome: 'João Manuel', processo: 'JAS001', classe: '10ª Classe', turma: 'A' },
  { id: 2, nome: 'Maria José', processo: 'JAS002', classe: '10ª Classe', turma: 'A' },
  { id: 3, nome: 'Pedro António', processo: 'JAS003', classe: '10ª Classe', turma: 'A' },
  { id: 4, nome: 'Ana Paula', processo: 'JAS004', classe: '11ª Classe', turma: 'B' },
  { id: 5, nome: 'Carlos Miguel', processo: 'JAS005', classe: '11ª Classe', turma: 'B' }
])

const trabalhadoresDisponiveis = ref([
  { id: 1, nome: 'António Francisco', funcao: 'Professor' },
  { id: 2, nome: 'Maria Domingos', funcao: 'Secretária' },
  { id: 3, nome: 'Pedro Sebastião', funcao: 'Contabilista' }
])

const formularioInicial = () => ({
  categoria: '',
  descricao: '',
  valor: '',
  data: new Date().toISOString().slice(0, 10),
  metodo: 'Dinheiro',
  referencia: '',
  tipoAssociacao: '',
  alunoId: '',
  alunosIds: [],
  classe: '',
  turma: '',
  trabalhadorId: '',
  nomeEncarregado: '',
  entidade: '',
  outraOrigem: '',
  observacoes: ''
})

const novoRegisto = ref(formularioInicial())

const pesquisaAluno = ref('')
const pesquisaRegistos = ref('')
const filtroCategoria = ref('')
const erro = ref('')
const notificacao = ref('')

const registos = ref([
  {
    id: 1,
    categoria: 'Matrícula',
    descricao: 'Matrícula de João Manuel',
    valor: 15000,
    data: '2026-12-10',
    metodo: 'Dinheiro',
    associacao: 'João Manuel',
    tipoAssociacao: 'aluno'
  },
  {
    id: 2,
    categoria: 'Propinas',
    descricao: 'Propinas de grupo',
    valor: 25000,
    data: '2026-12-10',
    metodo: 'Transferência bancária',
    associacao: '10ª Classe - Turma A (3 alunos)',
    tipoAssociacao: 'grupo'
  }
])

const totalEntradas = computed(() =>
  registos.value.reduce((total, item) => total + item.valor, 0)
)

const alunosFiltrados = computed(() => {
  const pesquisa = pesquisaAluno.value.toLowerCase()

  return alunosDisponiveis.value.filter(aluno =>
    `${aluno.nome} ${aluno.processo} ${aluno.classe} ${aluno.turma}`
      .toLowerCase()
      .includes(pesquisa)
  )
})

const alunosSelecionados = computed(() =>
  alunosDisponiveis.value.filter(aluno =>
    novoRegisto.value.alunosIds.includes(aluno.id)
  )
)

const registosFiltrados = computed(() =>
  registos.value.filter(item => {
    const correspondePesquisa =
      `${item.descricao} ${item.categoria} ${item.associacao}`
        .toLowerCase()
        .includes(pesquisaRegistos.value.toLowerCase())

    const correspondeCategoria =
      !filtroCategoria.value || item.categoria === filtroCategoria.value

    return correspondePesquisa && correspondeCategoria
  })
)

const formatarValor = valor =>
  new Intl.NumberFormat('pt-AO', {
    style: 'currency',
    currency: 'AOA',
    maximumFractionDigits: 2
  }).format(valor)

const formatarData = data => {
  if (!data) return '-'
  return new Date(`${data}T00:00:00`).toLocaleDateString('pt-PT')
}

const obterAssociacao = () => {
  const dados = novoRegisto.value

  if (dados.tipoAssociacao === 'aluno') {
    const aluno = alunosDisponiveis.value.find(
      item => item.id === Number(dados.alunoId)
    )
    return aluno ? aluno.nome : ''
  }

  if (dados.tipoAssociacao === 'grupo') {
    return `${dados.alunosIds.length} alunos associados`
  }

  if (dados.tipoAssociacao === 'turma') {
    return `${dados.classe} - Turma ${dados.turma}`
  }

  if (dados.tipoAssociacao === 'trabalhador') {
    const trabalhador = trabalhadoresDisponiveis.value.find(
      item => item.id === Number(dados.trabalhadorId)
    )
    return trabalhador ? trabalhador.nome : ''
  }

  if (dados.tipoAssociacao === 'encarregado') {
    return dados.nomeEncarregado.trim()
  }

  if (dados.tipoAssociacao === 'entidade') {
    return dados.entidade.trim()
  }

  if (dados.tipoAssociacao === 'outra') {
    return dados.outraOrigem.trim()
  }

  return ''
}

const validarAssociacao = () => {
  const dados = novoRegisto.value

  if (!dados.tipoAssociacao) {
    return 'Seleccione o tipo de associação.'
  }

  if (dados.tipoAssociacao === 'aluno' && !dados.alunoId) {
    return 'Seleccione o aluno associado.'
  }

  if (dados.tipoAssociacao === 'grupo' && dados.alunosIds.length === 0) {
    return 'Seleccione pelo menos um aluno.'
  }

  if (
    dados.tipoAssociacao === 'turma' &&
    (!dados.classe || !dados.turma || dados.alunosIds.length === 0)
  ) {
    return 'Seleccione uma turma que tenha alunos associados.'
  }

  if (dados.tipoAssociacao === 'trabalhador' && !dados.trabalhadorId) {
    return 'Seleccione o trabalhador.'
  }

  if (
    dados.tipoAssociacao === 'encarregado' &&
    !dados.nomeEncarregado.trim()
  ) {
    return 'Informe o nome do encarregado.'
  }

  if (
    dados.tipoAssociacao === 'entidade' &&
    !dados.entidade.trim()
  ) {
    return 'Informe a entidade de origem.'
  }

  if (
    dados.tipoAssociacao === 'outra' &&
    !dados.outraOrigem.trim()
  ) {
    return 'Descreva a origem da entrada.'
  }

  return ''
}

const mudarTipoAssociacao = () => {
  novoRegisto.value.alunoId = ''
  novoRegisto.value.alunosIds = []
  novoRegisto.value.classe = ''
  novoRegisto.value.turma = ''
  novoRegisto.value.trabalhadorId = ''
  novoRegisto.value.nomeEncarregado = ''
  novoRegisto.value.entidade = ''
  novoRegisto.value.outraOrigem = ''
  erro.value = ''
}

const alternarAluno = id => {
  const ids = novoRegisto.value.alunosIds

  if (ids.includes(id)) {
    novoRegisto.value.alunosIds = ids.filter(item => item !== id)
  } else {
    novoRegisto.value.alunosIds = [...ids, id]
  }
}

const selecionarTurma = () => {
  const alunosDaTurma = alunosDisponiveis.value.filter(aluno =>
    aluno.classe === novoRegisto.value.classe &&
    aluno.turma === novoRegisto.value.turma
  )

  novoRegisto.value.alunosIds = alunosDaTurma.map(aluno => aluno.id)
}

const limparFormulario = () => {
  novoRegisto.value = formularioInicial()
  pesquisaAluno.value = ''
  erro.value = ''
}

const registarEntrada = () => {
  erro.value = ''

  const dados = novoRegisto.value

  if (!dados.categoria || !dados.descricao.trim() || !dados.valor || !dados.data) {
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
    erro.value = 'Não foi possível identificar a associação.'
    return
  }

  const idsAssociados = dados.tipoAssociacao === 'aluno'
    ? [Number(dados.alunoId)]
    : dados.tipoAssociacao === 'grupo' || dados.tipoAssociacao === 'turma'
      ? [...dados.alunosIds]
      : []

  const novo = {
    id: Date.now(),
    categoria: dados.categoria,
    descricao: dados.descricao.trim(),
    valor: Number(dados.valor),
    data: dados.data,
    metodo: dados.metodo,
    referencia: dados.referencia,
    tipoAssociacao: dados.tipoAssociacao,
    associacao,
    alunoIds: idsAssociados,
    trabalhadorId: dados.tipoAssociacao === 'trabalhador'
      ? Number(dados.trabalhadorId)
      : null,
    observacoes: dados.observacoes
  }

  registos.value.unshift(novo)

  notificacao.value = 'Entrada registada e associada com sucesso!'
  limparFormulario()

  setTimeout(() => {
    notificacao.value = ''
  }, 3500)
}
</script>

<template>
  <div class="entradas-page">

    <header class="page-header">
      <div>
        <button class="voltar" @click="router.push('/pagamentos')">
          ← Voltar ao financeiro
        </button>
        <h1>Registo de entradas</h1>
        <p>Gestão de receitas e identificação da sua origem.</p>
      </div>

      <div class="header-icon">↗</div>
    </header>
     
       <aside class="painel-lateral">
        <div class="painel-card destaque">
          <span class="painel-icone">💰</span>
          <p>Valor total registado</p>
          <h2>{{ formatarValor(totalEntradas) }}</h2>
          <small>Entradas demonstrativas</small>
        </div>

        <div class="painel-card">
          <h3>Regras de registo</h3>

          <div class="regra">
            <span>✓</span>
            <p>Todos os movimentos devem ter uma associação.</p>
          </div>

          <div class="regra">
            <span>✓</span>
            <p>Grupos permitem associar vários alunos individualmente.</p>
          </div>

          <div class="regra">
            <span>✓</span>
            <p>Não são permitidas entradas sem origem identificada.</p>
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
        <small>Entradas registadas</small>
      </div>

      <div class="resumo-card">
        <span>Associações obrigatórias</span>
        <strong>100%</strong>
        <small>Todos os movimentos identificados</small>
      </div>
    </section>

    <div v-if="notificacao" class="notificacao">
      <span>✓</span> {{ notificacao }}
    </div>

    <div class="conteudo">

      <section class="formulario-card">
        <div class="card-titulo">
          <div>
            <h2>Nova entrada</h2>
            <p>Preencha os dados da receita.</p>
          </div>
          <span class="etiqueta">ENTRADA</span>
        </div>

        <form @submit.prevent="registarEntrada">

          <div class="secao-titulo">
            <span>01</span>
            <div>
              <h3>Dados da entrada</h3>
              <p>Identifique o valor recebido.</p>
            </div>
          </div>

          <div class="campo">
            <label>Categoria <b>*</b></label>
            <select v-model="novoRegisto.categoria">
              <option value="">Seleccione a categoria</option>
              <option v-for="categoria in categorias" :key="categoria">
                {{ categoria }}
              </option>
            </select>
          </div>

          <div class="campo">
            <label>Descrição <b>*</b></label>
            <input
              v-model="novoRegisto.descricao"
              placeholder="Ex.: Pagamento da propina de Dezembro"
            />
          </div>

          <div class="campos-duplos">
            <div class="campo">
              <label>Valor (Kz) <b>*</b></label>
              <input v-model="novoRegisto.valor" type="number" min="1" step="0.01" placeholder="0,00" />
            </div>

            <div class="campo">
              <label>Data <b>*</b></label>
              <input v-model="novoRegisto.data" type="date" />
            </div>
          </div>

          <div class="campos-duplos">
            <div class="campo">
              <label>Método de pagamento</label>
              <select v-model="novoRegisto.metodo">
                <option v-for="metodo in metodosPagamento" :key="metodo">
                  {{ metodo }}
                </option>
              </select>
            </div>

            <div class="campo">
              <label>Referência</label>
              <input v-model="novoRegisto.referencia" placeholder="Nº de comprovativo" />
            </div>
          </div>

          <div class="separador"></div>

          <div class="secao-titulo">
            <span>02</span>
            <div>
              <h3>Associação obrigatória</h3>
              <p>A que pessoa, grupo ou entidade pertence esta entrada?</p>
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
                :class="{ ativo: novoRegisto.tipoAssociacao === tipo.valor }"
                @click="novoRegisto.tipoAssociacao = tipo.valor; mudarTipoAssociacao()"
              >
                <span>{{ tipo.icone }}</span>
                <small>{{ tipo.nome }}</small>
              </button>
            </div>
          </div>

          <div v-if="novoRegisto.tipoAssociacao === 'aluno'" class="associacao-box">
            <div class="campo">
              <label>Pesquisar aluno <b>*</b></label>
              <input v-model="pesquisaAluno" placeholder="Nome ou número de processo..." />
            </div>

            <div class="lista-alunos">
              <button
                v-for="aluno in alunosFiltrados"
                :key="aluno.id"
                type="button"
                class="aluno-opcao"
                :class="{ selecionado: Number(novoRegisto.alunoId) === aluno.id }"
                @click="novoRegisto.alunoId = aluno.id"
              >
                <span class="avatar">👨‍🎓</span>
                <span class="aluno-info">
                  <strong>{{ aluno.nome }}</strong>
                  <small>{{ aluno.processo }} · {{ aluno.classe }} · Turma {{ aluno.turma }}</small>
                </span>
                <span v-if="Number(novoRegisto.alunoId) === aluno.id">✓</span>
              </button>

              <p v-if="alunosFiltrados.length === 0" class="vazio">
                Nenhum aluno encontrado.
              </p>
            </div>
          </div>

          <div v-if="novoRegisto.tipoAssociacao === 'grupo'" class="associacao-box">
            <div class="campo">
              <label>Pesquisar alunos</label>
              <input v-model="pesquisaAluno" placeholder="Nome ou número de processo..." />
            </div>

            <div class="contador-selecionados">
              {{ novoRegisto.alunosIds.length }} aluno(s) seleccionado(s)
            </div>

            <div class="lista-alunos">
              <button
                v-for="aluno in alunosFiltrados"
                :key="aluno.id"
                type="button"
                class="aluno-opcao"
                :class="{ selecionado: novoRegisto.alunosIds.includes(aluno.id) }"
                @click="alternarAluno(aluno.id)"
              >
                <span class="avatar">👨‍🎓</span>
                <span class="aluno-info">
                  <strong>{{ aluno.nome }}</strong>
                  <small>{{ aluno.processo }} · {{ aluno.classe }} · Turma {{ aluno.turma }}</small>
                </span>
                <span>{{ novoRegisto.alunosIds.includes(aluno.id) ? '✓' : '+' }}</span>
              </button>
            </div>

            <div v-if="alunosSelecionados.length" class="selecionados">
              <strong>Alunos associados:</strong>
              <span v-for="aluno in alunosSelecionados" :key="aluno.id">
                {{ aluno.nome }}
              </span>
            </div>
          </div>

          <div v-if="novoRegisto.tipoAssociacao === 'turma'" class="associacao-box">
            <div class="campos-duplos">
              <div class="campo">
                <label>Classe <b>*</b></label>
                <select v-model="novoRegisto.classe" @change="novoRegisto.turma = ''; novoRegisto.alunosIds = []">
                  <option value="">Seleccione</option>
                  <option v-for="classe in [...new Set(alunosDisponiveis.map(a => a.classe))]" :key="classe">
                    {{ classe }}
                  </option>
                </select>
              </div>

              <div class="campo">
                <label>Turma <b>*</b></label>
                <select v-model="novoRegisto.turma" @change="selecionarTurma">
                  <option value="">Seleccione</option>
                  <option v-for="turma in [...new Set(alunosDisponiveis.filter(a => a.classe === novoRegisto.classe).map(a => a.turma))]" :key="turma">
                    {{ turma }}
                  </option>
                </select>
              </div>
            </div>

            <p class="ajuda">
              Os alunos actualmente inscritos nesta turma serão associados ao registo.
            </p>

            <div class="contador-selecionados">
              {{ novoRegisto.alunosIds.length }} aluno(s) abrangido(s)
            </div>
          </div>

          <div v-if="novoRegisto.tipoAssociacao === 'trabalhador'" class="associacao-box">
            <div class="campo">
              <label>Trabalhador <b>*</b></label>
              <select v-model="novoRegisto.trabalhadorId">
                <option value="">Seleccione o trabalhador</option>
                <option v-for="trabalhador in trabalhadoresDisponiveis" :key="trabalhador.id" :value="trabalhador.id">
                  {{ trabalhador.nome }} — {{ trabalhador.funcao }}
                </option>
              </select>
            </div>
          </div>

          <div v-if="novoRegisto.tipoAssociacao === 'encarregado'" class="associacao-box">
            <div class="campo">
              <label>Nome do encarregado <b>*</b></label>
              <input v-model="novoRegisto.nomeEncarregado" placeholder="Nome completo" />
            </div>
          </div>

          <div v-if="novoRegisto.tipoAssociacao === 'entidade'" class="associacao-box">
            <div class="campo">
              <label>Nome da entidade <b>*</b></label>
              <input v-model="novoRegisto.entidade" placeholder="Nome da empresa ou instituição" />
            </div>
          </div>

          <div v-if="novoRegisto.tipoAssociacao === 'outra'" class="associacao-box">
            <div class="campo">
              <label>Identificação da origem <b>*</b></label>
              <input v-model="novoRegisto.outraOrigem" placeholder="Descreva concretamente a origem" />
            </div>
          </div>

          <div class="separador"></div>

          <div class="campo">
            <label>Observações</label>
            <textarea v-model="novoRegisto.observacoes" rows="3" placeholder="Informações adicionais..."></textarea>
          </div>

          <div v-if="erro" class="erro">⚠ {{ erro }}</div>

          <div class="acoes">
            <button type="button" class="btn-secundario" @click="limparFormulario">
              Limpar
            </button>
            <button type="submit" class="btn-principal">
              Registar entrada →
            </button>
          </div>
        </form>
      </section>

      

    </div>

    <section class="tabela-card">
      <div class="tabela-header">
        <div>
          <h2>Entradas recentes</h2>
          <p>Histórico dos movimentos registados.</p>
        </div>

        <div class="filtros">
          <input v-model="pesquisaRegistos" placeholder="Pesquisar..." />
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
                Nenhuma entrada encontrada.
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>

  </div>
</template>

<style scoped>
* { box-sizing: border-box; }

.entradas-page {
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

.page-header h1 {
  font-size: 27px;
  font-weight: 800;
  margin: 0;
}

.page-header p, .card-titulo p, .secao-titulo p,
.tabela-header p {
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
  background: #e3f7ee;
  color: #15945b;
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

.resumo-card span {
  display: block;
  font-size: 12px;
  color: #8290a5;
}

.resumo-card strong {
  display: block;
  font-size: 23px;
  margin: 9px 0 5px;
}

.resumo-card small {
  color: #a0aaba;
  font-size: 11px;
}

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
  background: #e5f8ee;
  color: #15945b;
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

.campo label {
  font-size: 12px;
  font-weight: 700;
  color: #465670;
}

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

.campo input:focus, .campo select:focus,
.campo textarea:focus {
  border-color: #4169c8;
  box-shadow: 0 0 0 3px #4169c81a;
}

.campos-duplos {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 15px;
}

.separador {
  height: 1px;
  background: #edf0f5;
  margin: 25px 0;
}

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
  border-color: #4169c8;
  background: #f0f4ff;
  color: #315cbb;
}

.associacao-box {
  background: #f7f9fd;
  border: 1px solid #e8edf5;
  border-radius: 11px;
  padding: 16px;
  margin-top: 12px;
}

.lista-alunos {
  display: flex;
  flex-direction: column;
  gap: 7px;
  max-height: 230px;
  overflow-y: auto;
}

.aluno-opcao {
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

.aluno-opcao.selecionado {
  border-color: #4169c8;
  background: #f0f4ff;
}

.avatar {
  width: 34px;
  height: 34px;
  border-radius: 9px;
  background: #edf2fa;
  display: grid;
  place-items: center;
}

.aluno-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
  flex: 1;
}

.aluno-info strong { font-size: 12px; }
.aluno-info small { font-size: 10px; color: #8b98aa; }

.contador-selecionados {
  color: #315cbb;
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

.selecionados strong {
  width: 100%;
  font-size: 11px;
}

.selecionados span {
  background: #e6f1ff;
  color: #315cbb;
  border-radius: 20px;
  padding: 5px 9px;
  font-size: 10px;
}

.ajuda, .vazio { font-size: 11px; color: #8491a5; }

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

.painel-lateral {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.painel-card { padding: 19px; }

.painel-card.destaque {
  background: linear-gradient(135deg, #18396c, #2860a5);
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

.tabela-card {
  margin-top: 22px;
  padding: 22px;
}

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

table {
  width: 100%;
  border-collapse: collapse;
  min-width: 750px;
}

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
  background: #e8f7ef;
  color: #16834e;
  padding: 5px 8px;
  border-radius: 5px;
  font-size: 10px;
}

.valor {
  color: #16834e;
  font-weight: 800;
  white-space: nowrap;
}

.vazio-tabela { text-align: center; padding: 30px; }

@media(max-width: 1050px) {
  .conteudo { grid-template-columns: 1fr; }
  .painel-lateral { display: grid; grid-template-columns: repeat(2, 1fr); }
  .painel-card.informacao { grid-column: span 2; }
}

@media(max-width: 700px) {
  .entradas-page { padding: 45px 15px 15px; }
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
