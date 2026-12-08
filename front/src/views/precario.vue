
<script setup>
import { ref, computed, onMounted } from 'vue';
import api from '../services/api.js';
import Notificacao from '../components/Notificacao.vue';

const precarios = ref([]);
const cursos = ref([]);
const notificacao = ref(null);

const mostrarFormulario = ref(false);
const pesquisa = ref('');
const filtroNivel = ref('Todos');

const precarioSelecionado = ref(null);
const mostrarFicha = ref(false);

const precarioEmEdicao = ref(null);
const idPrecarioEmEdicao = ref(null);
const idPrecarioEliminar = ref(null);

const novoPrecario = ref({
    nivelEnsino: '',
    classe: '',
    curso: null,
    precoMatricula: '',
    precoConfirmacao: '',
    ativo: true
});

// Classes disponíveis
const classesPorNivel = {
    'Primário': [
        '1ª Classe',
        '2ª Classe',
        '3ª Classe',
        '4ª Classe',
        '5ª Classe',
        '6ª Classe'
    ],
    'I Ciclo': [
        '7ª Classe',
        '8ª Classe',
        '9ª Classe'
    ],
    'II Ciclo': [
        '10ª Classe',
        '11ª Classe',
        '12ª Classe',
        '13ª Classe'
    ]
};

const classesDisponiveis = computed(() => {
    return classesPorNivel[novoPrecario.value.nivelEnsino] || [];
});

const cursosDisponiveis = computed(() =>
    cursos.value.filter(curso => curso.ativo)
);

// Filtros
const precariosFiltrados = computed(() => {
    const termo = pesquisa.value.toLowerCase();

    return precarios.value.filter(p => {
        const correspondePesquisa =
            (p.classe || '').toLowerCase().includes(termo) ||
            (p.nivelEnsino || '').toLowerCase().includes(termo) ||
            (p.curso?.nome || '').toLowerCase().includes(termo);

        const correspondeNivel =
            filtroNivel.value === 'Todos' ||
            p.nivelEnsino === filtroNivel.value;

        return correspondePesquisa && correspondeNivel;
    });
});

// Totais
const totalPrecarios = computed(() => precarios.value.length);

const totalAtivos = computed(() =>
    precarios.value.filter(p => p.ativo).length
);

const totalInativos = computed(() =>
    precarios.value.filter(p => !p.ativo).length
);

// Carregar dados
async function carregarDados() {
    try {
        const [respostaPrecarios, respostaCursos] = await Promise.all([
            api.get('/precarios'),
            api.get('/cursos')
        ]);

        precarios.value = respostaPrecarios.data;
        cursos.value = respostaCursos.data;

    } catch (erro) {
        console.error('Erro ao carregar dados:', erro);

        notificacao.value.notificar(
            'Não foi possível carregar o preçário!',
            'erro'
        );
    }
}

onMounted(carregarDados);

// Formulário
function abrirFormulario() {
    limparFormulario();
    mostrarFormulario.value = true;
}

function fecharFormulario() {
    mostrarFormulario.value = false;
}

function limparFormulario() {
    novoPrecario.value = {
        nivelEnsino: '',
        classe: '',
        curso: null,
        precoMatricula: '',
        precoConfirmacao: '',
        ativo: true
    };
}

function alterarNivel() {
    novoPrecario.value.classe = '';
    novoPrecario.value.curso = null;
}

// Registar preço
async function guardarPrecario() {
    const dados = { ...novoPrecario.value };

    if (!dados.nivelEnsino || !dados.classe ||
        dados.precoMatricula === '' || dados.precoConfirmacao === '') {
        notificacao.value.notificar(
            'Preencha todos os campos obrigatórios!',
            'erro'
        );
        return;
    }

    if (dados.nivelEnsino === 'II Ciclo' && !dados.curso) {
        notificacao.value.notificar(
            'Selecione o curso!',
            'erro'
        );
        return;
    }

    if (Number(dados.precoMatricula) < 0 ||
        Number(dados.precoConfirmacao) < 0) {
        notificacao.value.notificar(
            'Os preços não podem ser negativos!',
            'erro'
        );
        return;
    }

    dados.precoMatricula = Number(dados.precoMatricula);
    dados.precoConfirmacao = Number(dados.precoConfirmacao);

    dados.curso = dados.nivelEnsino === 'II Ciclo'
        ? { id: Number(dados.curso) }
        : null;

    try {
        const resposta = await api.post('/precarios', dados);

        precarios.value.push(resposta.data);

        limparFormulario();
        fecharFormulario();

        notificacao.value.notificar(
            'Preço registado com sucesso!',
            'sucesso'
        );

    } catch (erro) {
        console.error('Erro ao registar preço:', erro);

        notificacao.value.notificar(
            erro.response?.data?.message ||
            'Não foi possível registar o preço!',
            'erro'
        );
    }
}

