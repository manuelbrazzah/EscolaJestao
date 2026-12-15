


<script setup>
import { ref, computed, onMounted } from 'vue'
import Notificacao from '../components/Notificacao.vue'
import { useTrabalhadoresStore } from '../stores/trabalhadores'

const notificacao = ref(null)

const trabalhadoresStore = useTrabalhadoresStore()
const trabalhadores = computed(() => trabalhadoresStore.trabalhadores)

const carregandoPagina = ref(false)
const guardando = ref(false)

const cargos = [
  'Professor',
  'Director',
  'Subdirector',
  'Secretário',
  'Secretária',
  'Contabilista',
  'Assistente administrativo',
  'Auxiliar',
  'Segurança',
  'Motorista',
  'Técnico de informática',
  'Responsável de limpeza',
  'Outro'
]

const departamentos = [
  'Pedagógico',
  'Direcção',
  'Administrativo',
  'Financeiro',
  'Secretaria',
  'Informática',
  'Apoio',
  'Segurança',
  'Outro'
]

const tiposVinculo = [
  'Efectivo',
  'Contrato',
  'Temporário',
  'Estágio',
  'Prestação de serviços'
]

const mostrarFormulario = ref(false)
const mostrarFicha = ref(false)
const trabalhadorSelecionado = ref(null)
const trabalhadorEmEdicao = ref(false)
const idEmEdicao = ref(null)
const idEliminar = ref(null)

const pesquisa = ref('')
const filtroCargo = ref('Todos')
const filtroEstado = ref('Todos')

const novoTrabalhador = ref({})

function formularioVazio() {
  return {
    numeroFuncionario: '',
    nomeCompleto: '',
    dataNascimento: '',
    sexo: '',
    contacto: '',
    email: '',
    morada: '',
    documentoIdentificacao: '',
    cargo: '',
    departamento: '',
    tipoVinculo: '',
    dataAdmissao: '',
    estado: 'Activo',
    especialidade: '',
    nivelEnsino: '',
    disciplinas: ''
  }
}

// Carregar trabalhadores directamente do MySQL
async function carregarDados() {
  carregandoPagina.value = true

  try {
    await trabalhadoresStore.carregarTrabalhadores()
  } catch (erro) {
    notificar(
      erro.response?.data?.message || 'Não foi possível carregar os trabalhadores.',
      'erro'
    )
  } finally {
    carregandoPagina.value = false
  }
}

onMounted(() => {
  carregarDados()
})

// RESUMOS
const totalTrabalhadores = computed(() => trabalhadores.value.length)

const totalActivos = computed(() =>
  trabalhadores.value.filter(t => t.estado === 'Activo').length
)

const totalInactivos = computed(() =>
  trabalhadores.value.filter(t => t.estado === 'Inactivo').length
)

const totalProfessores = computed(() =>
  trabalhadores.value.filter(t =>
    String(t.cargo || '').toLowerCase().includes('professor')
  ).length
)

// PESQUISA E FILTROS
const trabalhadoresFiltrados = computed(() => {
  const termo = pesquisa.value.toLowerCase().trim()

  return trabalhadores.value.filter(t => {
    const nome = String(t.nomeCompleto || '').toLowerCase()
    const numero = String(t.numeroFuncionario || '').toLowerCase()
    const cargo = String(t.cargo || '').toLowerCase()
    const departamento = String(t.departamento || '').toLowerCase()

    const correspondePesquisa =
      nome.includes(termo) ||
      numero.includes(termo) ||
      cargo.includes(termo) ||
      departamento.includes(termo)

    const correspondeCargo =
      filtroCargo.value === 'Todos' ||
      (filtroCargo.value === 'Professores'
        ? cargo.includes('professor')
        : t.cargo === filtroCargo.value)

    const correspondeEstado =
      filtroEstado.value === 'Todos' ||
      t.estado === filtroEstado.value

    return correspondePesquisa && correspondeCargo && correspondeEstado
  })
})

// NOTIFICAÇÕES
function notificar(mensagem, tipo = 'sucesso') {
  notificacao.value?.notificar(mensagem, tipo)
}

function mensagemErro(erro, mensagemPadrao) {
  return erro.response?.data?.message ||
    erro.response?.data?.erro ||
    mensagemPadrao
}

// FORMULÁRIO
function abrirFormulario() {
  novoTrabalhador.value = formularioVazio()
  trabalhadorEmEdicao.value = false
  idEmEdicao.value = null
  mostrarFormulario.value = true
}

function fecharFormulario() {
  if (guardando.value) return
  mostrarFormulario.value = false
}

