
<script setup>
import { ref, computed, onMounted } from 'vue';
import api from '../services/api.js';
import Notificacao from '../components/Notificacao.vue';

const professores = ref([]);
const notificacao = ref(null);

const mostrarFormulario = ref(false);
const pesquisa = ref('');
const nivelSelecionado = ref('Todos');

const professorSelecionado = ref(null);
const mostrarFicha = ref(false);

const professorEmEdicao = ref(null);
const idProfessorEmEdicao = ref(null);
const idProfessorEliminar = ref(null);

const novoProfessor = ref({
    nomeCompleto: '',
    numeroAgente: '',
    dataNascimento: '',
    sexo: '',
    contacto: '',
    email: '',
    especialidade: '',
    nivelEnsino: '',
    dataAdmissao: ''
});

// Total de professores por nível
const professoresFiltrados = computed(() => {
    const termo = pesquisa.value.toLowerCase();

    return professores.value.filter(professor => {
        const correspondeNivel =
            nivelSelecionado.value === 'Todos' ||
            professor.nivelEnsino === nivelSelecionado.value;

        const correspondePesquisa =
            (professor.nomeCompleto || '').toLowerCase().includes(termo) ||
            (professor.numeroAgente || '').toLowerCase().includes(termo) ||
            (professor.especialidade || '').toLowerCase().includes(termo);

        return correspondeNivel && correspondePesquisa;
    });
});

const totalPrimario = computed(() =>
    professores.value.filter(p => p.nivelEnsino === 'Primário').length
);

const totalICiclo = computed(() =>
    professores.value.filter(p => p.nivelEnsino === 'I Ciclo').length
);

const totalIICiclo = computed(() =>
    professores.value.filter(p => p.nivelEnsino === 'II Ciclo').length
);

// Listar professores
async function listarProfessores() {
    try {
        const resposta = await api.get('/professores');
        professores.value = resposta.data;
    } catch (erro) {
        console.error('Erro ao carregar professores:', erro);
        notificacao.value.notificar(
            'Não foi possível carregar os professores!',
            'erro'
        );
    }
}

onMounted(() => {
    listarProfessores();
});

// Abrir e fechar formulário
function abrirFormulario() {
    mostrarFormulario.value = true;
}

function fecharFormulario() {
    mostrarFormulario.value = false;
}

// Limpar formulário
function limparFormulario() {
    novoProfessor.value = {
        nomeCompleto: '',
        numeroAgente: '',
        dataNascimento: '',
        sexo: '',
        contacto: '',
        email: '',
        especialidade: '',
        nivelEnsino: '',
        dataAdmissao: ''
    };
}

// Registar professor
async function guardarProfessor() {
    if (
        !novoProfessor.value.nomeCompleto ||
        !novoProfessor.value.numeroAgente ||
        !novoProfessor.value.especialidade ||
        !novoProfessor.value.nivelEnsino
    ) {
        notificacao.value.notificar(
            'Preencha todos os campos obrigatórios!',
            'erro'
        );
        return;
    }

    try {
        const resposta = await api.post(
            '/professores',
            novoProfessor.value
        );

        professores.value.push(resposta.data);

        limparFormulario();
        fecharFormulario();

        notificacao.value.notificar(
            'Professor registado com sucesso!',
            'sucesso'
        );

    } catch (erro) {
        console.error('Erro ao registar professor:', erro);

        notificacao.value.notificar(
            'Não foi possível registar. Verifique os dados!',
            'erro'
        );
    }
}

// Ficha individual
function visualizarProfessor(professor) {
    professorSelecionado.value = professor;
    mostrarFicha.value = true;
}

function fecharFicha() {
    mostrarFicha.value = false;
    professorSelecionado.value = null;
}

// Imprimir ficha
function imprimirFicha() {
    window.print();
}

// Editar professor
function editarProfessor(professor) {
    idProfessorEmEdicao.value = professor.id;
    professorEmEdicao.value = { ...professor };
}

function cancelarEdicao() {
    professorEmEdicao.value = null;
    idProfessorEmEdicao.value = null;
}

