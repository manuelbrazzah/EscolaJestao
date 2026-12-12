
<script setup>
import { ref, computed, onMounted } from 'vue';
import api from '../services/api';
import Notificacao from '../components/Notificacao.vue';
import { Layers, BookOpen, ChevronRight } from 'lucide-vue-next'

// ========================================
// NIVEIS E CLASSES OFICIAIS
// ========================================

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

// ========================================
// ESTADOS
// ========================================

const alunos = ref([]);
const pesquisa = ref('');

const mostrarFormulario = ref(false);
const mostrarFicha = ref(false);

const alunoSelecionado = ref(null);
const alunoEmEdicao = ref(null);

const idAlunoEmEdicao = ref(null);
const idAlunoEliminar = ref(null);

const notificacao = ref(null);

// Filtros
const nivelSelecionado = ref('Todos');
const classeSelecionada = ref('Todas');
const turmaSelecionada = ref('Todas');

// ========================================
// NOVO ALUNO
// ========================================

const novoAluno = ref({
    nomeCompleto: '',
    numeroProcesso: '',
    dataNascimento: '',
    sexo: '',
    contacto: '',
    nomeEncarregado: '',
    contactoEncarregado: '',
    nivelEnsino: '',
    classe: '',
    turma: ''
});

// ========================================
// CLASSES DISPONIVEIS NOS FORMULARIOS
// ========================================

const classesNovoAluno = computed(() => {
    return classesPorNivel[novoAluno.value.nivelEnsino] || [];
});

const classesAlunoEdicao = computed(() => {
    if (!alunoEmEdicao.value) return [];

    return classesPorNivel[alunoEmEdicao.value.nivelEnsino] || [];
});

// ========================================
// ALTERAR NIVEL DE ENSINO
// ========================================

function alterarNivelNovoAluno() {
    novoAluno.value.classe = '';
}

function alterarNivelEdicao() {
    if (alunoEmEdicao.value) {
        alunoEmEdicao.value.classe = '';
    }
}

// ========================================
// ALUNOS DO NIVEL SELECIONADO
// ========================================

const alunosDoNivel = computed(() => {
    return alunos.value.filter(aluno =>
        nivelSelecionado.value === 'Todos' ||
        aluno.nivelEnsino === nivelSelecionado.value
    );
});

// ========================================
// CLASSES DISPONIVEIS NOS FILTROS
// ========================================

const classesDisponiveis = computed(() => {
    const classes = [...new Set(
        alunosDoNivel.value
            .map(aluno => aluno.classe)
            .filter(Boolean)
    )];

    return classes.sort((a, b) =>
        a.localeCompare(b, 'pt', { numeric: true })
    );
});

// ========================================
// TURMAS DISPONIVEIS
// ========================================

const turmasDisponiveis = computed(() => {
    const alunosDaClasse = alunosDoNivel.value.filter(aluno =>
        classeSelecionada.value === 'Todas' ||
        aluno.classe === classeSelecionada.value
    );

    return [...new Set(
        alunosDaClasse
            .map(aluno => aluno.turma)
            .filter(Boolean)
    )].sort();
});

// ========================================
// ALUNOS FILTRADOS
// ========================================

const alunosFiltrados = computed(() => {
    return alunos.value.filter(aluno => {

        const correspondeNivel =
            nivelSelecionado.value === 'Todos' ||
            aluno.nivelEnsino === nivelSelecionado.value;

        const correspondeClasse =
            classeSelecionada.value === 'Todas' ||
            aluno.classe === classeSelecionada.value;

        const correspondeTurma =
            turmaSelecionada.value === 'Todas' ||
            aluno.turma === turmaSelecionada.value;

        const termo = pesquisa.value.toLowerCase();

        const correspondePesquisa =
            (aluno.nomeCompleto || '').toLowerCase().includes(termo) ||
            (aluno.numeroProcesso || '').toLowerCase().includes(termo);

        return correspondeNivel &&
            correspondeClasse &&
            correspondeTurma &&
            correspondePesquisa;
    });
});

// ========================================
// SELECIONAR CLASSE
// ========================================

function selecionarClasse(classe) {
    classeSelecionada.value = classe;
    turmaSelecionada.value = 'Todas';
}


function selecionarNivel(nivel) {
    nivelSelecionado.value = nivel;
    classeSelecionada.value = 'Todas';
    turmaSelecionada.value = 'Todas';
}

// ========================================
// LISTAR ALUNOS
// ========================================

