<script setup>

import { ref, computed, onMounted } from 'vue';
import api from '../services/api.js';
import Notificacao from '../components/Notificacao.vue';

const matriculas = ref([]);
const alunos = ref([]);
const cursos = ref([]);
const notificacao = ref(null);

const mostrarFormulario = ref(false);
const pesquisa = ref('');
const pesquisaAluno = ref('');
const filtroAno = ref('Todos');

const matriculaSelecionada = ref(null);
const mostrarFicha = ref(false);
const idMatriculaEliminar = ref(null);

const novaMatricula = ref({
    aluno: '',
    anoLectivo: new Date().getFullYear(),
    nivelEnsino: '',
    classe: '',
    turma: '',
    curso: null
});

const classesPorNivel = {
    'Primário': [
        '1ª Classe', '2ª Classe', '3ª Classe',
        '4ª Classe', '5ª Classe', '6ª Classe'
    ],
    'I Ciclo': [
        '7ª Classe', '8ª Classe', '9ª Classe'
    ],
    'II Ciclo': [
        '10ª Classe', '11ª Classe', '12ª Classe',
        '13ª Classe'
    ]
};

const cursosDisponiveis = computed(() =>
    cursos.value.filter(curso => curso.ativo)
);

// Pesquisa de alunos no formulário
const alunosDisponiveis = computed(() => {
    const termo = pesquisaAluno.value.toLowerCase().trim();

    return alunos.value.filter(aluno => {
        const nome = (aluno.nomeCompleto || '').toLowerCase();
        const processo = (aluno.numeroProcesso || '').toLowerCase();

        return nome.includes(termo) || processo.includes(termo);
    });
});

const anosDisponiveis = computed(() => [
    ...new Set(matriculas.value.map(m => m.anoLectivo))
].sort((a, b) => b - a));

const matriculasFiltradas = computed(() => {
    const termo = pesquisa.value.toLowerCase();

    return matriculas.value.filter(m => {
        const nome = (m.aluno?.nomeCompleto || '').toLowerCase();
        const processo = (m.aluno?.numeroProcesso || '').toLowerCase();

        const correspondePesquisa =
            nome.includes(termo) || processo.includes(termo);

        const correspondeAno =
            filtroAno.value === 'Todos' ||
            String(m.anoLectivo) === String(filtroAno.value);

        return correspondePesquisa && correspondeAno;
    });
});

const totalMatriculas = computed(() => matriculas.value.length);

const totalActivas = computed(() =>
    matriculas.value.filter(m => m.estado === 'Activa').length
);

const totalAnuais = computed(() =>
    matriculas.value.filter(
        m => m.anoLectivo === new Date().getFullYear()
    ).length
);

async function carregarDados() {
    try {
        const [resMatriculas, resAlunos, resCursos] = await Promise.all([
            api.get('/matriculas'),
            api.get('/alunos'),
            api.get('/cursos')
        ]);

        matriculas.value = resMatriculas.data;
        alunos.value = resAlunos.data;
        cursos.value = resCursos.data;

    } catch (erro) {
        console.error('Erro ao carregar dados:', erro);

        notificacao.value?.notificar(
            'Nao foi possivel carregar as matriculas!',
            'erro'
        );
    }
}

onMounted(carregarDados);

function abrirFormulario() {
    limparFormulario();
    mostrarFormulario.value = true;
}

function fecharFormulario() {
    mostrarFormulario.value = false;
}

function limparFormulario() {
    novaMatricula.value = {
        aluno: '',
        anoLectivo: new Date().getFullYear(),
        nivelEnsino: '',
        classe: '',
        turma: '',
        curso: null
    };

    pesquisaAluno.value = '';
}

// Preencher automaticamente os dados do aluno
function selecionarAluno() {
    const alunoSelecionado = alunos.value.find(
        a => Number(a.id) === Number(novaMatricula.value.aluno)
    );

    if (!alunoSelecionado) {
        novaMatricula.value.nivelEnsino = '';
        novaMatricula.value.classe = '';
        novaMatricula.value.turma = '';
        novaMatricula.value.curso = null;
        return;
    }

    novaMatricula.value.nivelEnsino = alunoSelecionado.nivelEnsino;
    novaMatricula.value.classe = alunoSelecionado.classe;
    novaMatricula.value.turma = alunoSelecionado.turma;
    novaMatricula.value.curso = null;
}