async function guardarEdicao() {
    try {
        const resposta = await api.put(
            `/professores/${idProfessorEmEdicao.value}`,
            professorEmEdicao.value
        );

        const index = professores.value.findIndex(
            p => p.id === idProfessorEmEdicao.value
        );

        if (index !== -1) {
            professores.value[index] = resposta.data;
        }

        cancelarEdicao();

        notificacao.value.notificar(
            'Dados do professor actualizados com sucesso!',
            'sucesso'
        );

    } catch (erro) {
        console.error('Erro ao actualizar professor:', erro);

        notificacao.value.notificar(
            'Não foi possível actualizar o professor!',
            'erro'
        );
    }
}

// Eliminar professor
function confirmarEliminacao(id) {
    idProfessorEliminar.value = id;
}

function cancelarEliminacao() {
    idProfessorEliminar.value = null;
}

async function eliminarProfessor(id) {
    try {
        await api.delete(`/professores/${id}`);

        professores.value = professores.value.filter(
            p => p.id !== id
        );

        idProfessorEliminar.value = null;

        notificacao.value.notificar(
            'Professor eliminado com sucesso!',
            'sucesso'
        );

    } catch (erro) {
        console.error('Erro ao eliminar professor:', erro);

        notificacao.value.notificar(
            'Não foi possível eliminar o professor!',
            'erro'
        );
    }
}
</script>