async function listarAlunos() {
    try {
        const resposta = await api.get('/alunos');
        alunos.value = resposta.data;
    } catch (error) {
        console.error('Erro ao listar alunos:', error);
        notificacao.value?.notificar(
            'Não foi possível carregar os alunos.',
            'erro'
        );
    }
}

// ========================================
// ABRIR FORMULARIO
// ========================================

function abrirFormulario() {
    novoAluno.value = {
        nomeCompleto: '',
        numeroProcesso: '',
        dataNascimento: '',
        sexo: '',
        contacto: '',
        nomeEncarregado: '',
        contactoEncarregado: '',
        nivelEnsino: '',
        classe: '',
        turma: ''
    };

    mostrarFormulario.value = true;
}

// ========================================
// FECHAR FORMULARIO
// ========================================

function fecharFormulario() {
    mostrarFormulario.value = false;
}

// ========================================
// GUARDAR ALUNO
// ========================================

async function guardarAluno() {
    try {
        const dadosAluno = {
            ...novoAluno.value,
            anoLectivo: 2026
        };

        await api.post('/alunos', dadosAluno);

        await listarAlunos();

        notificacao.value?.notificar(
            'Aluno registado com sucesso!',
            'sucesso'
        );

        novoAluno.value = {
            nomeCompleto: '',
            numeroProcesso: '',
            dataNascimento: '',
            sexo: '',
            contacto: '',
            nomeEncarregado: '',
            contactoEncarregado: '',
            nivelEnsino: '',
            classe: '',
            turma: ''
        };

    } catch (error) {
        console.error('Erro ao guardar aluno:', error);

        const mensagem = error.response?.data?.message ||
            'Não foi possível registar o aluno.';

        notificacao.value?.notificar(mensagem, 'erro');
    }
}

// ========================================
// EDITAR ALUNO
// ========================================

function editarAluno(aluno) {
    alunoEmEdicao.value = { ...aluno };
    idAlunoEmEdicao.value = aluno.id;
    idAlunoEliminar.value = null;
}

// ========================================
// GUARDAR EDICAO
// ========================================

async function guardarEdicao() {
    try {
        await api.put(
            `/alunos/${idAlunoEmEdicao.value}`,
            alunoEmEdicao.value
        );

        await listarAlunos();

        cancelarEdicao();

        notificacao.value?.notificar(
            'Dados do aluno actualizados com sucesso!',
            'sucesso'
        );

    } catch (error) {
        console.error('Erro ao actualizar aluno:', error);

        const mensagem = error.response?.data?.message ||
            'Não foi possível actualizar o aluno.';

        notificacao.value?.notificar(mensagem, 'erro');
    }
}

// ========================================
// CANCELAR EDICAO
// ========================================

function cancelarEdicao() {
    alunoEmEdicao.value = null;
    idAlunoEmEdicao.value = null;
}

// ========================================
// CONFIRMAR ELIMINACAO
// ========================================

function confirmarEliminacao(id) {
    idAlunoEliminar.value = id;
    idAlunoEmEdicao.value = null;
}

// ========================================
// CANCELAR ELIMINACAO
// ========================================

function cancelarEliminacao() {
    idAlunoEliminar.value = null;
}

// ========================================
// ELIMINAR ALUNO
// ========================================

async function eliminarAluno(id) {
    try {
        await api.delete(`/alunos/${id}`);

        await listarAlunos();

        cancelarEliminacao();

        notificacao.value?.notificar(
            'Aluno eliminado com sucesso!',
            'sucesso'
        );

    } catch (error) {
        console.error('Erro ao eliminar aluno:', error);

        notificacao.value?.notificar(
            'Não foi possível eliminar o aluno.',
            'erro'
        );
    }
}

// ========================================
// VISUALIZAR FICHA DO ALUNO
// ========================================

function visualizarAluno(aluno) {
    alunoSelecionado.value = { ...aluno };
    mostrarFicha.value = true;
}

// ========================================
// FECHAR FICHA
// ========================================

function fecharFicha() {
    mostrarFicha.value = false;
    alunoSelecionado.value = null;
}

// ========================================
// IMPRIMIR FICHA
// ========================================

function imprimirFicha() {
    window.print();
}

// ========================================
// CARREGAR DADOS AO ABRIR A PAGINA
// ========================================

onMounted(() => {
    listarAlunos();
});
</script>

