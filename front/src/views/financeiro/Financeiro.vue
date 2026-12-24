

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useFinanceiroStore } from '../../stores/financeiro'

const financeiroStore = useFinanceiroStore()

// TESTE: CARREGAR CONTAS FINANCEIRAS
onMounted(async () => {
    const resultado = await financeiroStore.carregarContasFinanceiras()

    console.log('Resultado do carregamento:', resultado)
    console.log('Contas financeiras:', financeiroStore.contasFinanceiras)
})

const periodo = ref('Este mês')
const pesquisa = ref('')
const filtroTipo = ref('Todos')

// FORMATACAO
const formatar = valor =>
    new Intl.NumberFormat('pt-AO', {
        maximumFractionDigits: 0
    }).format(Number(valor || 0)) + ' Kz'

function converterData(data) {
    if (!data) return null

    // Formato DD/MM/YYYY
    if (/^\d{2}\/\d{2}\/\d{4}$/.test(data)) {
        const [dia, mes, ano] = data.split('/')
        return new Date(Number(ano), Number(mes) - 1, Number(dia))
    }

    // Formato YYYY-MM-DD
    const dataTexto = String(data).substring(0, 10)

    if (/^\d{4}-\d{2}-\d{2}$/.test(dataTexto)) {
        const [ano, mes, dia] = dataTexto.split('-')
        return new Date(Number(ano), Number(mes) - 1, Number(dia))
    }

    const resultado = new Date(data)
    return Number.isNaN(resultado.getTime()) ? null : resultado
}

function formatarData(data) {
    const dataConvertida = converterData(data)

    if (!dataConvertida) return '—'

    return dataConvertida.toLocaleDateString('pt-PT')
}

// PERIODO
const intervaloPeriodo = computed(() => {
    const hoje = new Date()
    hoje.setHours(0, 0, 0, 0)

    const inicio = new Date(hoje)

    if (periodo.value === 'Este mês') {
        inicio.setDate(1)
    } else if (periodo.value === 'Últimos 30 dias') {
        inicio.setDate(inicio.getDate() - 29)
    } else if (periodo.value === 'Este ano') {
        inicio.setMonth(0, 1)
    }

    return { inicio, fim: hoje }
})

// MOVIMENTOS REAIS
const movimentos = computed(() => {
    return financeiroStore.todosMovimentos.map(item => {
        const tipo = item.tipoMovimento || item.tipo

        return {
            ...item,
            descricao: item.descricao || 'Movimento financeiro',
            categoria: item.categoria || 'Outros',
            data: item.data || item.criadoEm,
            dataFormatada: formatarData(item.data || item.criadoEm),
            tipo,
            valor: Number(item.valor || 0),
            estado: item.estado || 'Confirmado'
        }
    })
})

// MOVIMENTOS DO PERIODO
const movimentosPeriodo = computed(() => {
    const { inicio, fim } = intervaloPeriodo.value

    return movimentos.value.filter(item => {
        const data = converterData(item.data)

        if (!data) return false

        data.setHours(0, 0, 0, 0)

        return data >= inicio && data <= fim
    })
})

// RESUMO
const totalEntradasPeriodo = computed(() =>
    movimentosPeriodo.value
        .filter(item => item.tipo === 'Entrada')
        .reduce((total, item) => total + item.valor, 0)
)

const totalSaidasPeriodo = computed(() =>
    movimentosPeriodo.value
        .filter(item => item.tipo === 'Saída')
        .reduce((total, item) => total + item.valor, 0)
)

const resumo = computed(() => ({
    saldo: financeiroStore.saldo,
    entradas: totalEntradasPeriodo.value,
    saidas: totalSaidasPeriodo.value,
    pendente: financeiroStore.totalDividaEscolar
}))

// PERCENTAGEM
const percentagemEntradas = computed(() => {
    const total = resumo.value.entradas + resumo.value.saidas

    if (total <= 0) return 0

    return (resumo.value.entradas / total) * 100
})

// MOVIMENTOS FILTRADOS
const movimentosFiltrados = computed(() => {
    const termo = pesquisa.value.toLowerCase().trim()

    return movimentosPeriodo.value.filter(item => {
        const correspondePesquisa =
            item.descricao.toLowerCase().includes(termo) ||
            item.categoria.toLowerCase().includes(termo)

        const correspondeTipo =
            filtroTipo.value === 'Todos' ||
            item.tipo === filtroTipo.value

        return correspondePesquisa && correspondeTipo
    })
})