async function guardarMatricula() {
    const dados = { ...novaMatricula.value };

    if (!dados.aluno || !dados.anoLectivo ||
        !dados.nivelEnsino || !dados.classe || !dados.turma) {
        notificacao.value.notificar(
            'Preencha todos os campos obrigatorios!',
            'erro'
        );
        return;
    }

    if (dados.nivelEnsino === 'II Ciclo' && !dados.curso) {
        notificacao.value.notificar(
            'Seleccione o curso!',
            'erro'
        );
        return;
    }

    dados.aluno = { id: Number(dados.aluno) };

    dados.curso = dados.nivelEnsino === 'II Ciclo'
        ? { id: Number(dados.curso) }
        : null;

    try {
        const resposta = await api.post('/matriculas', dados);

        matriculas.value.push(resposta.data);

        limparFormulario();
        fecharFormulario();

        notificacao.value.notificar(
            'Matricula realizada com sucesso!',
            'sucesso'
        );

    } catch (erro) {
        console.error('Erro ao realizar matricula:', erro);

        notificacao.value.notificar(
            erro.response?.data?.message ||
            'Nao foi possivel realizar a matricula!',
            'erro'
        );
    }
}

function visualizarMatricula(matricula) {
    matriculaSelecionada.value = matricula;
    mostrarFicha.value = true;
}

function fecharFicha() {
    mostrarFicha.value = false;
    matriculaSelecionada.value = null;
}

function confirmarEliminacao(id) {
    idMatriculaEliminar.value = id;
}

function cancelarEliminacao() {
    idMatriculaEliminar.value = null;
}

async function eliminarMatricula(id) {
    try {
        await api.delete(`/matriculas/${id}`);

        matriculas.value = matriculas.value.filter(m => m.id !== id);
        idMatriculaEliminar.value = null;

        notificacao.value.notificar(
            'Matricula eliminada com sucesso!',
            'sucesso'
        );

    } catch (erro) {
        console.error('Erro ao eliminar matricula:', erro);

        notificacao.value.notificar(
            'Nao foi possivel eliminar a matricula!',
            'erro'
        );
    }
}

function formatarPreco(valor) {
    return Number(valor || 0).toLocaleString('pt-AO') + ' Kz';
}



// MATRICULA EM LOTE
const mostrarLote = ref(false);

const anoLote = ref(new Date().getFullYear());
const pesquisaLote = ref('');
const nivelLote = ref('');
const classeLote = ref('');
const turmaLote = ref('');

const alunosSelecionados = ref([]);
const cursosPorAluno = ref({});

const alunosLoteFiltrados = computed(() => {
    const termo = pesquisaLote.value.toLowerCase();

    return alunos.value.filter(aluno => {
        const jaMatriculado = matriculas.value.some(m =>
            Number(m.aluno?.id) === Number(aluno.id) &&
            Number(m.anoLectivo) === Number(anoLote.value)
        );

        const nome = (aluno.nomeCompleto || '').toLowerCase();
        const processo = (aluno.numeroProcesso || '').toLowerCase();

        return !jaMatriculado &&
            (!nivelLote.value || aluno.nivelEnsino === nivelLote.value) &&
            (!classeLote.value || aluno.classe === classeLote.value) &&
            (!turmaLote.value ||
                aluno.turma?.toLowerCase() === turmaLote.value.toLowerCase()) &&
            (nome.includes(termo) || processo.includes(termo));
    });
});

const classesLoteDisponiveis = computed(() => {
    return [...new Set(
        alunos.value
            .filter(a => !nivelLote.value || a.nivelEnsino === nivelLote.value)
            .map(a => a.classe)
    )].filter(Boolean);
});

function abrirLote() {
    alunosSelecionados.value = [];
    cursosPorAluno.value = {};
    pesquisaLote.value = '';
    nivelLote.value = '';
    classeLote.value = '';
    turmaLote.value = '';
    anoLote.value = new Date().getFullYear();
    mostrarLote.value = true;
}

function fecharLote() {
    mostrarLote.value = false;
}

function selecionarTodos() {
    const idsVisiveis = alunosLoteFiltrados.value.map(a => Number(a.id));

    const todosSelecionados = idsVisiveis.every(id =>
        alunosSelecionados.value.includes(id)
    );

    if (todosSelecionados) {
        alunosSelecionados.value = alunosSelecionados.value.filter(
            id => !idsVisiveis.includes(id)
        );
    } else {
        idsVisiveis.forEach(id => {
            if (!alunosSelecionados.value.includes(id)) {
                alunosSelecionados.value.push(id);
            }
        });
    }
}