<template>
    <!-- FICHA INDIVIDUAL DO ALUNO -->
    <div
        v-if="mostrarFicha && alunoSelecionado"
        class="modal-fundo"
        @click.self="fecharFicha"
    >
        <div class="modal-ficha">
            <div class="cabecalho-ficha">
                <div>
                    <h2>Ficha do Aluno</h2>
                    <p>Informações completas do estudante</p>
                </div>

                <button class="btn-fechar" @click="fecharFicha">×</button>
            </div>

            <div class="perfil-aluno">
                <div class="avatar-aluno">
                    {{ alunoSelecionado.nomeCompleto.charAt(0).toUpperCase() }}
                </div>

                <div>
                    <h3>{{ alunoSelecionado.nomeCompleto }}</h3>
                    <span>{{ alunoSelecionado.numeroProcesso }}</span>
                </div>
            </div>

            <div class="conteudo-ficha">
                <div class="grupo-ficha">
                    <h4>Dados pessoais</h4>

                    <div class="dados-ficha">
                        <div>
                            <label>Nome completo</label>
                            <strong>{{ alunoSelecionado.nomeCompleto }}</strong>
                        </div>

                        <div>
                            <label>Data de nascimento</label>
                            <strong>{{ alunoSelecionado.dataNascimento || 'Não informado' }}</strong>
                        </div>

                        <div>
                            <label>Sexo</label>
                            <strong>{{ alunoSelecionado.sexo || 'Não informado' }}</strong>
                        </div>

                        <div>
                            <label>Contacto</label>
                            <strong>{{ alunoSelecionado.contacto || 'Não informado' }}</strong>
                        </div>
                    </div>
                </div>

                <div class="grupo-ficha">
                    <h4>Informações escolares</h4>

                    <div class="dados-ficha">
                        <div>
                            <label>Número de processo</label>
                            <strong>{{ alunoSelecionado.numeroProcesso }}</strong>
                        </div>

                        <div>
                            <label>Nível de ensino</label>
                            <strong>{{ alunoSelecionado.nivelEnsino }}</strong>
                        </div>

                        <div>
                            <label>Classe</label>
                            <strong>{{ alunoSelecionado.classe }}</strong>
                        </div>

                        <div>
                            <label>Turma</label>
                            <strong>{{ alunoSelecionado.turma }}</strong>
                        </div>

                        <div>
                            <label>Ano lectivo</label>
                            <strong>{{ alunoSelecionado.anoLectivo || 'Não informado' }}</strong>
                        </div>
                    </div>
                </div>

                <div class="grupo-ficha">
                    <h4>Dados do encarregado de educação</h4>

                    <div class="dados-ficha">
                        <div>
                            <label>Nome do encarregado</label>
                            <strong>{{ alunoSelecionado.nomeEncarregado || 'Não informado' }}</strong>
                        </div>

                        <div>
                            <label>Contacto do encarregado</label>
                            <strong>{{ alunoSelecionado.contactoEncarregado || 'Não informado' }}</strong>
                        </div>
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

    <section class="pagina">
        <Notificacao ref="notificacao" />

        <div class="cabecalho">
            <div>
                <h2>Gestão de Alunos</h2>
                <p>Regista, consulta e gere os alunos da escola.</p>
            </div>

            <button class="btn-novo" @click="abrirFormulario">
                + Novo aluno
            </button>
        </div>

        <div class="painel">
            <!-- FILTROS POR NIVEL -->
            <div class="filtros-nivel">
                <button
                    :class="{ ativo: nivelSelecionado === 'Todos' }"
                    @click="selecionarNivel('Todos')"
                >
                    Todos os alunos
                    <span>{{ alunos.length }}</span>
                </button>

                <button
                    :class="{ ativo: nivelSelecionado === 'Primário' }"
                    @click="selecionarNivel('Primário')"
                >
                    Primário
                    <span>
                        {{ alunos.filter(a => a.nivelEnsino === 'Primário').length }}
                    </span>
                </button>

                <button
                    :class="{ ativo: nivelSelecionado === 'I Ciclo' }"
                    @click="selecionarNivel('I Ciclo')"
                >
                    I Ciclo
                    <span>
                        {{ alunos.filter(a => a.nivelEnsino === 'I Ciclo').length }}
                    </span>
                </button>

                <button
                    :class="{ ativo: nivelSelecionado === 'II Ciclo' }"
                    @click="selecionarNivel('II Ciclo')"
                >
                    II Ciclo
                    <span>
                        {{ alunos.filter(a => a.nivelEnsino === 'II Ciclo').length }}
                    </span>
                </button>
            </div>

            <!-- ORGANIZACAO POR CLASSES -->
            <div
                v-if="nivelSelecionado !== 'Todos'"
                class="area-classes"
            >
                <div class="titulo-organizacao">
                    <div>
                        <h3>Classes do {{ nivelSelecionado }}</h3>
                        <p>Seleciona uma classe para consultar os respetivos alunos.</p>
                    </div>

                    <span class="total-classes">
                        {{ classesDisponiveis.length }} classes
                    </span>
                </div>

                <div class="cartoes-classes">
                    <button
                        class="cartao-classe cartao-todas"
                        :class="{ selecionado: classeSelecionada === 'Todas' }"
                        @click="selecionarClasse('Todas')"
                    >
                        <div class="icone-classe">
                          <Layers :size="22" />
                        </div>

                        <div class="info-classe">
                            <strong>Todas as classes</strong>
                            <span>{{ alunosDoNivel.length }} alunos</span>
                        </div>
                    </button>

                    <button
                        v-for="classe in classesDisponiveis"
                        :key="classe"
                        class="cartao-classe"
                        :class="{ selecionado: classeSelecionada === classe }"
                        @click="selecionarClasse(classe)"
                    >
                        <div class="icone-classe">
                            <BookOpen :size="22" />
                        </div>

                        <div class="info-classe">
                            <strong>{{ classe }}</strong>
                            <span>
                                {{ alunosDoNivel.filter(a => a.classe === classe).length }}
                                alunos
                            </span>
                        </div>

                       <ChevronRight :size="18" class="seta-classe" />
                    </button>
                </div>

                <!-- TURMAS -->
                <div
                    v-if="classeSelecionada !== 'Todas' && turmasDisponiveis.length"
                    class="area-turmas"
                >
                    <div class="titulo-turmas">
                        <h4>Turmas da {{ classeSelecionada }}</h4>
                        <span>Escolhe uma turma</span>
                    </div>

                    <div class="botoes-turmas">
                        <button
                            :class="{ ativo: turmaSelecionada === 'Todas' }"
                            @click="turmaSelecionada = 'Todas'"
                        >
                            Todas
                        </button>

                        <button
                            v-for="turma in turmasDisponiveis"
                            :key="turma"
                            :class="{ ativo: turmaSelecionada === turma }"
                            @click="turmaSelecionada = turma"
                        >
                            Turma {{ turma }}
                        </button>
                    </div>
                </div>
            </div>

            <!-- PESQUISA -->
            <div class="barra-pesquisa">
                <input
                    v-model="pesquisa"
                    type="text"
                    placeholder="Pesquisar por nome ou número de processo..."
                />
            </div>

            <!-- TABELA -->
            <div class="tabela-container">
                <table class="tabela-alunos">
                    <thead>
                        <tr>
                            <th>Nº</th>
                            <th>Nome completo</th>
                            <th>Nº Processo</th>
                            <th>Nível</th>
                            <th>Classe</th>
                            <th>Turma</th>
                            <th>Ações</th>
                        </tr>
                    </thead>

                    <tbody>
                        <template
                            v-for="(aluno, index) in alunosFiltrados"
                            :key="aluno.id"
                        >
                            <!-- LINHA DO ALUNO -->
                            <tr>
                                <td>{{ index + 1 }}</td>
                                <td>{{ aluno.nomeCompleto }}</td>
                                <td>{{ aluno.numeroProcesso }}</td>
                                <td>{{ aluno.nivelEnsino }}</td>
                                <td>{{ aluno.classe }}</td>
                                <td>{{ aluno.turma }}</td>

                                <td>
                                    <div class="acoes-aluno">
                                        <button
                                            class="btn-visualizar"
                                            @click="visualizarAluno(aluno)"
                                        >
                                            <span>👁</span>
                                            Visualizar
                                        </button>

                                        <button
                                            class="btn-editar"
                                            @click="editarAluno(aluno)"
                                        >
                                            ✎ Editar
                                        </button>

                                        <button
                                            class="btn-eliminar"
                                            @click="confirmarEliminacao(aluno.id)"
                                        >
                                            🗑 Eliminar
                                        </button>
                                    </div>
                                </td>
                            </tr>

                            <!-- AREA DE EDICAO -->
                            <tr v-if="idAlunoEmEdicao === aluno.id">
                                <td colspan="7">
                                    <div class="area-edicao">
                                        <div class="edicao-cabecalho">
                                            <div>
                                                <h3>Editar aluno</h3>
                                                <p>Altera os dados do aluno abaixo.</p>
                                            </div>

                                            <span class="estado-edicao">
                                                A editar
                                            </span>
                                        </div>

                                        <form @submit.prevent="guardarEdicao">
                                            <div class="form-grid">
                                                <div class="campo">
                                                    <label>Nome completo</label>
                                                    <input
                                                        v-model="alunoEmEdicao.nomeCompleto"
                                                        required
                                                    />
                                                </div>

                                                <div class="campo">
                                                    <label>Número de processo</label>
                                                    <input
                                                        v-model="alunoEmEdicao.numeroProcesso"
                                                        required
                                                    />
                                                </div>

                                                <div class="campo">
                                                    <label>Data de nascimento</label>
                                                    <input
                                                        v-model="alunoEmEdicao.dataNascimento"
                                                        type="date"
                                                    />
                                                </div>

                                                <div class="campo">
                                                    <label>Sexo</label>
                                                    <select v-model="alunoEmEdicao.sexo">
                                                        <option value="">Seleccionar</option>
                                                        <option>Masculino</option>
                                                        <option>Feminino</option>
                                                    </select>
                                                </div>

                                                <div class="campo">
                                                    <label>Contacto</label>
                                                    <input v-model="alunoEmEdicao.contacto" />
                                                </div>

                                                <div class="campo">
                                                    <label>Nome do encarregado</label>
                                                    <input
                                                        v-model="alunoEmEdicao.nomeEncarregado"
                                                    />
                                                </div>

                                                <div class="campo">
                                                    <label>Contacto do encarregado</label>
                                                    <input
                                                        v-model="alunoEmEdicao.contactoEncarregado"
                                                    />
                                                </div>

                                                <div class="campo">
                                                    <label>Nível de ensino</label>
                                                    <select
                                                        v-model="alunoEmEdicao.nivelEnsino"
                                                        @change="alterarNivelEdicao"
                                                        required
                                                    >
                                                        <option value="">Seleccionar</option>
                                                        <option>Primário</option>
                                                        <option>I Ciclo</option>
                                                        <option>II Ciclo</option>
                                                    </select>
                                                </div>

                                                <div class="campo">
                                                    <label>Classe</label>
                                                    <select
                                                        v-model="alunoEmEdicao.classe"
                                                        required
                                                        :disabled="!alunoEmEdicao.nivelEnsino"
                                                    >
                                                        <option value="">Seleccionar classe</option>

                                                        <option
                                                            v-for="classe in classesAlunoEdicao"
                                                            :key="classe"
                                                            :value="classe"
                                                        >
                                                            {{ classe }}
                                                        </option>
                                                    </select>
                                                </div>

                                                <div class="campo">
                                                    <label>Turma</label>
                                                    <input
                                                        v-model="alunoEmEdicao.turma"
                                                        required
                                                    />
                                                </div>
                                            </div>

                                            <div class="acoes-edicao">
                                                <button
                                                    type="button"
                                                    class="btn-cancelar"
                                                    @click="cancelarEdicao"
                                                >
                                                    Cancelar
                                                </button>

                                                <button
                                                    type="submit"
                                                    class="btn-atualizar"
                                                >
                                                    Guardar alterações
                                                </button>
                                            </div>
                                        </form>
                                    </div>
                                </td>
                            </tr>

                            <!-- CONFIRMACAO DE ELIMINACAO -->
                            <tr v-if="idAlunoEliminar === aluno.id">
                                <td colspan="7">
                                    <div class="confirmacao-eliminar">
                                        <div>
                                            <strong>Eliminar este aluno?</strong>
                                            <p>Esta ação não poderá ser desfeita.</p>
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
                                                @click="eliminarAluno(aluno.id)"
                                            >
                                                Sim, eliminar
                                            </button>
                                        </div>
                                    </div>
                                </td>
                            </tr>
                        </template>

                        <tr v-if="alunosFiltrados.length === 0">
                            <td colspan="7" class="vazio">
                                Ainda não existem alunos registados.
                            </td>
                        </tr>
                    </tbody>
                </table>
            </div>
        </div>

        <!-- MODAL DE CADASTRO -->
        <div v-if="mostrarFormulario" class="modal-fundo">
            <div class="modal">
                <div class="modal-cabecalho">
                    <div>
                        <h2>Novo aluno</h2>
                        <p>Preenche os dados do aluno.</p>
                    </div>

                    <button
                        type="button"
                        class="btn-fechar"
                        @click="fecharFormulario"
                    >
                        ×
                    </button>
                </div>

                <form @submit.prevent="guardarAluno">
                    <h3>Dados pessoais</h3>

                    <div class="form-grid">
                        <div class="campo">
                            <label>Nome completo</label>
                            <input
                                v-model="novoAluno.nomeCompleto"
                                required
                            />
                        </div>

                        <div class="campo">
                            <label>Número de processo</label>
                            <input
                                v-model="novoAluno.numeroProcesso"
                                required
                            />
                        </div>

                        <div class="campo">
                            <label>Data de nascimento</label>
                            <input
                                v-model="novoAluno.dataNascimento"
                                type="date"
                            />
                        </div>

                        <div class="campo">
                            <label>Sexo</label>
                            <select v-model="novoAluno.sexo">
                                <option value="">Seleccionar</option>
                                <option>Masculino</option>
                                <option>Feminino</option>
                            </select>
                        </div>

                        <div class="campo">
                            <label>Contacto</label>
                            <input v-model="novoAluno.contacto" />
                        </div>
                    </div>

                    <h3>Dados do encarregado</h3>

                    <div class="form-grid">
                        <div class="campo">
                            <label>Nome do encarregado</label>
                            <input v-model="novoAluno.nomeEncarregado" />
                        </div>

                        <div class="campo">
                            <label>Contacto do encarregado</label>
                            <input v-model="novoAluno.contactoEncarregado" />
                        </div>
                    </div>

                    <h3>Dados escolares</h3>

                    <div class="form-grid">
                        <div class="campo">
                            <label>Nível de ensino</label>
                            <select
                                v-model="novoAluno.nivelEnsino"
                                @change="alterarNivelNovoAluno"
                                required
                            >
                                <option value="">Seleccionar</option>
                                <option>Primário</option>
                                <option>I Ciclo</option>
                                <option>II Ciclo</option>
                            </select>
                        </div>

                        <div class="campo">
                            <label>Classe</label>
                            <select
                                v-model="novoAluno.classe"
                                required
                                :disabled="!novoAluno.nivelEnsino"
                            >
                                <option value="">Seleccionar classe</option>

                                <option
                                    v-for="classe in classesNovoAluno"
                                    :key="classe"
                                    :value="classe"
                                >
                                    {{ classe }}
                                </option>
                            </select>
                        </div>

                        <div class="campo">
                            <label>Turma</label>
                            <input
                                v-model="novoAluno.turma"
                                placeholder="Ex.: A"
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
                            Guardar aluno
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </section>
</template>