// ATALHOS
const atalhos = [
    {
        titulo: 'Registar entrada',
        descricao: 'Dinheiro recebido pela escola',
        icone: '＋',
        rota: '/pagamentos/entradas',
        cor: 'green'
    },
    {
        titulo: 'Registar saída',
        descricao: 'Despesas e pagamentos efectuados',
        icone: '−',
        rota: '/pagamentos/saidas',
        cor: 'red'
    },
    {
        titulo: 'Pagamentos escolares',
        descricao: 'Matrículas, propinas e taxas',
        icone: '▤',
        rota: '/pagamentos/escolares',
        cor: 'blue'
    },
    {
        titulo: 'Gestão de salários',
        descricao: 'Salários e remunerações',
        icone: '♙',
        rota: '/pagamentos/salarios',
        cor: 'purple'
    }
]
</script>


<template>
    <div class="financeiro">

        <!-- CABECALHO -->
        <div class="cabecalho">
            <div>
                <div class="breadcrumb">
                    <span>JASMY</span>
                    <span>/</span>
                    <span>Financeiro</span>
                </div>

                <h1>Painel financeiro</h1>
                <p>Acompanhe e controle toda a movimentação financeira da instituição.</p>
            </div>

            <div class="cabecalho-acoes">
                <select v-model="periodo" class="select-periodo">
                    <option>Este mês</option>
                    <option>Últimos 30 dias</option>
                    <option>Este ano</option>
                </select>

                <RouterLink to="/pagamentos/entradas" class="botao-principal">
                    <span>＋</span>
                    Novo movimento
                </RouterLink>
            </div>
        </div>

        <!-- SALDO PRINCIPAL -->
        <section class="saldo-section">
            <div class="saldo-card">
                <div class="saldo-conteudo">
                    <div class="saldo-label">
                        <span class="saldo-indicador"></span>
                        SALDO DISPONÍVEL
                    </div>

                    <h2>{{ formatar(resumo.saldo) }}</h2>

                    <p>
                        <span class="saldo-icon">↗</span>
                        Saldo actual da instituição
                    </p>
                </div>

                <div class="saldo-lateral">
                    <div class="saldo-simbolo">J</div>
                    <span>JASMY FINANCE</span>
                </div>

                <div class="decoracao decoracao-1"></div>
                <div class="decoracao decoracao-2"></div>
            </div>

            <div class="resumo-cards">
                <div class="resumo-card">
                    <div class="resumo-topo">
                        <span class="resumo-icone entrada">↙</span>
                        <span class="resumo-tag positiva">Entradas</span>
                    </div>

                    <h3>{{ formatar(resumo.entradas) }}</h3>
                    <p>Total de dinheiro recebido</p>
                </div>

                <div class="resumo-card">
                    <div class="resumo-topo">
                        <span class="resumo-icone saida">↗</span>
                        <span class="resumo-tag negativa">Saídas</span>
                    </div>

                    <h3>{{ formatar(resumo.saidas) }}</h3>
                    <p>Total de despesas efectuadas</p>
                </div>

                <div class="resumo-card">
                    <div class="resumo-topo">
                        <span class="resumo-icone pendente">◷</span>
                        <span class="resumo-tag espera">Pendentes</span>
                    </div>

                    <h3>{{ formatar(resumo.pendente) }}</h3>
                    <p>Valores ainda por receber</p>
                </div>
            </div>
        </section>

        <!-- ANALISE FINANCEIRA -->
        <section class="analise-grid">
            <div class="painel analise-card">
                <div class="painel-cabecalho">
                    <div>
                        <h3>Resumo das movimentações</h3>
                        <p>Distribuição das entradas e saídas</p>
                    </div>
                    <span class="periodo-label">{{ periodo }}</span>
                </div>

                <div class="barra-resumo">
                    <div
                        class="barra-entrada"
                        :style="{ width: percentagemEntradas + '%' }"
                    ></div>
                    <div
                        class="barra-saida"
                        :style="{ width: (100 - percentagemEntradas) + '%' }"
                    ></div>
                </div>

                <div class="legenda-resumo">
                    <div>
                        <span class="ponto verde"></span>
                        <div>
                            <small>Entradas</small>
                            <strong>{{ formatar(resumo.entradas) }}</strong>
                        </div>
                    </div>

                    <div>
                        <span class="ponto vermelho"></span>
                        <div>
                            <small>Saídas</small>
                            <strong>{{ formatar(resumo.saidas) }}</strong>
                        </div>
                    </div>
                </div>

                <div class="nota-analise">
                    <span>ⓘ</span>
                  Valores reais dos movimentos registados no período seleccionado.
                </div>
            </div>

            <div class="painel operacoes-card">
                <div class="painel-cabecalho">
                    <div>
                        <h3>Acesso rápido</h3>
                        <p>Principais operações financeiras</p>
                    </div>
                </div>

                <div class="operacoes-lista">
                    <RouterLink
                        v-for="atalho in atalhos"
                        :key="atalho.titulo"
                        :to="atalho.rota"
                        class="operacao"
                    >
                        <span class="operacao-icone" :class="atalho.cor">
                            {{ atalho.icone }}
                        </span>

                        <span class="operacao-texto">
                            <strong>{{ atalho.titulo }}</strong>
                            <small>{{ atalho.descricao }}</small>
                        </span>

                        <span class="operacao-seta">›</span>
                    </RouterLink>
                </div>
            </div>
        </section>

        <!-- HISTORICO -->
        <section class="painel historico">
            <div class="historico-cabecalho">
                <div>
                    <h3>Movimentos recentes</h3>
                    <p>Consulte as últimas operações realizadas.</p>
                </div>

                <RouterLink to="/pagamentos/historico" class="link-historico">
                    Ver histórico completo →
                </RouterLink>
            </div>

            <div class="filtros">
                <div class="pesquisa">
                    <span>⌕</span>
                    <input
                        v-model="pesquisa"
                        type="text"
                        placeholder="Pesquisar por descrição ou categoria..."
                    />
                </div>

                <select v-model="filtroTipo" class="select-filtro">
                    <option>Todos</option>
                    <option>Entrada</option>
                    <option>Saída</option>
                </select>
            </div>

            <div class="tabela-container">
                <table>
                    <thead>
                        <tr>
                            <th>DESCRIÇÃO</th>
                            <th>CATEGORIA</th>
                            <th>DATA</th>
                            <th>TIPO</th>
                            <th>VALOR</th>
                            <th>ESTADO</th>
                        </tr>
                    </thead>

                    <tbody>
                        <tr v-for="item in movimentosFiltrados" :key="item.id">
                            <td>
                                <div class="descricao-movimento">
                                    <span
                                        class="movimento-icone"
                                        :class="item.tipo === 'Entrada' ? 'entrada' : 'saida'"
                                    >
                                        {{ item.tipo === 'Entrada' ? '↙' : '↗' }}
                                    </span>
                                    <strong>{{ item.descricao }}</strong>
                                </div>
                            </td>

                            <td class="categoria">{{ item.categoria }}</td>
                            <td class="data">{{ item.data }}</td>

                            <td>
                                <span
                                    class="tipo-tag"
                                    :class="item.tipo === 'Entrada' ? 'entrada' : 'saida'"
                                >
                                    {{ item.tipo }}
                                </span>
                            </td>

                            <td
                                class="valor"
                                :class="item.tipo === 'Entrada' ? 'positivo' : 'negativo'"
                            >
                                {{ item.tipo === 'Entrada' ? '+' : '-' }}
                                {{ formatar(item.valor) }}
                            </td>

                            <td>
                                <span class="estado-tag">
                                    <span></span>
                                    {{ item.estado }}
                                </span>
                            </td>
                        </tr>

                        <tr v-if="movimentosFiltrados.length === 0">
                            <td colspan="6" class="sem-resultados">
                                Nenhum movimento encontrado.
                            </td>
                        </tr>
                    </tbody>
                </table>
            </div>

            <div class="historico-rodape">
                A apresentar {{ movimentosFiltrados.length }} movimento(s).
            </div>
        </section>

        <footer class="financeiro-footer">
            <span>JASMY · Gestão Escolar</span>
            <span>Módulo Financeiro</span>
        </footer>

    </div>