<template>
    <section class="pagina-professores">

        <Notificacao ref="notificacao" />

        <!-- FICHA DO PROFESSOR -->
        <div
            v-if="mostrarFicha && professorSelecionado"
            class="modal-fundo"
            @click.self="fecharFicha"
        >
            <div class="modal-ficha">

                <div class="cabecalho-ficha">
                    <div>
                        <h2>Ficha do Professor</h2>
                        <p>Informações completas do docente</p>
                    </div>

                    <button class="btn-fechar" @click="fecharFicha">
                        ×
                    </button>
                </div>

                <div class="perfil-professor">
                    <div class="avatar-professor">
                        {{ professorSelecionado.nomeCompleto.charAt(0).toUpperCase() }}
                    </div>

                    <div>
                        <h3>{{ professorSelecionado.nomeCompleto }}</h3>
                        <span>{{ professorSelecionado.numeroAgente }}</span>
                    </div>
                </div>

                <div class="grupo-ficha">
                    <h4>Dados pessoais</h4>

                    <div class="dados-ficha">
                        <div>
                            <label>Nome completo</label>
                            <strong>{{ professorSelecionado.nomeCompleto }}</strong>
                        </div>

                        <div>
                            <label>Data de nascimento</label>
                            <strong>{{ professorSelecionado.dataNascimento || 'Não informado' }}</strong>
                        </div>

                        <div>
                            <label>Sexo</label>
                            <strong>{{ professorSelecionado.sexo || 'Não informado' }}</strong>
                        </div>

                        <div>
                            <label>Contacto</label>
                            <strong>{{ professorSelecionado.contacto || 'Não informado' }}</strong>
                        </div>

                        <div>
                            <label>Email</label>
                            <strong>{{ professorSelecionado.email || 'Não informado' }}</strong>
                        </div>
                    </div>
                </div>

                <div class="grupo-ficha">
                    <h4>Informações profissionais</h4>

                    <div class="dados-ficha">
                        <div>
                            <label>Número de agente</label>
                            <strong>{{ professorSelecionado.numeroAgente }}</strong>
                        </div>

                        <div>
                            <label>Especialidade</label>
                            <strong>{{ professorSelecionado.especialidade }}</strong>
                        </div>

                        <div>
                            <label>Nível de ensino</label>
                            <strong>{{ professorSelecionado.nivelEnsino }}</strong>
                        </div>

                        <div>
                            <label>Data de admissão</label>
                            <strong>{{ professorSelecionado.dataAdmissao || 'Não informado' }}</strong>
                        </div>
                    </div>
                </div>

                <div class="rodape-ficha">
                    <button class="btn-imprimir" @click="imprimirFicha">
                        🖨 Imprimir ficha
                    </button>

                    <button class="btn-fechar-ficha" @click="fecharFicha">
                        Fechar
                    </button>
                </div>
            </div>
        </div>

        <!-- CABEÇALHO -->
        <div class="cabecalho">
            <div>
                <h2>Gestão de Professores</h2>
                <p>Regista, consulta e gere os professores da escola.</p>
            </div>

            <button class="btn-novo" @click="abrirFormulario">
                + Novo professor
            </button>
        </div>

        <div class="painel">

            <!-- FILTROS POR NÍVEL -->
            <div class="filtros-nivel">

                <button
                    :class="{ ativo: nivelSelecionado === 'Todos' }"
                    @click="nivelSelecionado = 'Todos'"
                >
                    Todos
                    <span>{{ professores.length }}</span>
                </button>

                <button
                    :class="{ ativo: nivelSelecionado === 'Primário' }"
                    @click="nivelSelecionado = 'Primário'"
                >
                    Primário
                    <span>{{ totalPrimario }}</span>
                </button>

                <button
                    :class="{ ativo: nivelSelecionado === 'I Ciclo' }"
                    @click="nivelSelecionado = 'I Ciclo'"
                >
                    I Ciclo
                    <span>{{ totalICiclo }}</span>
                </button>

                <button
                    :class="{ ativo: nivelSelecionado === 'II Ciclo' }"
                    @click="nivelSelecionado = 'II Ciclo'"
                >
                    II Ciclo
                    <span>{{ totalIICiclo }}</span>
                </button>

            </div>

            <!-- PESQUISA -->
            <div class="barra-pesquisa">
                <input
                    v-model="pesquisa"
                    type="text"
                    placeholder="Pesquisar por nome, número de agente ou especialidade..."
                />
            </div>

            <!-- TABELA -->
            <div class="tabela-container">
                <table class="tabela-professores">

                    <thead>
                        <tr>
                            <th>Nº</th>
                            <th>Nome completo</th>
                            <th>Nº Agente</th>
                            <th>Especialidade</th>
                            <th>Nível</th>
                            <th>Contacto</th>
                            <th>Ações</th>
                        </tr>
                    </thead>

                    <tbody>
                        <template
                            v-for="(professor, index) in professoresFiltrados"
                            :key="professor.id"
                        >
                            <tr>
                                <td>{{ index + 1 }}</td>
                                <td>{{ professor.nomeCompleto }}</td>
                                <td>{{ professor.numeroAgente }}</td>
                                <td>{{ professor.especialidade }}</td>
                                <td>
                                    <span class="etiqueta-nivel">
                                        {{ professor.nivelEnsino }}
                                    </span>
                                </td>
                                <td>{{ professor.contacto || '—' }}</td>

                                <td>
                                    <div class="acoes-professor">
                                        <button
                                            class="btn-visualizar"
                                            @click="visualizarProfessor(professor)"
                                        >
                                            👁 Visualizar
                                        </button>

                                        <button
                                            class="btn-editar"
                                            @click="editarProfessor(professor)"
                                        >
                                            ✎ Editar
                                        </button>

                                        <button
                                            class="btn-eliminar"
                                            @click="confirmarEliminacao(professor.id)"
                                        >
                                            🗑
                                        </button>
                                    </div>
                                </td>
                            </tr>

                            <!-- EDIÇÃO -->
                            <tr v-if="idProfessorEmEdicao === professor.id">
                                <td colspan="7">
                                    <form
                                        class="form-edicao"
                                        @submit.prevent="guardarEdicao"
                                    >
                                        <h3>Editar professor</h3>

                                        <div class="form-grid">
                                            <div class="campo">
                                                <label>Nome completo</label>
                                                <input
                                                    v-model="professorEmEdicao.nomeCompleto"
                                                    required
                                                />
                                            </div>

                                            <div class="campo">
                                                <label>Número de agente</label>
                                                <input
                                                    v-model="professorEmEdicao.numeroAgente"
                                                    required
                                                />
                                            </div>

                                            <div class="campo">
                                                <label>Data de nascimento</label>
                                                <input
                                                    type="date"
                                                    v-model="professorEmEdicao.dataNascimento"
                                                />
                                            </div>

                                            <div class="campo">
                                                <label>Sexo</label>
                                                <select v-model="professorEmEdicao.sexo">
                                                    <option value="">Seleccionar</option>
                                                    <option>Masculino</option>
                                                    <option>Feminino</option>
                                                </select>
                                            </div>

                                            <div class="campo">
                                                <label>Contacto</label>
                                                <input v-model="professorEmEdicao.contacto" />
                                            </div>

                                            <div class="campo">
                                                <label>Email</label>
                                                <input
                                                    type="email"
                                                    v-model="professorEmEdicao.email"
                                                />
                                            </div>

                                            <div class="campo">
                                                <label>Especialidade</label>
                                                <input
                                                    v-model="professorEmEdicao.especialidade"
                                                    required
                                                />
                                            </div>

                                            <div class="campo">
                                                <label>Nível de ensino</label>
                                                <select
                                                    v-model="professorEmEdicao.nivelEnsino"
                                                    required
                                                >
                                                    <option value="">Seleccionar</option>
                                                    <option>Primário</option>
                                                    <option>I Ciclo</option>
                                                    <option>II Ciclo</option>
                                                </select>
                                            </div>

                                            <div class="campo">
                                                <label>Data de admissão</label>
                                                <input
                                                    type="date"
                                                    v-model="professorEmEdicao.dataAdmissao"
                                                />
                                            </div>
                                        </div>

                                        <div class="form-acoes">
                                            <button
                                                type="button"
                                                class="btn-cancelar"
                                                @click="cancelarEdicao"
                                            >
                                                Cancelar
                                            </button>

                                            <button type="submit" class="btn-guardar">
                                                Guardar alterações
                                            </button>
                                        </div>
                                    </form>
                                </td>
                            </tr>

                            <!-- CONFIRMAÇÃO DE ELIMINAÇÃO -->
                            <tr v-if="idProfessorEliminar === professor.id">
                                <td colspan="7">
                                    <div class="confirmacao-eliminar">
                                        <div>
                                            <strong>Eliminar este professor?</strong>
                                            <p>Esta acção não poderá ser desfeita.</p>
                                        </div>

                                        <div class="acoes-confirmacao">
                                            <button
                                                class="btn-cancelar"
                                                @click="cancelarEliminacao"
                                            >
                                                Cancelar
                                            </button>

                                            <button
                                                class="btn-eliminar-confirmar"
                                                @click="eliminarProfessor(professor.id)"
                                            >
                                                Sim, eliminar
                                            </button>
                                        </div>
                                    </div>
                                </td>
                            </tr>
                        </template>

                        <tr v-if="professoresFiltrados.length === 0">
                            <td colspan="7" class="vazio">
                                Não foram encontrados professores.
                            </td>
                        </tr>
                    </tbody>
                </table>
            </div>
        </div>

        <!-- MODAL DE REGISTO -->
        <div
            v-if="mostrarFormulario"
            class="modal-fundo"
            @click.self="fecharFormulario"
        >
            <div class="modal">

                <div class="modal-cabecalho">
                    <div>
                        <h2>Novo professor</h2>
                        <p>Preenche os dados do docente.</p>
                    </div>

                    <button
                        type="button"
                        class="btn-fechar"
                        @click="fecharFormulario"
                    >
                        ×
                    </button>
                </div>

                <form @submit.prevent="guardarProfessor">

                    <h3>Dados pessoais</h3>

                    <div class="form-grid">
                        <div class="campo">
                            <label>Nome completo *</label>
                            <input
                                v-model="novoProfessor.nomeCompleto"
                                required
                                placeholder="Nome completo"
                            />
                        </div>

                        <div class="campo">
                            <label>Número de agente *</label>
                            <input
                                v-model="novoProfessor.numeroAgente"
                                required
                                placeholder="Ex.: PROF001"
                            />
                        </div>

                        <div class="campo">
                            <label>Data de nascimento</label>
                            <input
                                type="date"
                                v-model="novoProfessor.dataNascimento"
                            />
                        </div>

                        <div class="campo">
                            <label>Sexo</label>
                            <select v-model="novoProfessor.sexo">
                                <option value="">Seleccionar</option>
                                <option>Masculino</option>
                                <option>Feminino</option>
                            </select>
                        </div>

                        <div class="campo">
                            <label>Contacto</label>
                            <input
                                v-model="novoProfessor.contacto"
                                placeholder="Número de telefone"
                            />
                        </div>

                        <div class="campo">
                            <label>Email</label>
                            <input
                                type="email"
                                v-model="novoProfessor.email"
                                placeholder="email@exemplo.com"
                            />
                        </div>
                    </div>

                    <h3>Informações profissionais</h3>

                    <div class="form-grid">
                        <div class="campo">
                            <label>Especialidade *</label>
                            <input
                                v-model="novoProfessor.especialidade"
                                required
                                placeholder="Ex.: Matemática"
                            />
                        </div>

                        <div class="campo">
                            <label>Nível de ensino *</label>
                            <select
                                v-model="novoProfessor.nivelEnsino"
                                required
                            >
                                <option value="">Seleccionar</option>
                                <option>Primário</option>
                                <option>I Ciclo</option>
                                <option>II Ciclo</option>
                            </select>
                        </div>

                        <div class="campo">
                            <label>Data de admissão</label>
                            <input
                                type="date"
                                v-model="novoProfessor.dataAdmissao"
                            />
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
                            Guardar professor
                        </button>
                    </div>

                </form>
            </div>
        </div>

    </section>