<style scoped>
.pagina {
    padding: 30px;
}

.cabecalho {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 25px;
}

.cabecalho h2 {
    margin-bottom: 8px;
}

.cabecalho p,
.modal-cabecalho p {
    color: #8995a5;
    font-size: 13px;
}

.btn-novo,
.btn-guardar {
    background: #2563eb;
    color: white;
    border: none;
    padding: 12px 18px;
    border-radius: 7px;
    cursor: pointer;
}

.btn-novo:hover,
.btn-guardar:hover {
    background: #1d4ed8;
}

.painel {
    background: white;
    padding: 22px;
    border-radius: 10px;
    box-shadow: 0 2px 10px #00000008;
}

.barra-pesquisa {
    margin-bottom: 20px;
}

.barra-pesquisa input {
    width: 100%;
    max-width: 450px;
    padding: 12px;
    border: 1px solid #dce3ec;
    border-radius: 7px;
}

.tabela-container {
    overflow-x: auto;
}

table {
    width: 100%;
    border-collapse: collapse;
    min-width: 700px;
}

th,
td {
    padding: 15px;
    text-align: left;
    border-bottom: 1px solid #edf0f5;
    font-size: 13px;
}

th {
    color: #64748b;
    background: #f8fafc;
}

.vazio {
    text-align: center;
    color: #8995a5;
    padding: 35px;
}