</template>

<style scoped>
.financeiro {
    width: 100%;
    max-width: 1600px;
    margin: auto;
    padding: 30px;
    color: #263449;
}

.cabecalho {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 20px;
    margin-bottom: 28px;
}

.breadcrumb {
    display: flex;
    gap: 9px;
    margin-bottom: 10px;
    color: #94a3b8;
    font-size: 11px;
    font-weight: 700;
    letter-spacing: 1px;
}

.breadcrumb span:last-child {
    color: #2563eb;
}

.cabecalho h1 {
    color: #172b4d;
    font-size: 27px;
    font-weight: 750;
    letter-spacing: -0.7px;
}

.cabecalho p,
.painel-cabecalho p,
.historico-cabecalho p {
    color: #8491a5;
    font-size: 13px;
    margin-top: 6px;
}

.cabecalho-acoes {
    display: flex;
    gap: 10px;
}

.select-periodo,
.select-filtro {
    background: white;
    border: 1px solid #e5eaf1;
    border-radius: 10px;
    padding: 11px 14px;
    color: #475569;
    outline: none;
    font-size: 12px;
}

.botao-principal {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 12px 17px;
    border-radius: 10px;
    background: #2563eb;
    color: white;
    text-decoration: none;
    font-size: 12px;
    font-weight: 650;
    box-shadow: 0 5px 14px rgba(37, 99, 235, .18);
    transition: .2s;
}