</template>

<style scoped>
.pagina-professores {
    padding: 30px;
    color: #334155;
}

.cabecalho {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 15px;
    margin-bottom: 25px;
}

.cabecalho h2 {
    color: #193e53;
    font-size: 23px;
    margin-bottom: 7px;
}

.cabecalho p {
    color: #8995a5;
    font-size: 13px;
}

.btn-novo {
    background: #193e53;
    color: white;
    border: none;
    padding: 12px 18px;
    border-radius: 8px;
    cursor: pointer;
    font-weight: 600;
}

.btn-novo:hover {
    background: #26566f;
}

.painel {
    background: white;
    padding: 22px;
    border-radius: 12px;
    box-shadow: 0 3px 15px #193e530d;
}

.filtros-nivel {
    display: flex;
    gap: 12px;
    flex-wrap: wrap;
    margin-bottom: 22px;
}

.filtros-nivel button {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 11px 16px;
    border: 1px solid #e2e8f0;
    background: white;
    color: #64748b;
    border-radius: 8px;
    cursor: pointer;
    font-size: 13px;
    font-weight: 600;
}

.filtros-nivel button.ativo {
    background: #193e53;
    color: white;
    border-color: #193e53;
}

.filtros-nivel button span {
    background: #f1f5f9;
    color: #193e53;
    padding: 3px 8px;
    border-radius: 20px;
    font-size: 11px;
}