/* Modal */
.modal-fundo {
    position: fixed;
    inset: 0;
    background: rgba(0, 0, 0, 0.55);
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 20px;
    z-index: 9999;
}

.modal {
    background: white;
    width: 100%;
    max-width: 800px;
    max-height: 90vh;
    overflow-y: auto;
    border-radius: 12px;
    padding: 25px;
}

.modal-cabecalho {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 25px;
}

.modal-cabecalho h2 {
    margin-bottom: 6px;
}

.btn-fechar {
    border: none;
    background: transparent;
    font-size: 28px;
    cursor: pointer;
}

.modal h3 {
    font-size: 15px;
    margin: 22px 0 15px;
    color: #2563eb;
}

.form-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 18px;
}

.campo {
    display: flex;
    flex-direction: column;
    gap: 7px;
}

.campo label {
    font-size: 13px;
    font-weight: bold;
    color: #475569;
}

.campo input,
.campo select {
    width: 100%;
    padding: 11px;
    border: 1px solid #dce3ec;
    border-radius: 6px;
    outline: none;
}

.campo input:focus,
.campo select:focus {
    border-color: #2563eb;
}

.form-acoes {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
    margin-top: 30px;
}

.btn-cancelar {
    background: #e8edf5;
    color: #475569;
    border: none;
    padding: 12px 18px;
    border-radius: 7px;
    cursor: pointer;
}

