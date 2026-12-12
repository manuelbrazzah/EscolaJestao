
<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

const mesSelecionado = ref('Dezembro')
const anoSelecionado = ref(2026)
const pesquisa = ref('')
const filtroSituacao = ref('Todas')
const mostrarPagamento = ref(false)
const mostrarFicha = ref(false)
const trabalhadorSelecionado = ref(null)
const notificacao = ref('')
const carregando = ref(false)

const meses = [
  'Janeiro', 'Fevereiro', 'Março', 'Abril',
  'Maio', 'Junho', 'Julho', 'Agosto',
  'Setembro', 'Outubro', 'Novembro', 'Dezembro'
]

const trabalhadores = ref([
  {
    id: 1,
    nome: 'António Francisco',
    numero: 'FUN001',
    cargo: 'Professor',
    departamento: 'Pedagógico',
    salarioBase: 180000,
    subsidios: 20000,
    descontos: 10000,
    pagamentos: [
      {
        id: 1,
        data: '2026-12-05',
        valor: 80000,
        metodo: 'Transferência bancária',
        referencia: 'TRF001'
      }
    ]
  },
  {
    id: 2,
    nome: 'Maria Domingos',
    numero: 'FUN002',
    cargo: 'Secretária',
    departamento: 'Administrativo',
    salarioBase: 150000,
    subsidios: 15000,
    descontos: 5000,
    pagamentos: []
  },
  {
    id: 3,
    nome: 'Pedro Sebastião',
    numero: 'FUN003',
    cargo: 'Contabilista',
    departamento: 'Financeiro',
    salarioBase: 200000,
    subsidios: 25000,
    descontos: 15000,
    pagamentos: [
      {
        id: 2,
        data: '2026-12-03',
        valor: 100000,
        metodo: 'Numerário',
        referencia: 'REC002'
      },
      {
        id: 3,
        data: '2026-12-08',
        valor: 50000,
        metodo: 'Transferência bancária',
        referencia: 'TRF003'
      }
    ]
  },
  {
    id: 4,
    nome: 'Ana Paula',
    numero: 'FUN004',
    cargo: 'Professora',
    departamento: 'Pedagógico',
    salarioBase: 175000,
    subsidios: 20000,
    descontos: 5000,
    pagamentos: [
      {
        id: 4,
        data: '2026-12-06',
        valor: 190000,
        metodo: 'Transferência bancária',
        referencia: 'TRF004'
      }
    ]
  },
  {
    id: 5,
    nome: 'Carlos Miguel',
    numero: 'FUN005',
    cargo: 'Auxiliar',
    departamento: 'Apoio',
    salarioBase: 100000,
    subsidios: 10000,
    descontos: 5000,
    pagamentos: []
  }
])

const pagamento = ref({
  valor: '',
  data: '2026-12-12',
  metodo: 'Transferência bancária',
  referencia: '',
  observacao: ''
})

const formatarMoeda = valor =>
  new Intl.NumberFormat('pt-AO').format(valor) + ' Kz'

const salarioLiquido = trabalhador =>
  trabalhador.salarioBase +
  trabalhador.subsidios -
  trabalhador.descontos

const totalPago = trabalhador =>
  trabalhador.pagamentos.reduce((total, p) => total + p.valor, 0)

const saldoPendente = trabalhador =>
  Math.max(0, salarioLiquido(trabalhador) - totalPago(trabalhador))

const situacao = trabalhador => {
  const pago = totalPago(trabalhador)
  const liquido = salarioLiquido(trabalhador)

  if (pago === 0) return 'Pendente'
  if (pago >= liquido) return 'Pago'
  return 'Parcialmente pago'
}

const totalFolha = computed(() =>
  trabalhadores.value.reduce((total, t) => total + salarioLiquido(t), 0)
)

const totalPagoGeral = computed(() =>
  trabalhadores.value.reduce((total, t) => total + totalPago(t), 0)
)

const totalPendente = computed(() =>
  trabalhadores.value.reduce((total, t) => total + saldoPendente(t), 0)
)

const trabalhadoresPendentes = computed(() =>
  trabalhadores.value.filter(t => saldoPendente(t) > 0).length
)