// Visualizar
function visualizarPrecario(precario) {
    precarioSelecionado.value = precario;
    mostrarFicha.value = true;
}

function fecharFicha() {
    mostrarFicha.value = false;
    precarioSelecionado.value = null;
}

// Editar
function editarPrecario(precario) {
    idPrecarioEmEdicao.value = precario.id;

    precarioEmEdicao.value = {
        ...precario,
        curso: precario.curso?.id || null
    };
}

function cancelarEdicao() {
    precarioEmEdicao.value = null;
    idPrecarioEmEdicao.value = null;
}

async function guardarEdicao() {
    const dados = { ...precarioEmEdicao.value };

    dados.precoMatricula = Number(dados.precoMatricula);
    dados.precoConfirmacao = Number(dados.precoConfirmacao);

    dados.curso = dados.nivelEnsino === 'II Ciclo'
        ? { id: Number(dados.curso) }
        : null;

    try {
        const resposta = await api.put(
            `/precarios/${idPrecarioEmEdicao.value}`,
            dados
        );

        const index = precarios.value.findIndex(
            p => p.id === idPrecarioEmEdicao.value
        );

        if (index !== -1) {
            precarios.value[index] = resposta.data;
        }

        cancelarEdicao();

        notificacao.value.notificar(
            'Preço actualizado com sucesso!',
            'sucesso'
        );

    } catch (erro) {
        console.error('Erro ao actualizar preço:', erro);

        notificacao.value.notificar(
            erro.response?.data?.message ||
            'Não foi possível actualizar o preço!',
            'erro'
        );
    }
}

// Eliminar
function confirmarEliminacao(id) {
    idPrecarioEliminar.value = id;
}

function cancelarEliminacao() {
    idPrecarioEliminar.value = null;
}

async function eliminarPrecario(id) {
    try {
        await api.delete(`/precarios/${id}`);

        precarios.value = precarios.value.filter(p => p.id !== id);

        idPrecarioEliminar.value = null;

        notificacao.value.notificar(
            'Preço eliminado com sucesso!',
            'sucesso'
        );

    } catch (erro) {
        console.error('Erro ao eliminar preço:', erro);

        notificacao.value.notificar(
            'Não foi possível eliminar o preço!',
            'erro'
        );
    }
}
</script>