@media (max-width: 650px) {
    .pagina {
        padding: 15px;
    }

    .cabecalho {
        align-items: flex-start;
        flex-direction: column;
        gap: 15px;
    }

    .form-grid {
        grid-template-columns: 1fr;
    }
}


/* Ações da tabela */

.acoes-aluno {
    display: flex;
    gap: 8px;
}

.btn-editar,
.btn-eliminar {
    border: none;
    padding: 8px 10px;
    border-radius: 6px;
    cursor: pointer;
    font-size: 12px;
    font-weight: 600;
}

.btn-editar {
    background: #eaf2ff;
    color: #2563eb;
}

.btn-editar:hover {
    background: #d8e7ff;
}

.btn-eliminar {
    background: #fff0f0;
    color: #dc4444;
}

.btn-eliminar:hover {
    background: #ffe0e0;
}

/* Área de edição */

.area-edicao {
    background: #f8fafc;
    border: 1px solid #dce3ec;
    border-radius: 10px;
    padding: 22px;
}

.edicao-cabecalho {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
}

.edicao-cabecalho h3 {
    margin: 0 0 5px;
    color: #193e53;
}

.edicao-cabecalho p {
    color: #8995a5;
    font-size: 13px;
}

.estado-edicao {
    background: #eaf2ff;
    color: #2563eb;
    padding: 7px 12px;
    border-radius: 20px;
    font-size: 12px;
    font-weight: bold;
}