const trabalhadoresFiltrados = computed(() => {
  return trabalhadores.value.filter(t => {
    const termo = pesquisa.value.toLowerCase()

    const correspondePesquisa =
      t.nome.toLowerCase().includes(termo) ||
      t.numero.toLowerCase().includes(termo) ||
      t.cargo.toLowerCase().includes(termo)

    const correspondeSituacao =
      filtroSituacao.value === 'Todas' ||
      situacao(t) === filtroSituacao.value

    return correspondePesquisa && correspondeSituacao
  })
})

const historicoPagamentos = computed(() => {
  return trabalhadores.value
    .flatMap(t =>
      t.pagamentos.map(p => ({
        ...p,
        trabalhador: t.nome,
        numero: t.numero
      }))
    )
    .sort((a, b) => new Date(b.data) - new Date(a.data))
})

const abrirFicha = trabalhador => {
  trabalhadorSelecionado.value = trabalhador
  mostrarFicha.value = true
}

const abrirPagamento = trabalhador => {
  trabalhadorSelecionado.value = trabalhador

  pagamento.value = {
    valor: saldoPendente(trabalhador),
    data: '2026-12-12',
    metodo: 'Transferência bancária',
    referencia: '',
    observacao: ''
  }

  mostrarPagamento.value = true
}

const registarPagamento = () => {
  const trabalhador = trabalhadorSelecionado.value
  const valor = Number(pagamento.value.valor)

  if (!trabalhador) return

  if (!valor || valor <= 0) {
    notificacao.value = 'Introduza um valor válido.'
    return
  }

  if (valor > saldoPendente(trabalhador)) {
    notificacao.value = 'O pagamento não pode ultrapassar o saldo pendente.'
    return
  }

  if (!pagamento.value.data || !pagamento.value.metodo) {
    notificacao.value = 'Preencha os campos obrigatórios.'
    return
  }

  trabalhador.pagamentos.push({
    id: Date.now(),
    data: pagamento.value.data,
    valor,
    metodo: pagamento.value.metodo,
    referencia: pagamento.value.referencia || 'Sem referência',
    observacao: pagamento.value.observacao
  })

  mostrarPagamento.value = false
  notificacao.value = 'Pagamento registado com sucesso!'

  setTimeout(() => {
    notificacao.value = ''
  }, 3500)
}

const fecharModais = () => {
  mostrarFicha.value = false
  mostrarPagamento.value = false
}

const formatarData = data => {
  if (!data) return '-'
  return new Date(data + 'T00:00:00').toLocaleDateString('pt-AO')
}
</script>