<template>
    <div class="pagina-precario">
        <Notificacao ref="notificacao" />

        <!-- Cabeçalho -->
        <div class="cabecalho">
            <div>
                <h1>Gestão de Preçário</h1>
                <p>Configure os valores de matrícula e confirmação por nível, classe e curso.</p>
            </div>

            <button class="btn-adicionar" @click="abrirFormulario">
                + Configurar Preço
            </button>
        </div>

        <!-- Cartões de resumo -->
        <div class="cartoes-resumo">
            <div class="cartao-resumo">
                <div class="icone icone-total">💰</div>
                <div>
                    <span>Configurações de Preços</span>
                    <h2>{{ totalPrecarios }}</h2>
                </div>
            </div>

            <div class="cartao-resumo">
                <div class="icone icone-ativo">✓</div>
                <div>
                    <span>Preços Activos</span>
                    <h2>{{ totalAtivos }}</h2>
                </div>
            </div>

            <div class="cartao-resumo">
                <div class="icone icone-inativo">Ⅱ</div>
                <div>
                    <span>Preços Inactivos</span>
                    <h2>{{ totalInativos }}</h2>
                </div>
            </div>
        </div>

        <!-- Lista de preços -->
        <div class="conteudo-precario">
            <div class="topo-lista">
                <div>
                    <h2>Preços Configurados</h2>
                    <p>Consulte e actualize os valores definidos pela escola.</p>
                </div>

                <div class="campo-pesquisa">
                    <span>⌕</span>
                    <input
                        v-model="pesquisa"
                        type="text"
                        placeholder="Pesquisar classe, nível ou curso..."
                    />
                </div>
            </div>

            <!-- Filtros -->
            <div class="filtros-nivel">
                <button
                    v-for="nivel in ['Todos', 'Primário', 'I Ciclo', 'II Ciclo']"
                    :key="nivel"
                    :class="{ selecionado: filtroNivel === nivel }"
                    @click="filtroNivel = nivel"
                >
                    {{ nivel }}
                </button>
            </div>

            <!-- Tabela -->
            <div class="tabela-container">
                <table>
                    <thead>
                        <tr>
                            <th>Nível</th>
                            <th>Classe</th>
                            <th>Curso</th>
                            <th>Preço Matrícula</th>
                            <th>Preço Confirmação</th>
                            <th>Estado</th>
                            <th>Acções</th>
                        </tr>
                    </thead>

                    <tbody>
                        <tr
                            v-for="p in precariosFiltrados"
                            :key="p.id"
                        >
                            <!-- Modo normal -->
                            <template v-if="idPrecarioEmEdicao !== p.id">
                                <td>
                                    <span class="nivel-badge">
                                        {{ p.nivelEnsino }}
                                    </span>
                                </td>

                                <td class="classe-texto">
                                    {{ p.classe }}
                                </td>

                                <td>
                                    {{ p.curso?.nome || '—' }}
                                </td>

                                <td>
                                    <span class="preco-matricula">
                                        {{ Number(p.precoMatricula).toLocaleString('pt-AO') }} Kz
                                    </span>
                                </td>

                                <td>
                                    <span class="preco-confirmacao">
                                        {{ Number(p.precoConfirmacao).toLocaleString('pt-AO') }} Kz
                                    </span>
                                </td>

                                <td>
                                    <span
                                        :class="p.ativo ? 'estado-ativo' : 'estado-inativo'"
                                    >
                                        {{ p.ativo ? 'Activo' : 'Inactivo' }}
                                    </span>
                                </td>

                                <td>
                                    <div class="acoes">
                                        <button
                                            class="btn-ver"
                                            @click="visualizarPrecario(p)"
                                        >
                                            Ver
                                        </button>

                                        <button
                                            class="btn-editar"
                                            @click="editarPrecario(p)"
                                        >
                                            Editar
                                        </button>

                                        <button
                                            class="btn-eliminar"
                                            @click="confirmarEliminacao(p.id)"
                                        >
                                            Eliminar
                                        </button>
                                    </div>
                                </td>
                            </template>

                            <!-- Modo de edição -->
                            <template v-else>
                                <td>
                                    {{ precarioEmEdicao.nivelEnsino }}
                                </td>

                                <td>
                                    {{ precarioEmEdicao.classe }}
                                </td>

                                <td>
                                    <select
                                        v-if="precarioEmEdicao.nivelEnsino === 'II Ciclo'"
                                        v-model="precarioEmEdicao.curso"
                                        class="input-edicao"
                                    >
                                        <option :value="null">Seleccionar curso</option>
                                        <option
                                            v-for="curso in cursosDisponiveis"
                                            :key="curso.id"
                                            :value="curso.id"
                                        >
                                            {{ curso.nome }}
                                        </option>
                                    </select>
                                    <span v-else>—</span>
                                </td>

                                <td>
                                    <input
                                        v-model="precarioEmEdicao.precoMatricula"
                                        type="number"
                                        min="0"
                                        class="input-edicao"
                                    />
                                </td>

                                <td>
                                    <input
                                        v-model="precarioEmEdicao.precoConfirmacao"
                                        type="number"
                                        min="0"
                                        class="input-edicao"
                                    />
                                </td>

                                <td>
                                    <select
                                        v-model="precarioEmEdicao.ativo"
                                        class="input-edicao"
                                    >
                                        <option :value="true">Activo</option>
                                        <option :value="false">Inactivo</option>
                                    </select>
                                </td>

                                <td>
                                    <div class="acoes">
                                        <button
                                            class="btn-guardar"
                                            @click="guardarEdicao"
                                        >
                                            Guardar
                                        </button>

                                        <button
                                            class="btn-cancelar"
                                            @click="cancelarEdicao"
                                        >
                                            Cancelar
                                        </button>
                                    </div>
                                </td>
                            </template>
                        </tr>

                        <tr v-if="precariosFiltrados.length === 0">
                            <td colspan="7" class="sem-resultados">
                                Nenhuma configuração de preço encontrada.
                            </td>
                        </tr>
                    </tbody>
                </table>
            </div>
        </div>

        <!-- Modal de registo -->
        <div
            v-if="mostrarFormulario"
            class="modal-fundo"
            @click.self="fecharFormulario"
        >
            <div class="modal">
                <div class="modal-cabecalho">
                    <div>
                        <h2>Configurar Preço</h2>
                        <p>Defina os valores para a classe seleccionada.</p>
                    </div>

                    <button class="btn-fechar" @click="fecharFormulario">
                        ×
                    </button>
                </div>

                <form @submit.prevent="guardarPrecario">
                    <div class="formulario-grid">

                        <div class="campo">
                            <label>Nível de Ensino *</label>
                            <select
                                v-model="novoPrecario.nivelEnsino"
                                @change="alterarNivel"
                                required
                            >
                                <option value="">Seleccionar nível</option>
                                <option value="Primário">Ensino Primário</option>
                                <option value="I Ciclo">I Ciclo</option>
                                <option value="II Ciclo">II Ciclo</option>
                            </select>
                        </div>

                        <div class="campo">
                            <label>Classe *</label>
                            <select
                                v-model="novoPrecario.classe"
                                :disabled="!novoPrecario.nivelEnsino"
                                required
                            >
                                <option value="">Seleccionar classe</option>
                                <option
                                    v-for="classe in classesDisponiveis"
                                    :key="classe"
                                    :value="classe"
                                >
                                    {{ classe }}
                                </option>
                            </select>
                        </div>

                        <div
                            v-if="novoPrecario.nivelEnsino === 'II Ciclo'"
                            class="campo campo-completo"
                        >
                            <label>Curso *</label>
                            <select
                                v-model="novoPrecario.curso"
                                required
                            >
                                <option value="">Seleccionar curso</option>
                                <option
                                    v-for="curso in cursosDisponiveis"
                                    :key="curso.id"
                                    :value="curso.id"
                                >
                                    {{ curso.nome }}
                                </option>
                            </select>
                        </div>

                        <div class="separador campo-completo">
                            <span>Valores a cobrar</span>
                        </div>

                        <div class="campo">
                            <label>Preço de Matrícula (Kz) *</label>
                            <input
                                v-model="novoPrecario.precoMatricula"
                                type="number"
                                min="0"
                                step="0.01"
                                placeholder="Ex.: 15000"
                                required
                            />
                        </div>

                        <div class="campo">
                            <label>Preço de Confirmação (Kz) *</label>
                            <input
                                v-model="novoPrecario.precoConfirmacao"
                                type="number"
                                min="0"
                                step="0.01"
                                placeholder="Ex.: 10000"
                                required
                            />
                        </div>

                    </div>

                    <div class="modal-accoes">
                        <button
                            type="button"
                            class="btn-cancelar"
                            @click="fecharFormulario"
                        >
                            Cancelar
                        </button>

                        <button type="submit" class="btn-guardar">
                            Guardar Preço
                        </button>
                    </div>
                </form>
            </div>
        </div>

        <!-- Modal de visualização -->
        <div
            v-if="mostrarFicha && precarioSelecionado"
            class="modal-fundo"
            @click.self="fecharFicha"
        >
            <div class="modal modal-ficha">
                <div class="modal-cabecalho">
                    <div>
                        <h2>Detalhes do Preçário</h2>
                        <p>Informações da configuração seleccionada.</p>
                    </div>

                    <button class="btn-fechar" @click="fecharFicha">
                        ×
                    </button>
                </div>

                <div class="ficha-conteudo">
                    <div class="ficha-icone">💰</div>

                    <h2>{{ precarioSelecionado.nivelEnsino }}</h2>

                    <span class="nivel-badge">
                        {{ precarioSelecionado.classe }}
                    </span>

                    <p class="ficha-curso">
                        {{ precarioSelecionado.curso?.nome || 'Sem curso associado' }}
                    </p>

                    <div class="ficha-precos">
                        <div class="preco-card">
                            <span>Preço de Matrícula</span>
                            <strong>
                                {{ Number(precarioSelecionado.precoMatricula).toLocaleString('pt-AO') }} Kz
                            </strong>
                        </div>

                        <div class="preco-card">
                            <span>Preço de Confirmação</span>
                            <strong>
                                {{ Number(precarioSelecionado.precoConfirmacao).toLocaleString('pt-AO') }} Kz
                            </strong>
                        </div>
                    </div>

                    <div class="ficha-estado">
                        <span>Estado da configuração</span>
                        <strong>
                            {{ precarioSelecionado.ativo ? 'Activo' : 'Inactivo' }}
                        </strong>
                    </div>
                </div>

                <div class="modal-accoes">
                    <button class="btn-cancelar" @click="fecharFicha">
                        Fechar
                    </button>
                </div>
            </div>
        </div>

        <!-- Confirmação de eliminação -->
        <div
            v-if="idPrecarioEliminar !== null"
            class="modal-fundo"
            @click.self="cancelarEliminacao"
        >
            <div class="modal modal-confirmacao">
                <div class="confirmacao-icone">!</div>

                <h2>Eliminar Configuração?</h2>

                <p>
                    Tens a certeza de que pretendes eliminar esta configuração
                    de preço? Esta acção não poderá ser desfeita.
                </p>

                <div class="modal-accoes">
                    <button
                        class="btn-cancelar"
                        @click="cancelarEliminacao"
                    >
                        Cancelar
                    </button>

                    <button
                        class="btn-eliminar"
                        @click="eliminarPrecario(idPrecarioEliminar)"
                    >
                        Sim, eliminar
                    </button>
                </div>
            </div>
        </div>

    </div>