.barra-pesquisa {
    margin-bottom: 20px;
}

.barra-pesquisa input {
    width: 100%;
    padding: 13px 16px;
    border: 1px solid #e2e8f0;
    border-radius: 8px;
    outline: none;
    font-size: 13px;
}

.barra-pesquisa input:focus,
.campo input:focus,
.campo select:focus {
    border-color: #70cfc3;
    box-shadow: 0 0 0 3px #70cfc322;
}

.tabela-container {
    width: 100%;
    max-height: 480px;
    overflow: auto;
    border: 1px solid #e5eaf0;
    border-radius: 12px;
}

.tabela-professores {
    width: 100%;
    border-collapse: separate;
    border-spacing: 0;
    min-width: 850px;
}

.tabela-professores thead {
    position: sticky;
    top: 0;
    z-index: 5;
}

.tabela-professores th {
    background: #193e53;
    color: white;
    padding: 16px;
    text-align: left;
    white-space: nowrap;
    font-size: 12px;
}

.tabela-professores td {
    padding: 14px 16px;
    border-bottom: 1px solid #edf0f4;
    background: white;
    font-size: 13px;
}

.tabela-professores tbody tr:hover td {
    background: #f1f8f8;
}

.etiqueta-nivel {
    background: #e8f7f5;
    color: #16877d;
    padding: 6px 10px;
    border-radius: 20px;
    font-size: 11px;
    font-weight: 600;
    white-space: nowrap;
}

.acoes-professor {
    display: flex;
    align-items: center;
    gap: 7px;
    white-space: nowrap;
}

.acoes-professor button {
    border: none;
    padding: 8px 10px;
    border-radius: 6px;
    cursor: pointer;
    font-size: 11px;
}

.btn-visualizar {
    background: #e8f7f5;
    color: #16877d;
}

.btn-editar {
    background: #eaf2ff;
    color: #2563eb;
}

.btn-eliminar {
    background: #fff0f0;
    color: #dc4444;
}

.vazio {
    text-align: center;
    color: #8995a5;
    padding: 35px !important;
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
    max-width: 750px;
    max-height: 90vh;
    overflow-y: auto;
    border-radius: 15px;
    padding: 28px;
    box-shadow: 0 15px 50px #0002;
}