.acoes-edicao {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
    margin-top: 25px;
}

.btn-atualizar {
    background: #2563eb;
    color: white;
    border: none;
    padding: 12px 18px;
    border-radius: 7px;
    cursor: pointer;
}

.btn-atualizar:hover {
    background: #1d4ed8;
}

/* Confirmação de eliminação */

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

.btn-eliminar-confirmar:hover {
    background: #b91c1c;
}

@media (max-width: 650px) {
    .acoes-aluno {
        flex-direction: column;
    }

    .confirmacao-eliminar {
        align-items: flex-start;
        flex-direction: column;
    }
}

/* Filtros por nível */

.filtros-nivel {
    display: flex;
    align-items: center;
    gap: 12px;
    flex-wrap: wrap;
    margin-bottom: 25px;
}

.filtros-nivel button {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 11px 16px;
    border: 1px solid #e2e8f0;
    background: #ffffff;
    color: #64748b;
    border-radius: 8px;
    cursor: pointer;
    font-size: 13px;
    font-weight: 600;
    transition: 0.2s;
}

.filtros-nivel button:hover {
    border-color: #2563eb;
    color: #2563eb;
}

.filtros-nivel button.ativo {
    background: #2563eb;
    color: white;
    border-color: #2563eb;
}

.filtros-nivel button span {
    background: #f1f5f9;
    color: #475569;
    padding: 3px 8px;
    border-radius: 20px;
    font-size: 11px;
}

.filtros-nivel button.ativo span {
    background: #ffffff;
    color: #2563eb;
}

@media (max-width: 650px) {
    .filtros-nivel {
        display: grid;
        grid-template-columns: repeat(2, 1fr);
    }

    .filtros-nivel button {
        justify-content: space-between;
    }
}


/* Organização por classes */

.area-classes {
    margin: 25px 0;
    padding: 22px;
    background: #f8fafc;
    border: 1px solid #e5ebf2;
    border-radius: 12px;
}

.titulo-organizacao {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    margin-bottom: 20px;
}

.titulo-organizacao h3 {
    color: #193e53;
    font-size: 17px;
    margin-bottom: 6px;
}

.titulo-organizacao p {
    color: #8995a5;
    font-size: 12px;
}

.total-classes {
    background: #eaf2ff;
    color: #2563eb;
    padding: 7px 12px;
    border-radius: 20px;
    font-size: 12px;
    font-weight: 600;
}

.cartoes-classes {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(190px, 1fr));
    gap: 13px;
}

.cartao-classe {
    display: flex;
    align-items: center;
    gap: 13px;
    padding: 17px;
    border: 1px solid #e2e8f0;
    background: white;
    border-radius: 10px;
    cursor: pointer;
    text-align: left;
    transition: 0.2s;
}