async function guardarMatriculasLote() {
    if (!anoLote.value) {
        notificacao.value.notificar('Informe o ano lectivo!', 'erro');
        return;
    }

    if (alunosSelecionados.value.length === 0) {
        notificacao.value.notificar('Seleccione pelo menos um aluno!', 'erro');
        return;
    }

    const selecionados = alunos.value.filter(a =>
        alunosSelecionados.value.includes(Number(a.id))
    );

    const faltaCurso = selecionados.some(a =>
        a.nivelEnsino === 'II Ciclo' && !cursosPorAluno.value[a.id]
    );

    if (faltaCurso) {
        notificacao.value.notificar(
            'Seleccione o curso de cada aluno do II Ciclo!',
            'erro'
        );
        return;
    }

    const dados = selecionados.map(aluno => ({
        aluno: { id: Number(aluno.id) },
        anoLectivo: Number(anoLote.value),
        nivelEnsino: aluno.nivelEnsino,
        classe: aluno.classe,
        turma: aluno.turma,
        curso: aluno.nivelEnsino === 'II Ciclo'
            ? { id: Number(cursosPorAluno.value[aluno.id]) }
            : null
    }));

    try {
        const resposta = await api.post('/matriculas/lote', dados);
        const resultado = resposta.data;

        await carregarDados();
        fecharLote();

        notificacao.value.notificar(
            `Concluido! ${resultado.totalMatriculados} matriculados, ${resultado.totalIgnorados} ignorados e ${resultado.totalErros} erros.`,
            resultado.totalErros > 0 ? 'erro' : 'sucesso'
        );

    } catch (erro) {
        console.error('Erro na matricula em lote:', erro);

        notificacao.value.notificar(
            erro.response?.data?.message ||
            'Nao foi possivel realizar as matriculas!',
            'erro'
        );
    }
}

</script>