</template>

<style scoped>
.pagina-precario {
    padding: 25px;
    color: #193e53;
    background: #f5f8fa;
    min-height: 100%;
}

.cabecalho {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 25px;
    gap: 15px;
}

.cabecalho h2 {
    font-size: 25px;
    font-weight: 700;
    color: #193e53;
    margin: 0 0 6px;
}

.cabecalho p {
    color: #8995a5;
    margin: 0;
    font-size: 14px;
}

.btn-adicionar {
    background: #193e53;
    color: white;
    border: none;
    padding: 12px 20px;
    border-radius: 9px;
    font-weight: 600;
    cursor: pointer;
    transition: .3s;
}

.btn-adicionar:hover {
    background: #70cfc3;
    color: #193e53;
    transform: translateY(-2px);
}

/* CARTÕES DE RESUMO */
.cartoes-resumo {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 18px;
    margin-bottom: 25px;
}

.cartao-resumo {
    background: white;
    border-radius: 13px;
    padding: 20px;
    display: flex;
    align-items: center;
    gap: 16px;
    box-shadow: 0 3px 12px rgba(25, 62, 83, .06);
    border: 1px solid #edf1f4;
}

.icone {
    width: 52px;
    height: 52px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 23px;
}

.icone-total {
    background: #e8f0f8;
}