.cartao-classe:hover {
    border-color: #2563eb;
    transform: translateY(-2px);
    box-shadow: 0 5px 15px #2563eb12;
}

.cartao-classe.selecionado {
    border: 2px solid #2563eb;
    background: #eff6ff;
}

.icone-classe {
    width: 43px;
    height: 43px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #eaf2ff;
    color: #2563eb;
    border-radius: 9px;
    flex-shrink: 0;
}

.info-classe {
    display: flex;
    flex-direction: column;
    gap: 5px;
    flex: 1;
}

.info-classe strong {
    color: #193e53;
    font-size: 13px;
}

.info-classe span {
    color: #8995a5;
    font-size: 11px;
}

.seta-classe {
    color: #94a3b8;
}

.area-turmas {
    border-top: 1px solid #e2e8f0;
    margin-top: 22px;
    padding-top: 20px;
}

.titulo-turmas {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 13px;
    gap: 10px;
}

.titulo-turmas h4 {
    color: #193e53;
    font-size: 14px;
}

.titulo-turmas span {
    color: #8995a5;
    font-size: 11px;
}

.botoes-turmas {
    display: flex;
    flex-wrap: wrap;
    gap: 9px;
}

.botoes-turmas button {
    padding: 9px 16px;
    border: 1px solid #dce3ec;
    background: white;
    color: #64748b;
    border-radius: 7px;
    cursor: pointer;
    font-size: 12px;
    transition: 0.2s;
}

.botoes-turmas button:hover,
.botoes-turmas button.ativo {
    background: #193e53;
    color: white;
    border-color: #193e53;
}

@media (max-width: 650px) {
    .titulo-organizacao {
        align-items: flex-start;
        flex-direction: column;
    }

    .titulo-turmas {
        align-items: flex-start;
        flex-direction: column;
    }
}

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

.cabecalho-ficha {
    display: flex;
    justify-content: space-between;
    align-items: center;
    border-bottom: 1px solid #e5e7eb;
    padding-bottom: 18px;
}

.cabecalho-ficha h2 {
    color: #193e53;
    font-size: 21px;
}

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

.perfil-aluno {
    display: flex;
    align-items: center;
    gap: 15px;
    padding: 22px 0;
}

.avatar-aluno {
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

.perfil-aluno h3 {
    color: #193e53;
    font-size: 18px;
}

.perfil-aluno span {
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
    border-top: 1px solid #e5e7eb;
    padding-top: 18px;
}

.rodape-ficha button {
    background: #193e53;
    color: white;
    border: none;
    padding: 11px 22px;
    border-radius: 8px;
    cursor: pointer;
}

.btn-visualizar {
    background: #e8f7f5;
    color: #16877d;
    border: none;
    padding: 8px 12px;
    border-radius: 6px;
    cursor: pointer;
}

@media (max-width: 600px) {
    .dados-ficha {
        grid-template-columns: 1fr;
    }

    .modal-ficha {
        padding: 18px;
    }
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

/* CONTENTOR DA TABELA */
.tabela-container {
    width: 100%;
    max-height: 480px;
    overflow-y: auto;
    overflow-x: auto;

    background: #ffffff;
    border: 1px solid #e5eaf0;
    border-radius: 14px;

    box-shadow: 0 4px 15px rgba(25, 62, 83, 0.05);
}

/* TABELA */
.tabela-alunos {
    width: 100%;
    border-collapse: separate;
    border-spacing: 0;
}

/* CABEÇALHO FIXO */
.tabela-alunos thead {
    position: sticky;
    top: 0;
    z-index: 5;
}

.tabela-alunos thead th {
    background: #193e53;
    color: white;
    padding: 16px;
    text-align: left;
    white-space: nowrap;
}

/* CÉLULAS */
.tabela-alunos tbody td {
    padding: 14px 16px;
    border-bottom: 1px solid #edf0f4;
    background: white;
}

/* EFEITO AO PASSAR O RATO */
.tabela-alunos tbody tr:hover td {
    background: #f1f8f8;
}

/* BARRA DE ROLAGEM */
.tabela-container::-webkit-scrollbar {
    width: 8px;
    height: 8px;
}

.tabela-container::-webkit-scrollbar-track {
    background: #f1f5f9;
    border-radius: 10px;
}

.tabela-container::-webkit-scrollbar-thumb {
    background: #70cfc3;
    border-radius: 10px;
}

.tabela-container::-webkit-scrollbar-thumb:hover {
    background: #193e53;
}
</style>