<template>
    <div class="pagina-matriculas">

        <Notificacao ref="notificacao" />

        <!-- CABECALHO -->
        <div class="cabecalho">
            <div>
                <h2>Gestao de Matriculas</h2>
                <p>Registo e acompanhamento das matriculas dos alunos</p>
            </div>
           
            <button class="btn-adicionar" @click="abrirFormulario">
                + Nova Matricula
            </button>

            <button class="btn-lote" @click="abrirLote">
          Matricular Varios Alunos
            </button>
        </div>

        <!-- CARTOES DE RESUMO -->
        <div class="cartoes-resumo">

            <div class="cartao-resumo">
                <div class="icone icone-total">📋</div>
                <div>
                    <h3>{{ totalMatriculas }}</h3>
                    <p>Total de Matriculas</p>
                </div>
            </div>

            <div class="cartao-resumo">
                <div class="icone icone-ativa">✓</div>
                <div>
                    <h3>{{ totalActivas }}</h3>
                    <p>Matriculas Activas</p>
                </div>
            </div>

            <div class="cartao-resumo">
                <div class="icone icone-ano">📅</div>
                <div>
                    <h3>{{ totalAnuais }}</h3>
                    <p>Matriculas deste Ano</p>
                </div>
            </div>

        </div>

        <!-- LISTAGEM -->
        <div class="conteudo-matriculas">

            <div class="topo-lista">
                <h3>Lista de Matriculas</h3>

                <input
                    v-model="pesquisa"
                    type="text"
                    class="campo-pesquisa"
                    placeholder="Pesquisar aluno ou numero de processo..."
                />
            </div>

            <!-- FILTROS POR ANO -->
            <div class="filtros-ano">

                <button
                    :class="{ selecionado: filtroAno === 'Todos' }"
                    @click="filtroAno = 'Todos'"
                >
                    Todos
                </button>

                <button
                    v-for="ano in anosDisponiveis"
                    :key="ano"
                    :class="{ selecionado: filtroAno === ano }"
                    @click="filtroAno = ano"
                >
                    {{ ano }}
                </button>

            </div>

            <!-- TABELA -->
            <div class="tabela-container">

                <table>
                    <thead>
                        <tr>
                            <th>Aluno</th>
                            <th>Nº Processo</th>
                            <th>Ano Lectivo</th>
                            <th>Nivel</th>
                            <th>Classe</th>
                            <th>Turma</th>
                            <th>Curso</th>
                            <th>Preco</th>
                            <th>Estado</th>
                            <th>Accoes</th>
                        </tr>
                    </thead>

                    <tbody>

                        <tr
                            v-for="matricula in matriculasFiltradas"
                            :key="matricula.id"
                        >
                            <td class="nome-aluno">
                                {{ matricula.aluno?.nomeCompleto }}
                            </td>

                            <td>
                                {{ matricula.aluno?.numeroProcesso }}
                            </td>

                            <td>{{ matricula.anoLectivo }}</td>

                            <td>
                                <span class="nivel-badge">
                                    {{ matricula.nivelEnsino }}
                                </span>
                            </td>

                            <td>{{ matricula.classe }}</td>

                            <td>{{ matricula.turma }}</td>

                            <td>
                                {{ matricula.curso?.nome || '-' }}
                            </td>

                            <td class="preco">
                                {{ formatarPreco(matricula.precoAplicado) }}
                            </td>

                            <td>
                                <span
                                    class="estado-ativo"
                                    v-if="matricula.estado === 'Activa'"
                                >
                                    Activa
                                </span>

                                <span v-else class="estado-inativo">
                                    {{ matricula.estado }}
                                </span>
                            </td>

                            <td>
                                <div class="acoes">

                                    <button
                                        class="btn-ver"
                                        @click="visualizarMatricula(matricula)"
                                    >
                                        Ver
                                    </button>

                                    <button
                                        class="btn-eliminar"
                                        @click="confirmarEliminacao(matricula.id)"
                                    >
                                        Eliminar
                                    </button>

                                </div>
                            </td>
                        </tr>

                        <tr v-if="matriculasFiltradas.length === 0">
                            <td colspan="10" class="sem-resultados">
                                Nenhuma matricula encontrada.
                            </td>
                        </tr>

                    </tbody>
                </table>

            </div>

        </div>

        <!-- MODAL NOVA MATRICULA -->
        <div
            v-if="mostrarFormulario"
            class="modal-fundo"
            @click.self="fecharFormulario"
        >

            <div class="modal">

                <div class="modal-cabecalho">
                    <div>
                        <h3>Nova Matricula</h3>
                        <p>Seleccione o aluno para preencher os dados automaticamente</p>
                    </div>

                    <button class="btn-fechar" @click="fecharFormulario">
                        ×
                    </button>
                </div>

                <form @submit.prevent="guardarMatricula">

                    <div class="formulario-grid">

                        <!-- PESQUISA E SELECCAO DO ALUNO -->
                        <div class="campo campo-completo">

                            <label>Pesquisar aluno</label>

                            <input
                                v-model="pesquisaAluno"
                                type="text"
                                placeholder="Pesquisar por nome ou numero de processo..."
                            />

                            <label>Seleccionar aluno</label>

                            <select
                                v-model="novaMatricula.aluno"
                                @change="selecionarAluno"
                                required
                            >
                                <option value="" disabled>
                                    Escolha um aluno
                                </option>

                                <option
                                    v-for="aluno in alunosDisponiveis"
                                    :key="aluno.id"
                                    :value="aluno.id"
                                >
                                    {{ aluno.nomeCompleto }} -
                                    {{ aluno.numeroProcesso }}
                                </option>

                            </select>

                            <small v-if="alunosDisponiveis.length === 0">
                                Nenhum aluno encontrado.
                            </small>

                        </div>

                        <!-- ANO LECTIVO -->
                        <div class="campo">
                            <label>Ano Lectivo</label>

                            <input
                                type="number"
                                v-model.number="novaMatricula.anoLectivo"
                                required
                            />
                        </div>

                        <!-- NIVEL AUTOMATICO -->
                        <div class="campo">
                            <label>Nivel de Ensino</label>

                            <input
                                type="text"
                                :value="novaMatricula.nivelEnsino"
                                placeholder="Preenchimento automatico"
                                readonly
                                required
                            />
                        </div>

                        <!-- CLASSE AUTOMATICA -->
                        <div class="campo">
                            <label>Classe</label>

                            <input
                                type="text"
                                :value="novaMatricula.classe"
                                placeholder="Preenchimento automatico"
                                readonly
                                required
                            />
                        </div>

                        <!-- TURMA AUTOMATICA -->
                        <div class="campo">
                            <label>Turma</label>

                            <input
                                type="text"
                                :value="novaMatricula.turma"
                                placeholder="Preenchimento automatico"
                                readonly
                                required
                            />
                        </div>

                        <!-- CURSO: APENAS II CICLO -->
                        <div
                            class="campo campo-completo"
                            v-if="novaMatricula.nivelEnsino === 'II Ciclo'"
                        >
                            <label>Curso</label>

                            <select
                                v-model="novaMatricula.curso"
                                required
                            >
                                <option value="" disabled>
                                    Seleccione o curso
                                </option>

                                <option
                                    v-for="curso in cursosDisponiveis"
                                    :key="curso.id"
                                    :value="curso.id"
                                >
                                    {{ curso.nome }}
                                </option>

                            </select>
                        </div>

                    </div>

                    <!-- INFORMACAO -->
                    <div class="informacao-preco">
                        <span>💡</span>
                        <p>
                            O nivel, a classe e a turma sao preenchidos
                            automaticamente com os dados do aluno.
                            O preco da matricula sera aplicado conforme
                            o preçario configurado.
                        </p>
                    </div>

                    <!-- BOTOES -->
                    <div class="modal-accoes">

                        <button
                            type="button"
                            class="btn-cancelar"
                            @click="fecharFormulario"
                        >
                            Cancelar
                        </button>

                        <button type="submit" class="btn-guardar">
                            Registar Matricula
                        </button>

                    </div>

                </form>

            </div>

        </div>

               
<!-- MODAL MATRICULA EM LOTE -->
<div
    v-if="mostrarLote"
    class="modal-fundo"
    @click.self="fecharLote"