<template>
  <div class="salarios-page">

    <!-- CABEÇALHO -->
    <header class="cabecalho">
      <div class="titulo-area">
        <button class="btn-voltar" @click="router.push('/pagamentos')">
          <span>←</span>
        </button>

        <div>
          <span class="subtitulo">FINANCEIRO / GESTÃO SALARIAL</span>
          <h1>Gestão salarial</h1>
          <p>Controle os salários, pagamentos e valores pendentes dos trabalhadores.</p>
        </div>
      </div>

      <div class="periodo">
        <select v-model="mesSelecionado">
          <option v-for="mes in meses" :key="mes">{{ mes }}</option>
        </select>

        <select v-model="anoSelecionado">
          <option :value="2025">2025</option>
          <option :value="2026">2026</option>
          <option :value="2027">2027</option>
        </select>
      </div>
    </header>

    <!-- RESUMO -->
    <section class="resumo">

      <div class="card-resumo">
        <div class="icone azul">▤</div>
        <div>
          <span>Total da folha</span>
          <h2>{{ formatarMoeda(totalFolha) }}</h2>
          <small>Valor líquido previsto</small>
        </div>
      </div>

      <div class="card-resumo">
        <div class="icone verde">✓</div>
        <div>
          <span>Total pago</span>
          <h2>{{ formatarMoeda(totalPagoGeral) }}</h2>
          <small>Pagamentos efectuados</small>
        </div>
      </div>

      <div class="card-resumo">
        <div class="icone vermelho">◷</div>
        <div>
          <span>Por pagar</span>
          <h2>{{ formatarMoeda(totalPendente) }}</h2>
          <small>Saldo salarial pendente</small>
        </div>
      </div>

      <div class="card-resumo">
        <div class="icone roxo">♙</div>
        <div>
          <span>Trabalhadores</span>
          <h2>{{ trabalhadores.length }}</h2>
          <small>{{ trabalhadoresPendentes }} com saldo pendente</small>
        </div>
      </div>

    </section>

    <!-- FOLHA SALARIAL -->
    <section class="painel">

      <div class="painel-header">
        <div>
          <h2>Folha salarial</h2>
          <p>Lista de trabalhadores e situação dos respectivos salários.</p>
        </div>

        <span class="contador">{{ trabalhadoresFiltrados.length }} trabalhadores</span>
      </div>

      <div class="filtros">
        <div class="pesquisa">
          <span>⌕</span>
          <input
            v-model="pesquisa"
            type="text"
            placeholder="Pesquisar trabalhador, número ou cargo..."
          />
        </div>

        <select v-model="filtroSituacao">
          <option>Todas</option>
          <option>Pendente</option>
          <option>Parcialmente pago</option>
          <option>Pago</option>
        </select>
      </div>

      <div class="tabela-container">
        <table>
          <thead>
            <tr>
              <th>TRABALHADOR</th>
              <th>CARGO</th>
              <th>SALÁRIO BASE</th>
              <th>SUBSÍDIOS</th>
              <th>DESCONTOS</th>
              <th>SALÁRIO LÍQUIDO</th>
              <th>JÁ PAGO</th>
              <th>SALDO</th>
              <th>SITUAÇÃO</th>
              <th>ACÇÕES</th>
            </tr>
          </thead>

          <tbody>
            <tr v-for="t in trabalhadoresFiltrados" :key="t.id">
              <td>
                <div class="trabalhador">
                  <div class="avatar">{{ t.nome.charAt(0) }}</div>
                  <div>
                    <strong>{{ t.nome }}</strong>
                    <small>{{ t.numero }}</small>
                  </div>
                </div>
              </td>

              <td>{{ t.cargo }}</td>
              <td>{{ formatarMoeda(t.salarioBase) }}</td>
              <td class="valor-verde">+{{ formatarMoeda(t.subsidios) }}</td>
              <td class="valor-vermelho">-{{ formatarMoeda(t.descontos) }}</td>
              <td><strong>{{ formatarMoeda(salarioLiquido(t)) }}</strong></td>
              <td>{{ formatarMoeda(totalPago(t)) }}</td>
              <td class="valor-pendente">{{ formatarMoeda(saldoPendente(t)) }}</td>

              <td>
                <span
                  class="estado"
                  :class="{
                    pago: situacao(t) === 'Pago',
                    parcial: situacao(t) === 'Parcialmente pago',
                    pendente: situacao(t) === 'Pendente'
                  }"
                >
                  {{ situacao(t) }}
                </span>
              </td>

              <td>
                <div class="acoes">
                  <button class="btn-detalhes" title="Ver detalhes" @click="abrirFicha(t)">◉</button>
                  <button
                    v-if="saldoPendente(t) > 0"
                    class="btn-pagar"
                    @click="abrirPagamento(t)"
                  >
                    Pagar
                  </button>
                  <span v-else class="concluido">✓</span>
                </div>
              </td>
            </tr>

            <tr v-if="trabalhadoresFiltrados.length === 0">
              <td colspan="10" class="vazio">
                Nenhum trabalhador encontrado.
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>

    <!-- HISTÓRICO -->
    <section class="painel historico">
      <div class="painel-header">
        <div>
          <h2>Histórico de pagamentos</h2>
          <p>Últimos pagamentos salariais registados.</p>
        </div>
        <span class="contador">{{ historicoPagamentos.length }} registos</span>
      </div>

      <div class="tabela-container">
        <table>
          <thead>
            <tr>
              <th>DATA</th>
              <th>TRABALHADOR</th>
              <th>REFERÊNCIA</th>
              <th>MÉTODO</th>
              <th>VALOR PAGO</th>
            </tr>
          </thead>

          <tbody>
            <tr v-for="p in historicoPagamentos" :key="p.id">
              <td>{{ formatarData(p.data) }}</td>
              <td>
                <strong>{{ p.trabalhador }}</strong>
                <small class="numero-historico">{{ p.numero }}</small>
              </td>
              <td>{{ p.referencia }}</td>
              <td>{{ p.metodo }}</td>
              <td class="valor-verde"><strong>{{ formatarMoeda(p.valor) }}</strong></td>
            </tr>

            <tr v-if="historicoPagamentos.length === 0">
              <td colspan="5" class="vazio">Ainda não existem pagamentos registados.</td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>

    <!-- FICHA DO TRABALHADOR -->
    <div v-if="mostrarFicha && trabalhadorSelecionado" class="overlay" @click.self="fecharModais">
      <div class="modal ficha-modal">
        <div class="modal-header">
          <div>
            <span class="subtitulo">DETALHES SALARIAIS</span>
            <h2>{{ trabalhadorSelecionado.nome }}</h2>
          </div>
          <button class="fechar" @click="fecharModais">×</button>
        </div>

        <div class="dados-funcionario">
          <div>
            <span>Número</span>
            <strong>{{ trabalhadorSelecionado.numero }}</strong>
          </div>
          <div>
            <span>Cargo</span>
            <strong>{{ trabalhadorSelecionado.cargo }}</strong>
          </div>
          <div>
            <span>Departamento</span>
            <strong>{{ trabalhadorSelecionado.departamento }}</strong>
          </div>
        </div>

        <h3>Resumo salarial</h3>

        <div class="resumo-ficha">
          <div>
            <span>Salário base</span>
            <strong>{{ formatarMoeda(trabalhadorSelecionado.salarioBase) }}</strong>
          </div>
          <div>
            <span>Subsídios</span>
            <strong class="valor-verde">{{ formatarMoeda(trabalhadorSelecionado.subsidios) }}</strong>
          </div>
          <div>
            <span>Descontos</span>
            <strong class="valor-vermelho">{{ formatarMoeda(trabalhadorSelecionado.descontos) }}</strong>
          </div>
          <div>
            <span>Salário líquido</span>
            <strong>{{ formatarMoeda(salarioLiquido(trabalhadorSelecionado)) }}</strong>
          </div>
          <div>
            <span>Total pago</span>
            <strong class="valor-verde">{{ formatarMoeda(totalPago(trabalhadorSelecionado)) }}</strong>
          </div>
          <div>
            <span>Saldo pendente</span>
            <strong class="valor-pendente">{{ formatarMoeda(saldoPendente(trabalhadorSelecionado)) }}</strong>
          </div>
        </div>

        <h3>Pagamentos realizados</h3>

        <div class="pagamentos-ficha" v-if="trabalhadorSelecionado.pagamentos.length">
          <div
            v-for="p in trabalhadorSelecionado.pagamentos"
            :key="p.id"
            class="linha-pagamento"
          >
            <div>
              <strong>{{ formatarData(p.data) }}</strong>
              <small>{{ p.metodo }} · {{ p.referencia }}</small>
            </div>
            <strong class="valor-verde">{{ formatarMoeda(p.valor) }}</strong>
          </div>
        </div>

        <p v-else class="sem-pagamentos">Ainda não foram efectuados pagamentos.</p>

        <div class="modal-footer">
          <button class="btn-secundario" @click="fecharModais">Fechar</button>
          <button
            v-if="saldoPendente(trabalhadorSelecionado) > 0"
            class="btn-principal"
            @click="mostrarFicha = false; abrirPagamento(trabalhadorSelecionado)"
          >
            Registar pagamento
          </button>
        </div>
      </div>
    </div>

    <!-- MODAL DE PAGAMENTO -->
    <div v-if="mostrarPagamento && trabalhadorSelecionado" class="overlay" @click.self="fecharModais">
      <div class="modal pagamento-modal">

        <div class="modal-header">
          <div>
            <span class="subtitulo">PROCESSAMENTO SALARIAL</span>
            <h2>Registar pagamento</h2>
            <p>{{ trabalhadorSelecionado.nome }} · {{ trabalhadorSelecionado.numero }}</p>
          </div>
          <button class="fechar" @click="fecharModais">×</button>
        </div>

        <div class="saldo-info">
          <div>
            <span>Salário líquido</span>
            <strong>{{ formatarMoeda(salarioLiquido(trabalhadorSelecionado)) }}</strong>
          </div>
          <div>
            <span>Já pago</span>
            <strong class="valor-verde">{{ formatarMoeda(totalPago(trabalhadorSelecionado)) }}</strong>
          </div>
          <div>
            <span>Por pagar</span>
            <strong class="valor-pendente">{{ formatarMoeda(saldoPendente(trabalhadorSelecionado)) }}</strong>
          </div>
        </div>

        <form @submit.prevent="registarPagamento">

          <div class="campo">
            <label>Valor a pagar (Kz) *</label>
            <input
              v-model="pagamento.valor"
              type="number"
              min="1"
              :max="saldoPendente(trabalhadorSelecionado)"
              placeholder="Introduza o valor"
              required
            />
            <small>
              Saldo disponível: {{ formatarMoeda(saldoPendente(trabalhadorSelecionado)) }}
            </small>
          </div>

          <div class="campo">
            <label>Data do pagamento *</label>
            <input v-model="pagamento.data" type="date" required />
          </div>

          <div class="campo">
            <label>Método de pagamento *</label>
            <select v-model="pagamento.metodo" required>
              <option>Transferência bancária</option>
              <option>Numerário</option>
              <option>Multicaixa</option>
              <option>Depósito bancário</option>
            </select>
          </div>

          <div class="campo">
            <label>Referência</label>
            <input v-model="pagamento.referencia" placeholder="Ex.: TRF001" />
          </div>

          <div class="campo">
            <label>Observações</label>
            <textarea v-model="pagamento.observacao" rows="3" placeholder="Observações adicionais..."></textarea>
          </div>

          <div class="modal-footer">
            <button type="button" class="btn-secundario" @click="fecharModais">
              Cancelar
            </button>
            <button type="submit" class="btn-principal">
              Confirmar pagamento
            </button>
          </div>

        </form>
      </div>
    </div>

    <!-- NOTIFICAÇÃO -->
    <transition name="notificacao">
      <div v-if="notificacao" class="notificacao">
        <span>✓</span>
        {{ notificacao }}
        <button @click="notificacao = ''">×</button>
      </div>
    </transition>

  </div>