async function guardarTrabalhador() {
  if (guardando.value) return

  const dados = { ...novoTrabalhador.value }

  dados.nomeCompleto = dados.nomeCompleto?.trim()
  dados.numeroFuncionario = dados.numeroFuncionario?.trim()

  if (
    !dados.nomeCompleto ||
    !dados.numeroFuncionario ||
    !dados.cargo ||
    !dados.departamento ||
    !dados.tipoVinculo ||
    !dados.dataAdmissao
  ) {
    notificar('Preencha todos os campos obrigatórios!', 'erro')
    return
  }

  if (
    dados.cargo === 'Professor' &&
    (!dados.especialidade || !dados.nivelEnsino)
  ) {
    notificar(
      'Preencha a especialidade e o nível de ensino do professor!',
      'erro'
    )
    return
  }

  const numeroDuplicado = trabalhadores.value.some(t =>
    String(t.numeroFuncionario || '').toLowerCase() ===
      dados.numeroFuncionario.toLowerCase() &&
    Number(t.id) !== Number(idEmEdicao.value)
  )

  if (numeroDuplicado) {
    notificar('Este número de funcionário já está registado!', 'erro')
    return
  }

  guardando.value = true

  try {
    if (trabalhadorEmEdicao.value) {
      await trabalhadoresStore.atualizarTrabalhador(
        idEmEdicao.value,
        dados
      )

      notificar('Dados do trabalhador actualizados com sucesso!')
    } else {
      await trabalhadoresStore.adicionarTrabalhador(dados)

      notificar('Trabalhador registado com sucesso!')
    }

    mostrarFormulario.value = false

  } catch (erro) {
    console.error('Erro ao guardar trabalhador:', erro)

    notificar(
      mensagemErro(erro, 'Não foi possível guardar os dados do trabalhador.'),
      'erro'
    )
  } finally {
    guardando.value = false
  }
}

// EDITAR
function editarTrabalhador(trabalhador) {
  novoTrabalhador.value = {
    ...formularioVazio(),
    ...trabalhador
  }

  idEmEdicao.value = trabalhador.id
  trabalhadorEmEdicao.value = true
  mostrarFicha.value = false
  mostrarFormulario.value = true
}

// VISUALIZAR FICHA
function visualizarTrabalhador(trabalhador) {
  trabalhadorSelecionado.value = trabalhador
  mostrarFicha.value = true
}

function fecharFicha() {
  mostrarFicha.value = false
  trabalhadorSelecionado.value = null
}

// ELIMINAR
function confirmarEliminacao(id) {
  idEliminar.value = id
}

function cancelarEliminacao() {
  idEliminar.value = null
}

async function eliminarTrabalhador(id) {
  try {
    await trabalhadoresStore.eliminarTrabalhador(id)

    idEliminar.value = null
    notificar('Trabalhador eliminado com sucesso!')

  } catch (erro) {
    console.error('Erro ao eliminar trabalhador:', erro)

    notificar(
      mensagemErro(erro, 'Não foi possível eliminar este trabalhador.'),
      'erro'
    )
  }
}

// ALTERAR ESTADO
async function alterarEstado(trabalhador) {
  const estadoAnterior = trabalhador.estado

  try {
    await trabalhadoresStore.alterarEstado(trabalhador.id)

    notificar(
      estadoAnterior === 'Activo'
        ? 'Trabalhador desactivado com sucesso!'
        : 'Trabalhador activado com sucesso!'
    )

  } catch (erro) {
    console.error('Erro ao alterar estado:', erro)

    notificar(
      mensagemErro(erro, 'Não foi possível alterar o estado do trabalhador.'),
      'erro'
    )
  }
}

// IMPRIMIR
function imprimirFicha() {
  window.print()
}

// GERAR NÚMERO DE FUNCIONÁRIO
function gerarNumeroFuncionario() {
  const maiorNumero = trabalhadores.value.reduce((maior, t) => {
    const numero = Number(
      String(t.numeroFuncionario || '').replace(/\D/g, '')
    )

    return numero > maior ? numero : maior
  }, 0)

  novoTrabalhador.value.numeroFuncionario =
    `FUN${String(maiorNumero + 1).padStart(3, '0')}`
}
</script>