.icone-ativo {
    background: #e1f7f1;
}

.icone-inativo {
    background: #fff0e8;
}

.cartao-resumo h3 {
    font-size: 25px;
    margin: 0;
    color: #193e53;
    font-weight: 700;
}

.cartao-resumo p {
    margin: 4px 0 0;
    font-size: 13px;
    color: #8995a5;
}

/* CONTEÚDO PRINCIPAL */
.conteudo-precario {
    background: white;
    border-radius: 14px;
    padding: 22px;
    box-shadow: 0 3px 12px rgba(25, 62, 83, .05);
    border: 1px solid #edf1f4;
}

.topo-lista {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 15px;
    margin-bottom: 20px;
}

.topo-lista h3 {
    margin: 0;
    font-size: 18px;
    font-weight: 700;
}

.campo-pesquisa {
    display: flex;
    align-items: center;
    gap: 10px;
    width: 320px;
    height: 44px;
    padding: 0 14px;
    box-sizing: border-box;
    border: 1px solid #dce4e9;
    border-radius: 9px;
    background: #fff;
    transition: .3s;
}

.campo-pesquisa:focus-within {
    border-color: #70cfc3;
    box-shadow: 0 0 0 3px rgba(112, 207, 195, .15);
}

.campo-pesquisa input {
    flex: 1;
    width: 100%;
    min-width: 0;
    height: 100%;
    padding: 0;
    border: none;
    outline: none;
    box-shadow: none;
    background: transparent;
    color: #193e53;
    font-size: 13px;
}