>
    <div class="modal modal-lote">

        <div class="modal-cabecalho">
            <div>
                <h3>Matricula em Lote</h3>
                <p>Seleccione os alunos que pretende matricular</p>
            </div>

            <button class="btn-fechar" @click="fecharLote">
                ×
            </button>
        </div>

        <div class="lote-ano">
            <label>Ano Lectivo</label>
            <input
                type="number"
                v-model.number="anoLote"
                min="2000"
                required
            />
        </div>

        <div class="lote-filtros">

            <input
                type="text"
                v-model="pesquisaLote"
                placeholder="Pesquisar nome ou numero de processo..."
            />

            <select v-model="nivelLote" @change="classeLote = ''">
                <option value="">Todos os niveis</option>
                <option value="Primário">Primario</option>
                <option value="I Ciclo">I Ciclo</option>
                <option value="II Ciclo">II Ciclo</option>
            </select>

            <select v-model="classeLote">
                <option value="">Todas as classes</option>
                <option
                    v-for="classe in classesLoteDisponiveis"
                    :key="classe"
                    :value="classe"
                >
                    {{ classe }}
                </option>
            </select>

            <input
                type="text"
                v-model="turmaLote"
                placeholder="Filtrar turma (ex: A)"
            />

        </div>

        <div class="lote-resumo">
            <span>
                {{ alunosLoteFiltrados.length }} alunos disponiveis
            </span>

            <strong>
                {{ alunosSelecionados.length }} seleccionados
            </strong>
        </div>

        <div class="lote-selecionar-todos">
            <label>
                <input
                    type="checkbox"
                    :checked="
                        alunosLoteFiltrados.length > 0 &&
                        alunosLoteFiltrados.every(a =>
                            alunosSelecionados.includes(Number(a.id))
                        )
                    "
                    @change="selecionarTodos"
                />
                Seleccionar todos os resultados
            </label>
        </div>

        <div class="lote-lista">

            <div
                v-for="aluno in alunosLoteFiltrados"
                :key="aluno.id"
                class="lote-aluno"
            >
                <div class="lote-aluno-info">
                    <input
                        type="checkbox"
                        :value="Number(aluno.id)"
                        v-model="alunosSelecionados"
                    />

                    <div>
                        <strong>{{ aluno.nomeCompleto }}</strong>
                        <small>
                            {{ aluno.numeroProcesso }} |
                            {{ aluno.nivelEnsino }} |
                            {{ aluno.classe }} |
                            Turma {{ aluno.turma }}
                        </small>
                    </div>
                </div>

                <div
                    v-if="aluno.nivelEnsino === 'II Ciclo' &&
                        alunosSelecionados.includes(Number(aluno.id))"
                    class="lote-curso"
                >
                    <select v-model="cursosPorAluno[aluno.id]">
                        <option value="">Escolher curso</option>

                        <option
                            v-for="curso in cursosDisponiveis"
                            :key="curso.id"
                            :value="curso.id"
                        >
                            {{ curso.nome }}
                        </option>
                    </select>
                </div>
            </div>

            <div
                v-if="alunosLoteFiltrados.length === 0"
                class="lote-vazio"
            >
                Nenhum aluno disponivel para este ano lectivo.
            </div>

        </div>

        <div class="informacao-preco">
            <span>💡</span>
            <p>
                O sistema aplica automaticamente o preco configurado
                para cada aluno, de acordo com a sua classe e curso.
            </p>
        </div>

        <div class="modal-accoes">
            <button
                type="button"
                class="btn-cancelar"
                @click="fecharLote"
            >
                Cancelar
            </button>

            <button
                type="button"
                class="btn-guardar"
                @click="guardarMatriculasLote"
                :disabled="alunosSelecionados.length === 0"
            >
                Matricular {{ alunosSelecionados.length }} Alunos
            </button>
        </div>

    </div>