.botao-principal:hover {
    background: #1d4ed8;
    transform: translateY(-2px);
}

.botao-principal span {
    font-size: 18px;
}

/* SALDO */

.saldo-section {
    display: grid;
    grid-template-columns: 1.05fr 1.5fr;
    gap: 18px;
    margin-bottom: 22px;
}

.saldo-card {
    min-height: 220px;
    padding: 27px;
    border-radius: 18px;
    background: linear-gradient(125deg, #172b4d, #1e4173 65%, #2563a8);
    color: white;
    position: relative;
    overflow: hidden;
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    box-shadow: 0 12px 30px rgba(23, 43, 77, .16);
}

.saldo-conteudo,
.saldo-lateral {
    position: relative;
    z-index: 2;
}

.saldo-label {
    display: flex;
    align-items: center;
    gap: 9px;
    color: #c6d5ea;
    font-size: 10px;
    letter-spacing: 1.5px;
    font-weight: 700;
}

.saldo-indicador {
    width: 7px;
    height: 7px;
    background: #4ade80;
    border-radius: 50%;
    box-shadow: 0 0 9px #4ade80;
}

.saldo-card h2 {
    margin-top: 24px;
    font-size: clamp(23px, 2.5vw, 32px);
    font-weight: 750;
    letter-spacing: -1px;
}

.saldo-card p {
    margin-top: 17px;
    color: #c6d5ea;
    font-size: 12px;
}

.saldo-icon {
    color: #4ade80;
    margin-right: 5px;
}

.saldo-lateral {
    display: flex;
    align-items: center;
    flex-direction: column;
    gap: 8px;
    color: #a9c0df;
    font-size: 8px;
    letter-spacing: 1px;
}

.saldo-simbolo {
    width: 48px;
    height: 48px;
    display: grid;
    place-items: center;
    border: 1px solid rgba(255,255,255,.3);
    border-radius: 14px;
    font-size: 23px;
    font-weight: 800;
    color: white;
}

.decoracao {
    position: absolute;
    border: 1px solid rgba(255,255,255,.07);
    border-radius: 50%;
}

.decoracao-1 {
    width: 250px;
    height: 250px;
    right: -90px;
    bottom: -160px;
}

.decoracao-2 {
    width: 180px;
    height: 180px;
    right: -40px;
    bottom: -120px;
}

/* RESUMO */

.resumo-cards {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 12px;
}

.resumo-card {
    display: flex;
    flex-direction: column;
    justify-content: center;
    padding: 20px 17px;
    background: white;
    border: 1px solid #e9edf3;
    border-radius: 15px;
    min-width: 0;
    transition: .2s;
}

.resumo-card:hover {
    border-color: #cbdaf5;
    transform: translateY(-2px);
}

.resumo-topo {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 5px;
    margin-bottom: 19px;
}

.resumo-icone {
    display: grid;
    place-items: center;
    width: 35px;
    height: 35px;
    border-radius: 10px;
    font-size: 19px;
    font-weight: 700;
}

.resumo-icone.entrada {
    color: #059669;
    background: #ecfdf5;
}

.resumo-icone.saida {
    color: #e11d48;
    background: #fff1f2;
}

.resumo-icone.pendente {
    color: #d97706;
    background: #fffbeb;
}

.resumo-tag {
    font-size: 10px;
    font-weight: 700;
}

.positiva { color: #059669; }
.negativa { color: #e11d48; }
.espera { color: #d97706; }

.resumo-card h3 {
    font-size: clamp(14px, 1.5vw, 20px);
    color: #172b4d;
    font-weight: 750;
    overflow-wrap: anywhere;
}

.resumo-card p {
    margin-top: 7px;
    color: #94a3b8;
    font-size: 10px;
}

/* PAINEIS */

.analise-grid {
    display: grid;
    grid-template-columns: 1.1fr 1fr;
    gap: 18px;
    margin-bottom: 22px;
}

.painel {
    background: white;
    border: 1px solid #e9edf3;
    border-radius: 15px;
    box-shadow: 0 3px 12px rgba(15, 23, 42, .025);
}

.analise-card,
.operacoes-card {
    padding: 22px;
}

.painel-cabecalho,
.historico-cabecalho {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 12px;
}

.painel-cabecalho h3,
.historico-cabecalho h3 {
    font-size: 15px;
    color: #172b4d;
    font-weight: 750;
}

.periodo-label {
    background: #f1f5f9;
    color: #64748b;
    padding: 7px 10px;
    border-radius: 7px;
    font-size: 10px;
}

.barra-resumo {
    display: flex;
    height: 12px;
    overflow: hidden;
    background: #f1f5f9;
    border-radius: 20px;
    margin: 37px 0 25px;
}

.barra-entrada {
    background: #10b981;
    border-radius: 20px 0 0 20px;
}

.barra-saida {
    background: #fb7185;
    border-radius: 0 20px 20px 0;
}

.legenda-resumo {
    display: flex;
    justify-content: space-between;
    gap: 15px;
}

.legenda-resumo > div {
    display: flex;
    align-items: flex-start;
    gap: 9px;
}

.ponto {
    width: 9px;
    height: 9px;
    border-radius: 50%;
    margin-top: 4px;
}

.ponto.verde { background: #10b981; }
.ponto.vermelho { background: #fb7185; }

.legenda-resumo small,
.legenda-resumo strong {
    display: block;
}

.legenda-resumo small {
    color: #94a3b8;
    font-size: 10px;
    margin-bottom: 5px;
}

.legenda-resumo strong {
    color: #334155;
    font-size: 13px;
}

.nota-analise {
    margin-top: 24px;
    padding: 11px;
    border-radius: 8px;
    background: #f8fafc;
    color: #94a3b8;
    font-size: 10px;
}

.nota-analise span {
    margin-right: 5px;
    color: #2563eb;
}

/* OPERACOES */

.operacoes-lista {
    margin-top: 15px;
}

.operacao {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 11px 5px;
    text-decoration: none;
    border-bottom: 1px solid #f1f5f9;
    transition: .2s;
}

.operacao:last-child {
    border-bottom: none;
}

.operacao:hover {
    padding-left: 10px;
    background: #f8fafc;
    border-radius: 9px;
}

.operacao-icone {
    display: grid;
    place-items: center;
    width: 38px;
    height: 38px;
    border-radius: 10px;
    font-size: 20px;
    font-weight: 700;
}

.operacao-icone.green { background: #ecfdf5; color: #059669; }
.operacao-icone.red { background: #fff1f2; color: #e11d48; }
.operacao-icone.blue { background: #eff6ff; color: #2563eb; }
.operacao-icone.purple { background: #f5f3ff; color: #7c3aed; }

.operacao-texto {
    flex: 1;
    min-width: 0;
}

.operacao-texto strong,
.operacao-texto small {
    display: block;
}

.operacao-texto strong {
    color: #334155;
    font-size: 12px;
}

.operacao-texto small {
    margin-top: 4px;
    color: #94a3b8;
    font-size: 10px;
}

.operacao-seta {
    color: #94a3b8;
    font-size: 22px;
}

/* HISTORICO */

.historico {
    overflow: hidden;
}

.historico-cabecalho {
    padding: 22px;
}

.link-historico {
    color: #2563eb;
    font-size: 11px;
    font-weight: 700;
    text-decoration: none;
}

.link-historico:hover {
    text-decoration: underline;
}

.filtros {
    display: flex;
    gap: 12px;
    padding: 15px 22px;
    border-top: 1px solid #f1f5f9;
    border-bottom: 1px solid #f1f5f9;
}

.pesquisa {
    display: flex;
    align-items: center;
    gap: 10px;
    flex: 1;
    border: 1px solid #e5eaf1;
    border-radius: 9px;
    padding: 0 13px;
}

.pesquisa span {
    color: #94a3b8;
    font-size: 21px;
}

.pesquisa input {
    width: 100%;
    border: none;
    outline: none;
    padding: 11px 0;
    color: #334155;
    font-size: 12px;
}

.pesquisa input::placeholder {
    color: #a0aabd;
}

.tabela-container {
    width: 100%;
    overflow-x: auto;
}

table {
    width: 100%;
    min-width: 780px;
    border-collapse: collapse;
}

thead {
    background: #f8fafc;
}

th {
    padding: 14px 20px;
    color: #94a3b8;
    font-size: 9px;
    letter-spacing: .7px;
    font-weight: 750;
    text-align: left;
}

td {
    padding: 15px 20px;
    border-bottom: 1px solid #f1f5f9;
    font-size: 11px;
}

tbody tr:hover {
    background: #fafcff;
}

.descricao-movimento {
    display: flex;
    align-items: center;
    gap: 10px;
}

.descricao-movimento strong {
    color: #334155;
    font-size: 11px;
    font-weight: 650;
}

.movimento-icone {
    display: grid;
    place-items: center;
    width: 30px;
    height: 30px;
    border-radius: 9px;
    font-size: 15px;
    font-weight: 700;
}

.movimento-icone.entrada {
    background: #ecfdf5;
    color: #059669;
}

.movimento-icone.saida {
    background: #fff1f2;
    color: #e11d48;
}

.categoria,
.data {
    color: #8491a5;
}

.tipo-tag {
    display: inline-block;
    padding: 6px 9px;
    border-radius: 6px;
    font-size: 10px;
    font-weight: 650;
}

.tipo-tag.entrada {
    background: #ecfdf5;
    color: #059669;
}

.tipo-tag.saida {
    background: #fff1f2;
    color: #e11d48;
}

.valor {
    font-weight: 750;
    white-space: nowrap;
}

.valor.positivo { color: #059669; }
.valor.negativo { color: #e11d48; }

.estado-tag {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 6px 9px;
    border-radius: 20px;
    background: #ecfdf5;
    color: #059669;
    font-size: 9px;
    font-weight: 650;
    white-space: nowrap;
}

.estado-tag span {
    width: 6px;
    height: 6px;
    background: #10b981;
    border-radius: 50%;
}

.sem-resultados {
    padding: 35px;
    color: #94a3b8;
    text-align: center;
}

.historico-rodape {
    padding: 14px 22px;
    color: #94a3b8;
    font-size: 10px;
    border-top: 1px solid #f1f5f9;
}

.financeiro-footer {
    display: flex;
    justify-content: space-between;
    padding: 22px 2px 5px;
    color: #a0aabd;
    font-size: 10px;
}

/* RESPONSIVO */

@media (max-width: 1100px) {
    .saldo-section {
        grid-template-columns: 1fr;
    }
}

@media (max-width: 850px) {
    .analise-grid {
        grid-template-columns: 1fr;
    }

    .cabecalho {
        align-items: flex-start;
        flex-direction: column;
    }
}

@media (max-width: 600px) {
    .financeiro {
        padding: 18px 13px;
    }

    .cabecalho-acoes {
        width: 100%;
        flex-wrap: wrap;
    }

    .botao-principal {
        flex: 1;
        justify-content: center;
    }

    .resumo-cards {
        grid-template-columns: 1fr;
    }

    .saldo-card {
        min-height: 190px;
        padding: 22px;
    }

    .saldo-lateral {
        display: none;
    }

    .filtros {
        flex-direction: column;
    }

    .historico-cabecalho {
        align-items: flex-start;
        flex-direction: column;
    }
}
</style>