</template>

<style scoped>
.salarios-page {
  padding: 65px 28px 35px;
  background: #f5f7fb;
  min-height: 100vh;
  color: #172b4d;
}

.cabecalho {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 20px;
  margin-bottom: 27px;
}

.titulo-area {
  display: flex;
  align-items: center;
  gap: 15px;
}

.btn-voltar {
  width: 42px;
  height: 42px;
  border: 1px solid #e0e6ef;
  background: white;
  color: #1c3970;
  border-radius: 10px;
  cursor: pointer;
  font-size: 22px;
}

.subtitulo {
  font-size: 10px;
  letter-spacing: 1.2px;
  font-weight: 800;
  color: #71819b;
}

.cabecalho h1 {
  margin: 5px 0;
  font-size: 27px;
  font-weight: 800;
}

.cabecalho p,
.painel-header p {
  margin: 0;
  color: #8793a7;
  font-size: 12px;
}

.periodo {
  display: flex;
  gap: 9px;
}

.periodo select,
.filtros select {
  border: 1px solid #e1e7ef;
  background: white;
  border-radius: 9px;
  padding: 11px 13px;
  color: #34445e;
  outline: none;
}

.resumo {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 23px;
}

.card-resumo {
  background: white;
  border: 1px solid #e9edf4;
  border-radius: 13px;
  padding: 19px 16px;
  display: flex;
  align-items: center;
  gap: 13px;
  min-width: 0;
}