.modal-cabecalho,
.cabecalho-ficha {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding-bottom: 18px;
    margin-bottom: 22px;
    border-bottom: 1px solid #e5e7eb;
}

.modal-cabecalho h2,
.cabecalho-ficha h2 {
    color: #193e53;
    font-size: 21px;
}

.modal-cabecalho p,
.cabecalho-ficha p {
    color: #94a3b8;
    font-size: 13px;
    margin-top: 5px;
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

.modal form h3,
.form-edicao h3 {
    color: #193e53;
    font-size: 14px;
    margin: 22px 0 15px;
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
    font-size: 12px;
    font-weight: 600;
}

.campo input,
.campo select {
    width: 100%;
    padding: 11px 12px;
    border: 1px solid #dce3ec;
    border-radius: 7px;
    outline: none;
    font-size: 13px;
    background: white;
}

.form-acoes {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
    margin-top: 25px;
}

.btn-cancelar {
    background: #f1f5f9;
    color: #64748b;
    border: none;
    padding: 11px 17px;
    border-radius: 7px;
    cursor: pointer;
}

.btn-guardar {
    background: #193e53;
    color: white;
    border: none;
    padding: 11px 18px;
    border-radius: 7px;
    cursor: pointer;
}

.btn-guardar:hover {
    background: #26566f;
}

/* EDIÇÃO E ELIMINAÇÃO */
.form-edicao {
    padding: 20px;
    background: #f8fafc;
    border-radius: 10px;
}

.confirmacao-eliminar {
    background: #fff7f7;
    border: 1px solid #ffdada;
    border-radius: 9px;
    padding: 18px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 15px;
}

.confirmacao-eliminar strong {
    color: #b42318;
}

.confirmacao-eliminar p {
    font-size: 12px;
    color: #8995a5;
    margin-top: 5px;
}

.acoes-confirmacao {
    display: flex;
    gap: 10px;
}

.btn-eliminar-confirmar {
    background: #dc4444;
    color: white;
    border: none;
    padding: 10px 14px;
    border-radius: 6px;
    cursor: pointer;
}

/* FICHA DO PROFESSOR */
.modal-ficha {
    background: white;
    width: 90%;
    max-width: 750px;
    max-height: 90vh;
    overflow-y: auto;
    border-radius: 16px;
    padding: 28px;
    box-shadow: 0 15px 50px #0002;
}

.perfil-professor {
    display: flex;
    align-items: center;
    gap: 15px;
    padding: 10px 0 25px;
}

.avatar-professor {
    width: 60px;
    height: 60px;
    border-radius: 15px;
    background: #193e53;
    color: white;
    display: flex;
    justify-content: center;
    align-items: center;
    font-size: 25px;
    font-weight: bold;
}

.perfil-professor h3 {
    color: #193e53;
    font-size: 18px;
}

.perfil-professor span {
    color: #70a69e;
    font-size: 13px;
}

.grupo-ficha {
    margin-bottom: 25px;
}

.grupo-ficha h4 {
    color: #193e53;
    font-size: 14px;
    padding-bottom: 12px;
    border-bottom: 1px solid #e5e7eb;
    margin-bottom: 15px;
}

.dados-ficha {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 18px;
}

.dados-ficha div {
    display: flex;
    flex-direction: column;
    gap: 6px;
}

.dados-ficha label {
    color: #94a3b8;
    font-size: 12px;
}

.dados-ficha strong {
    color: #334155;
    font-size: 13px;
    font-weight: 600;
}

.rodape-ficha {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
    border-top: 1px solid #e5e7eb;
    padding-top: 18px;
}

.btn-imprimir {
    background: #70cfc3;
    color: #193e53;
    border: none;
    padding: 11px 20px;
    border-radius: 8px;
    cursor: pointer;
    font-weight: 600;
}

.btn-fechar-ficha {
    background: #193e53;
    color: white;
    border: none;
    padding: 11px 20px;
    border-radius: 8px;
    cursor: pointer;
}

@media (max-width: 650px) {
    .pagina-professores {
        padding: 15px;
    }

    .cabecalho {
        align-items: flex-start;
        flex-direction: column;
    }

    .form-grid,
    .dados-ficha {
        grid-template-columns: 1fr;
    }

    .confirmacao-eliminar {
        align-items: flex-start;
        flex-direction: column;
    }

    .modal {
        padding: 18px;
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