</div>

        <!-- MODAL VISUALIZAR MATRICULA -->
        <div
            v-if="mostrarFicha && matriculaSelecionada"
            class="modal-fundo"
            @click.self="fecharFicha"
        >

            <div class="modal modal-ficha">

                <div class="modal-cabecalho">
                    <h3>Detalhes da Matricula</h3>

                    <button class="btn-fechar" @click="fecharFicha">
                        ×
                    </button>
                </div>

                <div class="ficha-conteudo">

                    <div class="ficha-icone">🎓</div>

                    <h3>
                        {{ matriculaSelecionada.aluno?.nomeCompleto }}
                    </h3>

                    <p class="numero-processo">
                        Processo:
                        {{ matriculaSelecionada.aluno?.numeroProcesso }}
                    </p>

                    <div class="detalhes-grid">

                        <div>
                            <label>Ano Lectivo</label>
                            <strong>{{ matriculaSelecionada.anoLectivo }}</strong>
                        </div>

                        <div>
                            <label>Nivel</label>
                            <strong>{{ matriculaSelecionada.nivelEnsino }}</strong>
                        </div>

                        <div>
                            <label>Classe</label>
                            <strong>{{ matriculaSelecionada.classe }}</strong>
                        </div>

                        <div>
                            <label>Turma</label>
                            <strong>{{ matriculaSelecionada.turma }}</strong>
                        </div>

                        <div>
                            <label>Curso</label>
                            <strong>
                                {{ matriculaSelecionada.curso?.nome || '-' }}
                            </strong>
                        </div>

                        <div>
                            <label>Data da Matricula</label>
                            <strong>{{ matriculaSelecionada.dataMatricula }}</strong>
                        </div>

                    </div>

                    <div class="preco-ficha">
                        <p>Preco da Matricula</p>

                        <h2>
                            {{ formatarPreco(matriculaSelecionada.precoAplicado) }}
                        </h2>
                    </div>

                    <span class="estado-ativo">
                        {{ matriculaSelecionada.estado }}
                    </span>

                </div>

                <div class="modal-accoes">
                    <button class="btn-cancelar" @click="fecharFicha">
                        Fechar
                    </button>
                </div>

            </div>

        </div>

        <!-- MODAL CONFIRMAR ELIMINACAO -->
        <div
            v-if="idMatriculaEliminar !== null"
            class="modal-fundo"
            @click.self="cancelarEliminacao"
        >

            <div class="modal-confirmacao">

                <div class="confirmacao-icone">!</div>

                <h3>Eliminar Matricula?</h3>

                <p>
                    Tens a certeza de que pretendes eliminar esta matricula?
                    Esta accao nao pode ser desfeita.
                </p>

                <div class="modal-accoes">

                    <button
                        class="btn-cancelar"
                        @click="cancelarEliminacao"
                    >
                        Cancelar
                    </button>

                    <button
                        class="btn-eliminar-confirmar"
                        @click="eliminarMatricula(idMatriculaEliminar)"
                    >
                        Sim, eliminar
                    </button>

                </div>

            </div>

        </div>

    </div>
</template>

<style scoped>
.pagina-matriculas {
    padding: 25px;
    min-height: 100%;
    background: #f5f8fa;
    color: #193e53;
}

/* CABECALHO */
.cabecalho {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 15px;
    margin-bottom: 25px;
}

.cabecalho h2 {
    margin: 0 0 6px;
    font-size: 25px;
    font-weight: 700;
}