.campo-pesquisa input:focus {
    border: none;
    outline: none;
    box-shadow: none;
}

.campo-pesquisa input::placeholder {
    color: #8995a5;
}

@media (max-width: 850px) {
    .campo-pesquisa {
        width: 100%;
    }
}

.filtros-nivel {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
    margin-bottom: 20px;
}

.filtros-nivel button {
    border: 1px solid #dce5e9;
    background: #f7f9fa;
    color: #687987;
    padding: 9px 17px;
    border-radius: 8px;
    cursor: pointer;
    font-size: 13px;
    font-weight: 600;
    transition: .2s;
}

.filtros-nivel button:hover,
.filtros-nivel button.selecionado {
    background: #193e53;
    border-color: #193e53;
    color: white;
}

/* TABELA */
.tabela-container {
    width: 100%;
    overflow-x: auto;
    max-height: 490px;
    overflow-y: auto;
    border: 1px solid #edf1f4;
    border-radius: 10px;
}

table {
    width: 100%;
    min-width: 850px;
    border-collapse: collapse;
}

thead {
    position: sticky;
    top: 0;
    z-index: 2;
    background: #193e53;
    color: white;
}

th {
    padding: 15px 13px;
    text-align: left;
    font-size: 12px;
    font-weight: 600;
    white-space: nowrap;
}

td {
    padding: 14px 13px;
    border-bottom: 1px solid #edf1f4;
    font-size: 13px;
    color: #536575;
}

tbody tr:hover {
    background: #f5fbfa;
}

.nivel-badge {
    background: #e8f5f3;
    color: #287d72;
    padding: 6px 10px;
    border-radius: 20px;
    font-size: 11px;
    font-weight: 700;
    white-space: nowrap;
}

.classe-texto {
    font-weight: 600;
    color: #193e53;
}

.preco-matricula,
.preco-confirmacao {
    font-weight: 700;
    color: #193e53;
    white-space: nowrap;
}

.estado-ativo,
.estado-inativo {
    display: inline-block;
    padding: 6px 10px;
    border-radius: 20px;
    font-size: 11px;
    font-weight: 700;
}

.estado-ativo {
    background: #e1f7ed;
    color: #16845b;
}

.estado-inativo {
    background: #fff0ed;
    color: #cf5848;
}

/* BOTÕES DE ACÇÃO */
.acoes {
    display: flex;
    align-items: center;
    gap: 7px;
    white-space: nowrap;
}

.acoes button {
    border: none;
    border-radius: 7px;
    padding: 8px 10px;
    font-size: 12px;
    font-weight: 600;
    cursor: pointer;
    transition: .2s;
}

.btn-ver {
    background: #e8f0f8;
    color: #245a7a;
}

.btn-editar {
    background: #e1f7f1;
    color: #218477;
}

.btn-eliminar {
    background: #fff0ed;
    color: #cf5848;
}

.acoes button:hover {
    transform: translateY(-2px);
    filter: brightness(.96);
}

.input-edicao {
    width: 110px;
    padding: 8px;
    border: 1px solid #dce4e9;
    border-radius: 6px;
    outline: none;
}

.btn-guardar {
    background: #193e53;
    color: white;
}

.btn-cancelar {
    background: #edf1f4;
    color: #536575;
}

.sem-resultados {
    text-align: center;
    padding: 35px;
    color: #8995a5;
}

/* MODAIS */
.modal-fundo {
    position: fixed;
    inset: 0;
    z-index: 1000;
    background: rgba(13, 35, 48, .58);
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 20px;
    backdrop-filter: blur(3px);
}

.modal {
    width: 100%;
    max-width: 650px;
    max-height: 90vh;
    overflow-y: auto;
    background: white;
    border-radius: 16px;
    padding: 25px;
    box-shadow: 0 15px 50px rgba(0, 0, 0, .18);
    animation: aparecer .25s ease;
}

.modal-cabecalho {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 25px;
}

.modal-cabecalho h3 {
    color: #193e53;
    font-size: 21px;
    margin: 0;
}