.icone {
  width: 43px;
  height: 43px;
  min-width: 43px;
  border-radius: 11px;
  display: grid;
  place-items: center;
  font-size: 20px;
  font-weight: bold;
}

.azul { background: #eaf0ff; color: #315cbb; }
.verde { background: #e4f7ed; color: #15945b; }
.vermelho { background: #fff0ed; color: #dc5c4d; }
.roxo { background: #f1ebff; color: #8156c9; }

.card-resumo span,
.card-resumo small {
  display: block;
  color: #8591a5;
  font-size: 11px;
}

.card-resumo h2 {
  margin: 5px 0;
  font-size: 17px;
  font-weight: 800;
  white-space: nowrap;
}

.painel {
  background: white;
  border: 1px solid #e9edf4;
  border-radius: 13px;
  margin-bottom: 22px;
  overflow: hidden;
}

.painel-header {
  padding: 20px 21px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.painel-header h2 {
  font-size: 16px;
  font-weight: 800;
  margin: 0 0 5px;
}

.contador {
  background: #edf2ff;
  color: #315cbb;
  padding: 7px 11px;
  border-radius: 7px;
  font-size: 11px;
  font-weight: 700;
}

.filtros {
  padding: 0 21px 17px;
  display: flex;
  justify-content: space-between;
  gap: 12px;
}

.pesquisa {
  display: flex;
  align-items: center;
  gap: 9px;
  border: 1px solid #e1e7ef;
  border-radius: 9px;
  padding: 0 12px;
  flex: 1;
  max-width: 470px;
  color: #8190a6;
}

.pesquisa input {
  width: 100%;
  padding: 11px 0;
  border: none;
  outline: none;
  font-size: 12px;
  color: #34445e;
}

.tabela-container {
  overflow-x: auto;
  width: 100%;
}

table {
  width: 100%;
  border-collapse: collapse;
  min-width: 1150px;
}

th {
  background: #f8faff;
  color: #7e8ba1;
  font-size: 9px;
  font-weight: 800;
  letter-spacing: .4px;
  text-align: left;
  padding: 13px 15px;
  white-space: nowrap;
}

td {
  padding: 13px 15px;
  border-top: 1px solid #eef1f5;
  font-size: 11px;
  color: #52627b;
  white-space: nowrap;
}

.trabalhador {
  display: flex;
  align-items: center;
  gap: 9px;
}

.avatar {
  width: 34px;
  height: 34px;
  display: grid;
  place-items: center;
  background: #eaf0ff;
  color: #315cbb;
  border-radius: 10px;
  font-weight: 800;
}

.trabalhador strong,
.trabalhador small,
.numero-historico {
  display: block;
}

.trabalhador strong {
  color: #263955;
  font-size: 11px;
}

.trabalhador small,
.numero-historico {
  color: #9aa5b5;
  font-size: 10px;
  margin-top: 3px;
}

.valor-verde { color: #15945b !important; }
.valor-vermelho { color: #dc5c4d !important; }
.valor-pendente { color: #d58a24 !important; }

.estado {
  display: inline-block;
  padding: 6px 9px;
  border-radius: 20px;
  font-size: 9px;
  font-weight: 800;
}

.estado.pago { background: #e4f7ed; color: #15945b; }
.estado.parcial { background: #fff5df; color: #b77b18; }
.estado.pendente { background: #fff0ed; color: #dc5c4d; }

.acoes {
  display: flex;
  align-items: center;
  gap: 7px;
}

.btn-detalhes {
  width: 29px;
  height: 29px;
  border: 1px solid #e2e8f0;
  background: white;
  color: #315cbb;
  border-radius: 7px;
  cursor: pointer;
}

.btn-pagar {
  background: #1c3970;
  color: white;
  border: none;
  padding: 7px 11px;
  border-radius: 7px;
  cursor: pointer;
  font-size: 10px;
  font-weight: 700;
}

.concluido {
  color: #15945b;
  font-weight: bold;
  padding: 5px;
}

.vazio {
  text-align: center;
  padding: 30px;
  color: #9aa5b5;
}

.historico {
  margin-top: 22px;
}

.numero-historico {
  display: block;
}

.overlay {
  position: fixed;
  inset: 0;
  z-index: 1000;
  background: rgba(15, 29, 52, .52);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 18px;
  overflow-y: auto;
}

.modal {
  width: 100%;
  max-width: 550px;
  background: white;
  border-radius: 15px;
  padding: 24px;
  box-shadow: 0 20px 70px rgba(0, 0, 0, .18);
  max-height: 92vh;
  overflow-y: auto;
}

.ficha-modal {
  max-width: 650px;
}

.modal-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 15px;
  margin-bottom: 22px;
}

.modal-header h2 {
  margin: 5px 0;
  font-size: 20px;
  color: #172b4d;
}

.modal-header p {
  font-size: 12px;
  color: #8591a5;
  margin: 5px 0 0;
}

.fechar {
  width: 32px;
  height: 32px;
  border: none;
  background: #f1f4f8;
  border-radius: 8px;
  font-size: 21px;
  color: #52627b;
  cursor: pointer;
}

.dados-funcionario,
.resumo-ficha {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  margin-bottom: 22px;
}

.dados-funcionario > div,
.resumo-ficha > div {
  background: #f7f9fc;
  border: 1px solid #edf0f5;
  border-radius: 9px;
  padding: 12px;
}

.dados-funcionario span,
.resumo-ficha span {
  display: block;
  color: #8591a5;
  font-size: 10px;
  margin-bottom: 6px;
}

.dados-funcionario strong,
.resumo-ficha strong {
  font-size: 12px;
  color: #263955;
}

.modal h3 {
  font-size: 13px;
  margin: 20px 0 12px;
}

.linha-pagamento {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid #edf0f5;
}

.linha-pagamento strong,
.linha-pagamento small {
  display: block;
  font-size: 11px;
}

.linha-pagamento small {
  color: #8591a5;
  margin-top: 5px;
}

.sem-pagamentos {
  font-size: 12px;
  color: #9aa5b5;
  background: #f7f9fc;
  padding: 14px;
  border-radius: 8px;
}

.saldo-info {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 9px;
  margin-bottom: 20px;
}

.saldo-info > div {
  padding: 12px;
  background: #f7f9fc;
  border-radius: 9px;
}

.saldo-info span,
.saldo-info strong {
  display: block;
}

.saldo-info span {
  font-size: 10px;
  color: #8591a5;
  margin-bottom: 6px;
}

.saldo-info strong {
  font-size: 12px;
}

.campo {
  margin-bottom: 15px;
}

.campo label {
  display: block;
  color: #34445e;
  font-size: 11px;
  font-weight: 700;
  margin-bottom: 7px;
}

.campo input,
.campo select,
.campo textarea {
  width: 100%;
  border: 1px solid #e1e7ef;
  border-radius: 8px;
  padding: 11px 12px;
  outline: none;
  color: #34445e;
  background: white;
  font-size: 12px;
  box-sizing: border-box;
  font-family: inherit;
}

.campo input:focus,
.campo select:focus,
.campo textarea:focus {
  border-color: #315cbb;
}

.campo small {
  display: block;
  margin-top: 6px;
  color: #8793a7;
  font-size: 10px;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 22px;
}

.btn-secundario,
.btn-principal {
  padding: 11px 16px;
  border-radius: 8px;
  font-size: 11px;
  font-weight: 700;
  cursor: pointer;
}

.btn-secundario {
  background: white;
  border: 1px solid #e1e7ef;
  color: #52627b;
}

.btn-principal {
  background: #1c3970;
  color: white;
  border: none;
}

.notificacao {
  position: fixed;
  z-index: 1200;
  right: 25px;
  bottom: 25px;
  display: flex;
  align-items: center;
  gap: 10px;
  background: #172b4d;
  color: white;
  padding: 14px 18px;
  border-radius: 10px;
  box-shadow: 0 8px 25px rgba(0, 0, 0, .15);
  font-size: 12px;
}

.notificacao > span {
  background: #15945b;
  border-radius: 50%;
  width: 21px;
  height: 21px;
  display: grid;
  place-items: center;
}

.notificacao button {
  border: none;
  background: transparent;
  color: white;
  cursor: pointer;
  font-size: 18px;
  margin-left: 8px;
}

.notificacao-enter-active,
.notificacao-leave-active {
  transition: all .25s ease;
}

.notificacao-enter-from,
.notificacao-leave-to {
  opacity: 0;
  transform: translateY(12px);
}

@media (max-width: 1100px) {
  .resumo {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 700px) {
  .salarios-page {
    padding: 65px 14px 25px;
  }

  .cabecalho {
    align-items: flex-start;
    flex-direction: column;
  }

  .periodo {
    width: 100%;
  }

  .periodo select {
    flex: 1;
  }

  .resumo {
    grid-template-columns: 1fr;
  }

  .filtros {
    flex-direction: column;
  }

  .pesquisa {
    max-width: none;
  }

  .dados-funcionario,
  .resumo-ficha {
    grid-template-columns: repeat(2, 1fr);
  }

  .saldo-info {
    grid-template-columns: 1fr;
  }

  .modal {
    padding: 18px;
  }

  .modal-footer {
    flex-direction: column-reverse;
  }

  .modal-footer button {
    width: 100%;
  }
}
</style>