<template>
  <section class="pagina-trabalhadores">

    <Notificacao ref="notificacao" />

    <!-- CABEÇALHO -->
    <div class="cabecalho">
      <div>
        <span class="subtitulo">RECURSOS HUMANOS</span>
        <h2>Gestão de Trabalhadores</h2>
        <p>Regista, consulta e gere todos os trabalhadores da instituição.</p>
      </div>

      <button class="btn-novo" @click="abrirFormulario">
        <span>＋</span> Novo trabalhador
      </button>
    </div>

    <!-- RESUMO -->
    <div class="resumo">

      <div class="card-resumo">
        <div class="icone-resumo azul">♙</div>
        <div>
          <span>Total de trabalhadores</span>
          <h3>{{ totalTrabalhadores }}</h3>
          <small>Registados na instituição</small>
        </div>
      </div>

      <div class="card-resumo">
        <div class="icone-resumo verde">✓</div>
        <div>
          <span>Trabalhadores activos</span>
          <h3>{{ totalActivos }}</h3>
          <small>Actualmente em actividade</small>
        </div>
      </div>

      <div class="card-resumo">
        <div class="icone-resumo laranja">Ⅱ</div>
        <div>
          <span>Trabalhadores inactivos</span>
          <h3>{{ totalInactivos }}</h3>
          <small>Fora de actividade</small>
        </div>
      </div>

      <div class="card-resumo">
        <div class="icone-resumo roxo">▤</div>
        <div>
          <span>Professores</span>
          <h3>{{ totalProfessores }}</h3>
          <small>Do departamento pedagógico</small>
        </div>
      </div>

    </div>

    <!-- CONTEÚDO -->
    <div class="painel">

      <div class="topo-painel">
        <div>
          <h3>Lista de trabalhadores</h3>
          <p>Consulta e administra os funcionários da escola.</p>
        </div>

        <span class="contador">
          {{ trabalhadoresFiltrados.length }} resultados
        </span>
      </div>

      <!-- FILTROS -->
      <div class="filtros">

        <div class="campo-pesquisa">
          <span>⌕</span>
          <input
            v-model="pesquisa"
            type="text"
            placeholder="Pesquisar por nome, número, cargo ou departamento..."
          />
        </div>

        <select v-model="filtroCargo">
          <option value="Todos">Todos os cargos</option>
          <option value="Professores">Professores</option>
          <option v-for="cargo in cargos.filter(c => c !== 'Professor')" :key="cargo" :value="cargo">
            {{ cargo }}
          </option>
        </select>

        <select v-model="filtroEstado">
          <option value="Todos">Todos os estados</option>
          <option value="Activo">Activos</option>
          <option value="Inactivo">Inactivos</option>
        </select>

      </div>

      <!-- TABELA -->
      <div class="tabela-container">
        <table class="tabela-trabalhadores">

          <thead>
            <tr>
              <th>Nº</th>
              <th>Trabalhador</th>
              <th>Nº Funcionário</th>
              <th>Cargo</th>
              <th>Departamento</th>
              <th>Contacto</th>
              <th>Estado</th>
              <th>Acções</th>
            </tr>
          </thead>

          <tbody>

            <template
              v-for="(trabalhador, index) in trabalhadoresFiltrados"
              :key="trabalhador.id"
            >
              <tr>
                <td>{{ index + 1 }}</td>

                <td>
                  <div class="identidade">
                    <div class="avatar">
                      {{ trabalhador.nomeCompleto.charAt(0).toUpperCase() }}
                    </div>
                    <div>
                      <strong>{{ trabalhador.nomeCompleto }}</strong>
                      <small>{{ trabalhador.email || 'Sem email registado' }}</small>
                    </div>
                  </div>
                </td>

                <td>
                  <span class="numero-funcionario">
                    {{ trabalhador.numeroFuncionario }}
                  </span>
                </td>

                <td>{{ trabalhador.cargo }}</td>

                <td>{{ trabalhador.departamento }}</td>

                <td>{{ trabalhador.contacto || '—' }}</td>

                <td>
                  <span
                    class="estado"
                    :class="trabalhador.estado === 'Activo' ? 'activo' : 'inactivo'"
                  >
                    {{ trabalhador.estado }}
                  </span>
                </td>

                <td>
                  <div class="acoes">
                    <button
                      class="acao visualizar"
                      title="Visualizar ficha"
                      @click="visualizarTrabalhador(trabalhador)"
                    >
                      👁
                    </button>

                    <button
                      class="acao editar"
                      title="Editar"
                      @click="editarTrabalhador(trabalhador)"
                    >
                      ✎
                    </button>

                    <button
                      class="acao estado-btn"
                      :title="trabalhador.estado === 'Activo' ? 'Desactivar' : 'Activar'"
                      @click="alterarEstado(trabalhador)"
                    >
                      {{ trabalhador.estado === 'Activo' ? 'Ⅱ' : '▶' }}
                    </button>

                    <button
                      class="acao eliminar"
                      title="Eliminar"
                      @click="confirmarEliminacao(trabalhador.id)"
                    >
                      🗑
                    </button>
                  </div>
                </td>
              </tr>

              <!-- CONFIRMAÇÃO -->
              <tr v-if="idEliminar === trabalhador.id">
                <td colspan="8">
                  <div class="confirmacao">
                    <div>
                      <strong>Eliminar este trabalhador?</strong>
                      <p>Esta acção não poderá ser desfeita.</p>
                    </div>

                    <div class="acoes-confirmacao">
                      <button class="btn-cancelar" @click="cancelarEliminacao">
                        Cancelar
                      </button>
                      <button
                        class="btn-eliminar-confirmar"
                        @click="eliminarTrabalhador(trabalhador.id)"
                      >
                        Sim, eliminar
                      </button>
                    </div>
                  </div>
                </td>
              </tr>
            </template>

            <tr v-if="trabalhadoresFiltrados.length === 0">
              <td colspan="8" class="vazio">
                <span>♙</span>
                <strong>Nenhum trabalhador encontrado</strong>
                <p>Tenta alterar os filtros ou a pesquisa.</p>
              </td>
            </tr>

          </tbody>
        </table>
      </div>
    </div>

    <!-- MODAL DE CADASTRO -->
    <div
      v-if="mostrarFormulario"
      class="modal-fundo"
      @click.self="fecharFormulario"
    >
      <div class="modal modal-cadastro">

        <div class="modal-cabecalho">
          <div>
            <span class="subtitulo">RECURSOS HUMANOS</span>
            <h2>
              {{ trabalhadorEmEdicao ? 'Editar trabalhador' : 'Novo trabalhador' }}
            </h2>
            <p>Preenche os dados pessoais e profissionais.</p>
          </div>

          <button class="btn-fechar" @click="fecharFormulario">×</button>
        </div>

        <form @submit.prevent="guardarTrabalhador">

          <!-- DADOS PESSOAIS -->
          <div class="secao-formulario">
            <div class="titulo-secao">
              <span class="icone-secao">♙</span>
              <div>
                <h3>Dados pessoais</h3>
                <p>Informações de identificação do trabalhador.</p>
              </div>
            </div>

            <div class="form-grid">

              <div class="campo">
                <label>Nome completo *</label>
                <input
                  v-model="novoTrabalhador.nomeCompleto"
                  required
                  placeholder="Nome completo"
                />
              </div>

              <div class="campo">
                <label>Número de funcionário *</label>
                <div class="input-com-botao">
                  <input
                    v-model="novoTrabalhador.numeroFuncionario"
                    required
                    placeholder="Ex.: FUN006"
                  />
                  <button
                    type="button"
                    @click="gerarNumeroFuncionario"
                    title="Gerar número"
                  >
                    Gerar
                  </button>
                </div>
              </div>

              <div class="campo">
                <label>Data de nascimento</label>
                <input
                  v-model="novoTrabalhador.dataNascimento"
                  type="date"
                />
              </div>

              <div class="campo">
                <label>Sexo</label>
                <select v-model="novoTrabalhador.sexo">
                  <option value="">Seleccionar</option>
                  <option>Masculino</option>
                  <option>Feminino</option>
                </select>
              </div>

              <div class="campo">
                <label>Contacto</label>
                <input
                  v-model="novoTrabalhador.contacto"
                  placeholder="Número de telefone"
                />
              </div>

              <div class="campo">
                <label>Email</label>
                <input
                  v-model="novoTrabalhador.email"
                  type="email"
                  placeholder="email@exemplo.com"
                />
              </div>

              <div class="campo">
                <label>Documento de identificação</label>
                <input
                  v-model="novoTrabalhador.documentoIdentificacao"
                  placeholder="Número do BI"
                />
              </div>

              <div class="campo">
                <label>Morada</label>
                <input
                  v-model="novoTrabalhador.morada"
                  placeholder="Local de residência"
                />
              </div>

            </div>
          </div>

          <!-- DADOS PROFISSIONAIS -->
          <div class="secao-formulario">
            <div class="titulo-secao">
              <span class="icone-secao profissional">▤</span>
              <div>
                <h3>Informações profissionais</h3>
                <p>Dados relacionados com a função na instituição.</p>
              </div>
            </div>

            <div class="form-grid">

              <div class="campo">
                <label>Cargo / Função *</label>
                <select v-model="novoTrabalhador.cargo" required>
                  <option value="">Seleccionar cargo</option>
                  <option v-for="cargo in cargos" :key="cargo" :value="cargo">
                    {{ cargo }}
                  </option>
                </select>
              </div>

              <div class="campo">
                <label>Departamento *</label>
                <select v-model="novoTrabalhador.departamento" required>
                  <option value="">Seleccionar departamento</option>
                  <option
                    v-for="departamento in departamentos"
                    :key="departamento"
                  >
                    {{ departamento }}
                  </option>
                </select>
              </div>

              <div class="campo">
                <label>Tipo de vínculo *</label>
                <select v-model="novoTrabalhador.tipoVinculo" required>
                  <option value="">Seleccionar vínculo</option>
                  <option v-for="tipo in tiposVinculo" :key="tipo">
                    {{ tipo }}
                  </option>
                </select>
              </div>

              <div class="campo">
                <label>Data de admissão *</label>
                <input
                  v-model="novoTrabalhador.dataAdmissao"
                  type="date"
                  required
                />
              </div>

              <div class="campo">
                <label>Estado</label>
                <select v-model="novoTrabalhador.estado">
                  <option value="Activo">Activo</option>
                  <option value="Inactivo">Inactivo</option>
                </select>
              </div>

            </div>
          </div>

          <!-- DADOS ESPECÍFICOS DO PROFESSOR -->
          <div
            v-if="novoTrabalhador.cargo === 'Professor'"
            class="secao-professor"
          >
            <div class="titulo-secao">
              <span class="icone-secao professor">✎</span>
              <div>
                <h3>Informações pedagógicas</h3>
                <p>Dados específicos do trabalhador docente.</p>
              </div>
            </div>

            <div class="form-grid">

              <div class="campo">
                <label>Especialidade *</label>
                <input
                  v-model="novoTrabalhador.especialidade"
                  required
                  placeholder="Ex.: Matemática"
                />
              </div>

              <div class="campo">
                <label>Nível de ensino *</label>
                <select v-model="novoTrabalhador.nivelEnsino" required>
                  <option value="">Seleccionar nível</option>
                  <option>Primário</option>
                  <option>I Ciclo</option>
                  <option>II Ciclo</option>
                </select>
              </div>

              <div class="campo campo-largo">
                <label>Disciplinas que lecciona</label>
                <input
                  v-model="novoTrabalhador.disciplinas"
                  placeholder="Ex.: Matemática, Física"
                />
              </div>

            </div>
          </div>

          <div class="form-acoes">
            <button
              type="button"
              class="btn-cancelar"
              @click="fecharFormulario"
            >
              Cancelar
            </button>

            <button type="submit" class="btn-guardar">
              {{ trabalhadorEmEdicao ? 'Guardar alterações' : 'Registar trabalhador' }}
            </button>
          </div>

        </form>
      </div>
    </div>

    <!-- MODAL FICHA -->
    <div
      v-if="mostrarFicha && trabalhadorSelecionado"
      class="modal-fundo"
      @click.self="fecharFicha"
    >
      <div class="modal modal-ficha">

        <div class="modal-cabecalho">
          <div>
            <span class="subtitulo">FICHA INDIVIDUAL</span>
            <h2>Dados do trabalhador</h2>
            <p>Informações pessoais e profissionais.</p>
          </div>

          <button class="btn-fechar" @click="fecharFicha">×</button>
        </div>

        <div class="perfil">
          <div class="avatar avatar-grande">
            {{ trabalhadorSelecionado.nomeCompleto.charAt(0).toUpperCase() }}
          </div>

          <div class="perfil-info">
            <h3>{{ trabalhadorSelecionado.nomeCompleto }}</h3>
            <span>{{ trabalhadorSelecionado.cargo }}</span>
            <small>{{ trabalhadorSelecionado.numeroFuncionario }}</small>
          </div>

          <span
            class="estado"
            :class="trabalhadorSelecionado.estado === 'Activo' ? 'activo' : 'inactivo'"
          >
            {{ trabalhadorSelecionado.estado }}
          </span>
        </div>

        <div class="grupo-ficha">
          <h4>Dados pessoais</h4>

          <div class="dados-ficha">
            <div>
              <label>Nome completo</label>
              <strong>{{ trabalhadorSelecionado.nomeCompleto }}</strong>
            </div>

            <div>
              <label>Data de nascimento</label>
              <strong>{{ trabalhadorSelecionado.dataNascimento || 'Não informado' }}</strong>
            </div>

            <div>
              <label>Sexo</label>
              <strong>{{ trabalhadorSelecionado.sexo || 'Não informado' }}</strong>
            </div>

            <div>
              <label>Contacto</label>
              <strong>{{ trabalhadorSelecionado.contacto || 'Não informado' }}</strong>
            </div>

            <div>
              <label>Email</label>
              <strong>{{ trabalhadorSelecionado.email || 'Não informado' }}</strong>
            </div>

            <div>
              <label>Documento de identificação</label>
              <strong>{{ trabalhadorSelecionado.documentoIdentificacao || 'Não informado' }}</strong>
            </div>

            <div>
              <label>Morada</label>
              <strong>{{ trabalhadorSelecionado.morada || 'Não informado' }}</strong>
            </div>
          </div>
        </div>

        <div class="grupo-ficha">
          <h4>Informações profissionais</h4>

          <div class="dados-ficha">
            <div>
              <label>Número de funcionário</label>
              <strong>{{ trabalhadorSelecionado.numeroFuncionario }}</strong>
            </div>

            <div>
              <label>Cargo</label>
              <strong>{{ trabalhadorSelecionado.cargo }}</strong>
            </div>

            <div>
              <label>Departamento</label>
              <strong>{{ trabalhadorSelecionado.departamento }}</strong>
            </div>

            <div>
              <label>Tipo de vínculo</label>
              <strong>{{ trabalhadorSelecionado.tipoVinculo }}</strong>
            </div>

            <div>
              <label>Data de admissão</label>
              <strong>{{ trabalhadorSelecionado.dataAdmissao || 'Não informado' }}</strong>
            </div>
          </div>
        </div>

        <div
          v-if="trabalhadorSelecionado.cargo === 'Professor'"
          class="grupo-ficha"
        >
          <h4>Informações pedagógicas</h4>

          <div class="dados-ficha">
            <div>
              <label>Especialidade</label>
              <strong>{{ trabalhadorSelecionado.especialidade || 'Não informado' }}</strong>
            </div>

            <div>
              <label>Nível de ensino</label>
              <strong>{{ trabalhadorSelecionado.nivelEnsino || 'Não informado' }}</strong>
            </div>

            <div>
              <label>Disciplinas</label>
              <strong>{{ trabalhadorSelecionado.disciplinas || 'Não informado' }}</strong>
            </div>
          </div>
        </div>

        <div class="rodape-ficha">
          <button class="btn-imprimir" @click="imprimirFicha">
            Imprimir ficha
          </button>

          <button
            class="btn-editar-ficha"
            @click="editarTrabalhador(trabalhadorSelecionado)"
          >
            Editar dados
          </button>

          <button class="btn-fechar-ficha" @click="fecharFicha">
            Fechar
          </button>
        </div>

      </div>
    </div>

  </section>