.btn-fechar {
    border: none;
    background: #f0f4f6;
    color: #536575;
    width: 34px;
    height: 34px;
    border-radius: 50%;
    font-size: 20px;
    cursor: pointer;
}

.formulario-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 18px;
}

.campo {
    display: flex;
    flex-direction: column;
    gap: 8px;
}

.campo label {
    font-size: 13px;
    font-weight: 600;
    color: #536575;
}

.campo input,
.campo select {
    width: 100%;
    padding: 12px;
    border: 1px solid #dce4e9;
    border-radius: 8px;
    outline: none;
    background: white;
    color: #193e53;
    font-size: 13px;
    box-sizing: border-box;
}

.campo input:focus,
.campo select:focus {
    border-color: #70cfc3;
    box-shadow: 0 0 0 3px rgba(112, 207, 195, .13);
}

.campo-completo {
    grid-column: 1 / -1;
}

.separador {
    grid-column: 1 / -1;
    border: none;
    border-top: 1px solid #edf1f4;
    margin: 5px 0;
}

.modal-accoes {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
    margin-top: 25px;
}

.modal-accoes button {
    padding: 11px 20px;
    border-radius: 8px;
    border: none;
    font-weight: 600;
    cursor: pointer;
}

.modal-accoes button:last-child {
    background: #193e53;
    color: white;
}

.modal-accoes button:first-child {
    background: #edf1f4;
    color: #536575;
}

/* FICHA DE PREÇÁRIO */
.modal-ficha {
    background: white;
    width: 100%;
    max-width: 520px;
    border-radius: 16px;
    padding: 25px;
    box-shadow: 0 15px 50px rgba(0, 0, 0, .18);
    animation: aparecer .25s ease;
}

.ficha-conteudo {
    text-align: center;
}

.ficha-icone {
    width: 65px;
    height: 65px;
    margin: 0 auto 15px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #e1f7f1;
    color: #218477;
    border-radius: 18px;
    font-size: 28px;
}

.ficha-conteudo h3 {
    margin: 0 0 8px;
    color: #193e53;
}

.ficha-curso {
    color: #8995a5;
    font-size: 13px;
    margin-bottom: 20px;
}

.ficha-precos {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 12px;
    margin: 20px 0;
}

.preco-card {
    background: #f5f9fa;
    border: 1px solid #e7eef1;
    padding: 18px 10px;
    border-radius: 11px;
}

.preco-card p {
    font-size: 12px;
    color: #8995a5;
    margin: 0 0 10px;
}

.preco-card h3 {
    font-size: 20px;
    color: #193e53;
    margin: 0;
}

.ficha-estado {
    margin-top: 15px;
}

/* CONFIRMAÇÃO */
.modal-confirmacao {
    width: 100%;
    max-width: 420px;
    background: white;
    border-radius: 15px;
    padding: 28px;
    text-align: center;
    box-shadow: 0 15px 50px rgba(0, 0, 0, .18);
    animation: aparecer .25s ease;
}

.confirmacao-icone {
    width: 60px;
    height: 60px;
    border-radius: 50%;
    background: #fff0ed;
    color: #cf5848;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 25px;
    margin: 0 auto 15px;
}

@keyframes aparecer {
    from {
        opacity: 0;
        transform: translateY(12px);
    }
    to {
        opacity: 1;
        transform: translateY(0);
    }
}

/* RESPONSIVIDADE */
@media (max-width: 850px) {
    .cartoes-resumo {
        grid-template-columns: 1fr 1fr;
    }

    .topo-lista {
        align-items: flex-start;
        flex-direction: column;
    }

    .campo-pesquisa {
        width: 100%;
        box-sizing: border-box;
    }
}

@media (max-width: 600px) {
    .pagina-precario {
        padding: 15px;
    }

    .cabecalho {
        align-items: flex-start;
        flex-direction: column;
    }

    .cartoes-resumo {
        grid-template-columns: 1fr;
    }

    .conteudo-precario {
        padding: 14px;
    }

    .formulario-grid {
        grid-template-columns: 1fr;
    }

    .campo-completo,
    .separador {
        grid-column: auto;
    }

    .ficha-precos {
        grid-template-columns: 1fr;
    }

    .modal {
        padding: 18px;
    }
}
</style>