.cabecalho p {
    margin: 0;
    color: #8995a5;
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

/* CARTOES */
.cartoes-resumo {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 18px;
    margin-bottom: 25px;
}

.cartao-resumo {
    display: flex;
    align-items: center;
    gap: 16px;
    background: white;
    padding: 20px;
    border-radius: 13px;
    border: 1px solid #edf1f4;
    box-shadow: 0 3px 12px rgba(25, 62, 83, .06);
}

.icone {
    width: 52px;
    height: 52px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 12px;
    font-size: 23px;
}

.icone-total {
    background: #e8f0f8;
}

.icone-ativa {
    background: #e1f7f1;
    color: #16845b;
}

.icone-ano {
    background: #fff2e5;
}

.cartao-resumo h3 {
    margin: 0;
    font-size: 25px;
    font-weight: 700;
}

.cartao-resumo p {
    margin: 4px 0 0;
    color: #8995a5;
    font-size: 13px;
}

/* LISTAGEM */
.conteudo-matriculas {
    padding: 22px;
    background: white;
    border: 1px solid #edf1f4;
    border-radius: 14px;
    box-shadow: 0 3px 12px rgba(25, 62, 83, .05);
}

.topo-lista {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 20px;
    margin-bottom: 20px;
}

.topo-lista h3 {
    margin: 0;
    font-size: 18px;
    font-weight: 700;
    white-space: nowrap;
}

.campo-pesquisa {
    width: 340px;
    max-width: 100%;
    height: 44px;
    padding: 0 14px;
    box-sizing: border-box;
    border: 1px solid #dce4e9;
    border-radius: 9px;
    outline: none;
    background: white;
    color: #193e53;
    font-size: 13px;
    transition: .3s;
}

.campo-pesquisa:focus {
    border-color: #70cfc3;
    box-shadow: 0 0 0 3px rgba(112, 207, 195, .15);
}

.filtros-ano {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
    margin-bottom: 20px;
}

.filtros-ano button {
    padding: 9px 17px;
    border: 1px solid #dce5e9;
    border-radius: 8px;
    background: #f7f9fa;
    color: #687987;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
    transition: .2s;
}

.filtros-ano button:hover,
.filtros-ano button.selecionado {
    background: #193e53;
    border-color: #193e53;
    color: white;
}

/* TABELA */
.tabela-container {
    width: 100%;
    max-height: 490px;
    overflow: auto;
    border: 1px solid #edf1f4;
    border-radius: 10px;
}

table {
    width: 100%;
    min-width: 1100px;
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
    color: #536575;
    font-size: 13px;
    white-space: nowrap;
}

tbody tr:hover {
    background: #f5fbfa;
}

.nome-aluno {
    color: #193e53;
    font-weight: 700;
}

.nivel-badge {
    display: inline-block;
    padding: 6px 10px;
    border-radius: 20px;
    background: #e8f5f3;
    color: #287d72;
    font-size: 11px;
    font-weight: 700;
}

.preco {
    color: #193e53;
    font-weight: 700;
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

/* ACCOES */
.acoes {
    display: flex;
    align-items: center;
    gap: 7px;
}

.acoes button {
    border: none;
    border-radius: 7px;
    padding: 8px 11px;
    font-size: 12px;
    font-weight: 600;
    cursor: pointer;
    transition: .2s;
}

.btn-ver {
    background: #e8f0f8;
    color: #245a7a;
}

.btn-eliminar {
    background: #fff0ed;
    color: #cf5848;
}

.acoes button:hover {
    transform: translateY(-2px);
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
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 20px;
    background: rgba(13, 35, 48, .58);
    backdrop-filter: blur(3px);
}

.modal {
    width: 100%;
    max-width: 650px;
    max-height: 90vh;
    overflow-y: auto;
    padding: 25px;
    background: white;
    border-radius: 16px;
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
    margin: 0;
    color: #193e53;
    font-size: 21px;
}

.modal-cabecalho p {
    margin: 6px 0 0;
    color: #8995a5;
    font-size: 13px;
}

.btn-fechar {
    width: 34px;
    height: 34px;
    border: none;
    border-radius: 50%;
    background: #f0f4f6;
    color: #536575;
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
    color: #536575;
    font-size: 13px;
    font-weight: 600;
}

.campo input,
.campo select {
    width: 100%;
    height: 43px;
    padding: 0 12px;
    box-sizing: border-box;
    border: 1px solid #dce4e9;
    border-radius: 8px;
    outline: none;
    background: white;
    color: #193e53;
    font-size: 13px;
}

.campo input:focus,
.campo select:focus {
    border-color: #70cfc3;
    box-shadow: 0 0 0 3px rgba(112, 207, 195, .13);
}

.campo-completo {
    grid-column: 1 / -1;
}

.informacao-preco {
    display: flex;
    align-items: flex-start;
    gap: 10px;
    margin-top: 22px;
    padding: 13px;
    border-radius: 9px;
    background: #eaf7f5;
    color: #287d72;
}

.informacao-preco p {
    margin: 0;
    font-size: 12px;
    line-height: 1.6;
}

.modal-accoes {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
    margin-top: 25px;
}

.modal-accoes button {
    padding: 11px 19px;
    border: none;
    border-radius: 8px;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
    transition: .2s;
}

.btn-cancelar {
    background: #edf1f4;
    color: #536575;
}

.btn-guardar {
    background: #193e53;
    color: white;
}

.btn-guardar:hover {
    background: #70cfc3;
    color: #193e53;
}

/* FICHA DA MATRICULA */
.modal-ficha {
    max-width: 520px;
}

.ficha-conteudo {
    text-align: center;
}

.ficha-icone {
    width: 65px;
    height: 65px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 15px;
    border-radius: 18px;
    background: #e1f7f1;
    font-size: 28px;
}

.ficha-conteudo h3 {
    margin: 0 0 7px;
    color: #193e53;
}

.numero-processo {
    color: #8995a5;
    font-size: 13px;
}

.detalhes-grid {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 12px;
    margin: 22px 0;
    text-align: left;
}

.detalhes-grid div {
    display: flex;
    flex-direction: column;
    gap: 6px;
    padding: 12px;
    border: 1px solid #edf1f4;
    border-radius: 9px;
    background: #f8fafb;
}

.detalhes-grid label {
    color: #8995a5;
    font-size: 11px;
}

.detalhes-grid strong {
    color: #193e53;
    font-size: 13px;
}

.preco-ficha {
    padding: 17px;
    margin-bottom: 18px;
    border-radius: 11px;
    background: #eaf7f5;
}

.preco-ficha p {
    margin: 0 0 8px;
    color: #287d72;
    font-size: 12px;
}

.preco-ficha h2 {
    margin: 0;
    color: #193e53;
    font-size: 23px;
}

/* CONFIRMACAO DE ELIMINACAO */
.modal-confirmacao {
    width: 100%;
    max-width: 420px;
    padding: 28px;
    border-radius: 15px;
    background: white;
    text-align: center;
    box-shadow: 0 15px 50px rgba(0, 0, 0, .18);
    animation: aparecer .25s ease;
}

.confirmacao-icone {
    width: 60px;
    height: 60px;
    display: flex;
    justify-content: center;
    align-items: center;
    margin: 0 auto 15px;
    border-radius: 50%;
    background: #fff0ed;
    color: #cf5848;
    font-size: 25px;
    font-weight: 700;
}

.modal-confirmacao h3 {
    color: #193e53;
}

.modal-confirmacao p {
    color: #8995a5;
    font-size: 13px;
    line-height: 1.6;
}

.btn-eliminar-confirmar {
    background: #cf5848;
    color: white;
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
        grid-template-columns: repeat(2, 1fr);
    }

    .topo-lista {
        flex-direction: column;
        align-items: stretch;
    }

    .campo-pesquisa {
        width: 100%;
    }
}

@media (max-width: 600px) {
    .pagina-matriculas {
        padding: 15px;
    }

    .cabecalho {
        align-items: flex-start;
        flex-direction: column;
    }

    .cartoes-resumo {
        grid-template-columns: 1fr;
    }

    .conteudo-matriculas {
        padding: 14px;
    }

    .formulario-grid,
    .detalhes-grid {
        grid-template-columns: 1fr;
    }

    .campo-completo {
        grid-column: auto;
    }

    .modal {
        padding: 18px;
    }
}

.btn-lote {
    background: #70cfc3;
    color: #193e53;
    border: none;
    padding: 12px 20px;
    border-radius: 9px;
    font-weight: 600;
    cursor: pointer;
    transition: .3s;
}

.btn-lote:hover {
    background: #193e53;
    color: white;
    transform: translateY(-2px);
}


.modal-lote {
    max-width: 850px;
}

.lote-ano {
    display: flex;
    align-items: center;
    gap: 15px;
    margin-bottom: 18px;
}

.lote-ano label {
    font-size: 13px;
    font-weight: 700;
}

.lote-ano input {
    width: 130px;
}

.lote-ano input,
.lote-filtros input,
.lote-filtros select,
.lote-curso select {
    height: 42px;
    padding: 0 12px;
    border: 1px solid #dce4e9;
    border-radius: 8px;
    outline: none;
    color: #193e53;
    background: white;
    box-sizing: border-box;
}

.lote-filtros {
    display: grid;
    grid-template-columns: 2fr 1fr 1fr 1fr;
    gap: 10px;
    margin-bottom: 18px;
}

.lote-filtros input:focus,
.lote-filtros select:focus,
.lote-curso select:focus {
    border-color: #70cfc3;
    box-shadow: 0 0 0 3px rgba(112, 207, 195, .12);
}

.lote-resumo {
    display: flex;
    justify-content: space-between;
    padding: 13px 15px;
    background: #f1f8f7;
    border-radius: 9px;
    color: #193e53;
    font-size: 13px;
    margin-bottom: 12px;
}

.lote-resumo strong {
    color: #16845b;
}

.lote-selecionar-todos {
    padding: 10px 5px;
    font-size: 13px;
    font-weight: 600;
    color: #193e53;
}

.lote-selecionar-todos input,
.lote-aluno-info input {
    width: 17px;
    height: 17px;
    accent-color: #193e53;
    cursor: pointer;
}

.lote-lista {
    max-height: 310px;
    overflow-y: auto;
    border: 1px solid #edf1f4;
    border-radius: 10px;
}

.lote-aluno {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 15px;
    padding: 13px 15px;
    border-bottom: 1px solid #edf1f4;
}

.lote-aluno:hover {
    background: #f5fbfa;
}

.lote-aluno-info {
    display: flex;
    align-items: center;
    gap: 12px;
    min-width: 0;
}

.lote-aluno-info div {
    display: flex;
    flex-direction: column;
    gap: 5px;
}

.lote-aluno-info strong {
    color: #193e53;
    font-size: 13px;
}

.lote-aluno-info small {
    color: #8995a5;
    font-size: 11px;
}

.lote-curso select {
    min-width: 170px;
}

.lote-vazio {
    padding: 35px;
    text-align: center;
    color: #8995a5;
    font-size: 13px;
}

.btn-guardar:disabled {
    opacity: .5;
    cursor: not-allowed;
}

@media (max-width: 750px) {
    .lote-filtros {
        grid-template-columns: 1fr 1fr;
    }

    .lote-aluno {
        align-items: flex-start;
        flex-direction: column;
    }

    .lote-curso {
        width: 100%;
        padding-left: 29px;
    }

    .lote-curso select {
        width: 100%;
    }
}

@media (max-width: 480px) {
    .lote-filtros {
        grid-template-columns: 1fr;
    }
}
</style>