</template>

<style scoped>
.pagina-trabalhadores {
  padding: 30px;
  color: #334155;
  background: #f5f7fb;
  min-height: 100vh;
}

.cabecalho {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 25px;
}

.subtitulo {
  color: #70a69e;
  font-size: 10px;
  font-weight: 800;
  letter-spacing: 1.5px;
}

.cabecalho h2 {
  color: #193e53;
  font-size: 24px;
  margin: 5px 0;
  font-weight: 750;
}

.cabecalho p {
  color: #8995a5;
  font-size: 13px;
}

.btn-novo {
  display: flex;
  align-items: center;
  gap: 9px;
  background: #193e53;
  color: white;
  border: none;
  padding: 13px 19px;
  border-radius: 9px;
  cursor: pointer;
  font-size: 13px;
  font-weight: 600;
  transition: .2s;
}

.btn-novo:hover {
  background: #26566f;
  transform: translateY(-1px);
}

.btn-novo span {
  font-size: 20px;
}

/* RESUMO */
.resumo {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.card-resumo {
  background: white;
  border: 1px solid #e9edf2;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 15px;
  box-shadow: 0 3px 12px #193e5308;
}

.icone-resumo {
  width: 47px;
  height: 47px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 21px;
  font-weight: bold;
  flex-shrink: 0;
}

.icone-resumo.azul {
  background: #eaf2ff;
  color: #315cbb;
}

.icone-resumo.verde {
  background: #e8f7f1;
  color: #15945b;
}

.icone-resumo.laranja {
  background: #fff3e5;
  color: #d88932;
}

.icone-resumo.roxo {
  background: #f0edff;
  color: #7355b5;
}

.card-resumo span {
  display: block;
  color: #778497;
  font-size: 11px;
  font-weight: 600;
}

.card-resumo h3 {
  color: #193e53;
  font-size: 25px;
  margin: 4px 0;
}

.card-resumo small {
  color: #a0a9b5;
  font-size: 10px;
}

/* PAINEL */
.painel {
  background: white;
  padding: 23px;
  border-radius: 13px;
  border: 1px solid #e9edf2;
  box-shadow: 0 3px 15px #193e5308;
}

.topo-painel {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 15px;
  margin-bottom: 20px;
}

.topo-painel h3 {
  color: #193e53;
  font-size: 16px;
  margin-bottom: 5px;
}

.topo-painel p {
  color: #9aa5b3;
  font-size: 12px;
}

.contador {
  background: #edf5f5;
  color: #16877d;
  padding: 7px 12px;
  border-radius: 20px;
  font-size: 11px;
  font-weight: 600;
}

/* FILTROS */
.filtros {
  display: grid;
  grid-template-columns: 1fr 190px 160px;
  gap: 12px;
  margin-bottom: 20px;
}

.campo-pesquisa {
  display: flex;
  align-items: center;
  border: 1px solid #e1e7ed;
  border-radius: 8px;
  padding: 0 13px;
  gap: 10px;
}

.campo-pesquisa span {
  color: #8c9aaa;
  font-size: 23px;
}

.campo-pesquisa input {
  border: none;
  outline: none;
  width: 100%;
  padding: 12px 0;
  font-size: 12px;
  color: #334155;
}

.filtros select {
  padding: 12px;
  border: 1px solid #e1e7ed;
  border-radius: 8px;
  background: white;
  color: #64748b;
  outline: none;
  font-size: 12px;
}

.filtros input:focus,
.filtros select:focus,
.campo input:focus,
.campo select:focus {
  border-color: #70cfc3;
}

/* TABELA */
.tabela-container {
  width: 100%;
  max-height: 490px;
  overflow: auto;
  border: 1px solid #e8edf2;
  border-radius: 10px;
}

.tabela-trabalhadores {
  width: 100%;
  min-width: 1050px;
  border-collapse: separate;
  border-spacing: 0;
}

.tabela-trabalhadores thead {
  position: sticky;
  top: 0;
  z-index: 5;
}

.tabela-trabalhadores th {
  background: #193e53;
  color: white;
  padding: 15px 13px;
  text-align: left;
  font-size: 11px;
  font-weight: 600;
  white-space: nowrap;
}

.tabela-trabalhadores td {
  padding: 13px;
  border-bottom: 1px solid #edf0f4;
  background: white;
  font-size: 12px;
  white-space: nowrap;
}

.tabela-trabalhadores tbody tr:hover td {
  background: #f5faf9;
}

.identidade {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 180px;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: #e8f3f3;
  color: #193e53;
  display: flex;
  justify-content: center;
  align-items: center;
  font-weight: 700;
  font-size: 14px;
  flex-shrink: 0;
}

.identidade strong {
  display: block;
  color: #334155;
  font-size: 12px;
  margin-bottom: 4px;
}

.identidade small {
  color: #9aa5b3;
  font-size: 10px;
}

.numero-funcionario {
  color: #315cbb;
  background: #edf3ff;
  padding: 5px 8px;
  border-radius: 5px;
  font-size: 10px;
  font-weight: 700;
}

.estado {
  display: inline-flex;
  align-items: center;
  padding: 5px 10px;
  border-radius: 20px;
  font-size: 10px;
  font-weight: 700;
}

.estado.activo {
  background: #e8f7ef;
  color: #15945b;
}

.estado.inactivo {
  background: #fff0ed;
  color: #d45a48;
}

.acoes {
  display: flex;
  align-items: center;
  gap: 6px;
}

.acao {
  width: 29px;
  height: 29px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 12px;
  transition: .2s;
}

.acao:hover {
  transform: translateY(-2px);
}

.visualizar {
  background: #e8f7f5;
  color: #16877d;
}

.editar {
  background: #eaf2ff;
  color: #315cbb;
}

.estado-btn {
  background: #fff5e8;
  color: #c78632;
}

.eliminar {
  background: #fff0f0;
  color: #dc4444;
}

.vazio {
  text-align: center;
  padding: 45px !important;
  color: #94a3b8;
}

.vazio span {
  display: block;
  font-size: 30px;
  margin-bottom: 10px;
}

.vazio strong {
  display: block;
  color: #64748b;
  margin-bottom: 5px;
}

.vazio p {
  font-size: 11px;
}

/* MODAIS */
.modal-fundo {
  position: fixed;
  inset: 0;
  background: #0f172a99;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  z-index: 1000;
}

.modal {
  background: white;
  width: 100%;
  max-width: 850px;
  max-height: 92vh;
  overflow-y: auto;
  border-radius: 15px;
  padding: 28px;
  box-shadow: 0 15px 50px #0002;
}

.modal-cabecalho {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 20px;
  margin-bottom: 22px;
  border-bottom: 1px solid #e8edf2;
}

.modal-cabecalho h2 {
  color: #193e53;
  font-size: 21px;
  margin: 5px 0;
}

.modal-cabecalho p {
  color: #94a3b8;
  font-size: 12px;
}

.btn-fechar {
  border: none;
  background: #f1f5f9;
  color: #64748b;
  width: 35px;
  height: 35px;
  border-radius: 50%;
  font-size: 23px;
  cursor: pointer;
}

.btn-fechar:hover {
  background: #e5edf3;
}

/* FORMULÁRIO */
.secao-formulario {
  margin-bottom: 28px;
}

.titulo-secao {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 19px;
}

.icone-secao {
  width: 38px;
  height: 38px;
  border-radius: 9px;
  background: #eaf2ff;
  color: #315cbb;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
}

.icone-secao.profissional {
  background: #e8f7f5;
  color: #16877d;
}

.icone-secao.professor {
  background: #f0edff;
  color: #7355b5;
}

.titulo-secao h3 {
  color: #193e53;
  font-size: 14px;
  margin-bottom: 4px;
}

.titulo-secao p {
  color: #94a3b8;
  font-size: 11px;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 17px;
}

.campo {
  display: flex;
  flex-direction: column;
  gap: 7px;
}

.campo label {
  color: #475569;
  font-size: 11px;
  font-weight: 650;
}

.campo input,
.campo select {
  width: 100%;
  padding: 11px 12px;
  border: 1px solid #dce3ec;
  border-radius: 7px;
  outline: none;
  font-size: 12px;
  background: white;
  color: #334155;
  box-sizing: border-box;
}

.campo input:focus,
.campo select:focus {
  border-color: #70cfc3;
  box-shadow: 0 0 0 3px #70cfc322;
}

.input-com-botao {
  display: flex;
  gap: 7px;
}

.input-com-botao input {
  flex: 1;
  min-width: 0;
}

.input-com-botao button {
  border: none;
  background: #e8f7f5;
  color: #16877d;
  padding: 0 12px;
  border-radius: 7px;
  cursor: pointer;
  font-size: 11px;
  font-weight: 700;
}

.secao-professor {
  background: #f8f7ff;
  border: 1px solid #e9e4ff;
  border-radius: 11px;
  padding: 18px;
  margin-bottom: 25px;
}

.campo-largo {
  grid-column: span 2;
}

.form-acoes {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  border-top: 1px solid #edf0f4;
  padding-top: 20px;
  margin-top: 25px;
}

.btn-cancelar,
.btn-guardar {
  border: none;
  padding: 11px 18px;
  border-radius: 7px;
  cursor: pointer;
  font-size: 12px;
  font-weight: 600;
}

.btn-cancelar {
  background: #f1f5f9;
  color: #64748b;
}

.btn-guardar {
  background: #193e53;
  color: white;
}

.btn-guardar:hover {
  background: #26566f;
}

/* CONFIRMAÇÃO */
.confirmacao {
  background: #fff7f7;
  border: 1px solid #ffdada;
  border-radius: 9px;
  padding: 15px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 15px;
}

.confirmacao strong {
  color: #b42318;
  font-size: 12px;
}

.confirmacao p {
  font-size: 11px;
  color: #8995a5;
  margin-top: 5px;
}

.acoes-confirmacao {
  display: flex;
  gap: 8px;
}

.btn-eliminar-confirmar {
  background: #dc4444;
  color: white;
  border: none;
  padding: 9px 12px;
  border-radius: 6px;
  cursor: pointer;
  font-size: 11px;
}

/* FICHA */
.modal-ficha {
  max-width: 750px;
}

.perfil {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 5px 0 25px;
  border-bottom: 1px solid #edf0f4;
  margin-bottom: 22px;
}

.avatar-grande {
  width: 58px;
  height: 58px;
  font-size: 23px;
  border-radius: 14px;
}

.perfil-info {
  flex: 1;
}

.perfil-info h3 {
  color: #193e53;
  font-size: 17px;
  margin-bottom: 5px;
}

.perfil-info span,
.perfil-info small {
  display: block;
  color: #70a69e;
  font-size: 12px;
  margin-bottom: 4px;
}

.perfil-info small {
  color: #94a3b8;
  font-size: 10px;
}

.grupo-ficha {
  margin-bottom: 25px;
}

.grupo-ficha h4 {
  color: #193e53;
  font-size: 13px;
  padding-bottom: 11px;
  border-bottom: 1px solid #e5e7eb;
  margin-bottom: 15px;
}

.dados-ficha {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 17px;
}

.dados-ficha div {
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-width: 0;
}

.dados-ficha label {
  color: #94a3b8;
  font-size: 11px;
}

.dados-ficha strong {
  color: #334155;
  font-size: 12px;
  font-weight: 600;
  overflow-wrap: anywhere;
}

.rodape-ficha {
  display: flex;
  justify-content: flex-end;
  gap: 9px;
  border-top: 1px solid #e5e7eb;
  padding-top: 18px;
}

.btn-imprimir,
.btn-editar-ficha,
.btn-fechar-ficha {
  border: none;
  padding: 10px 16px;
  border-radius: 7px;
  cursor: pointer;
  font-size: 11px;
  font-weight: 600;
}

.btn-imprimir {
  background: #e8f7f5;
  color: #16877d;
}

.btn-editar-ficha {
  background: #eaf2ff;
  color: #315cbb;
}

.btn-fechar-ficha {
  background: #193e53;
  color: white;
}

/* RESPONSIVIDADE */
@media (max-width: 1100px) {
  .resumo {
    grid-template-columns: repeat(2, 1fr);
  }

  .filtros {
    grid-template-columns: 1fr 1fr;
  }

  .campo-pesquisa {
    grid-column: span 2;
  }
}

@media (max-width: 650px) {
  .pagina-trabalhadores {
    padding: 18px 13px;
  }

  .cabecalho {
    align-items: flex-start;
    flex-direction: column;
  }

  .btn-novo {
    width: 100%;
    justify-content: center;
  }

  .resumo {
    grid-template-columns: 1fr;
  }

  .painel {
    padding: 14px;
  }

  .topo-painel {
    align-items: flex-start;
    flex-direction: column;
  }

  .filtros {
    grid-template-columns: 1fr;
  }

  .campo-pesquisa {
    grid-column: auto;
  }

  .form-grid,
  .dados-ficha {
    grid-template-columns: 1fr;
  }

  .campo-largo {
    grid-column: auto;
  }

  .modal {
    padding: 18px;
  }

  .confirmacao {
    align-items: flex-start;
    flex-direction: column;
  }

  .rodape-ficha {
    flex-wrap: wrap;
  }

  .perfil {
    flex-wrap: wrap;
  }
}

@media print {
  body * {
    visibility: hidden;
  }

  .modal-ficha,
  .modal-ficha * {
    visibility: visible;
  }

  .modal-ficha {
    position: absolute;
    left: 0;
    top: 0;
    width: 100%;
    max-width: 100%;
    max-height: none;
    overflow: visible;
    box-shadow: none;
    border-radius: 0;
  }

  .rodape-ficha,
  .btn-fechar {
    display: none !important;
  }
}
</style>
