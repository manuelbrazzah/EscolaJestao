
<script setup>
import { ref, computed, onMounted } from 'vue';
import api from '../services/api.js';
import Notificacao from '../components/Notificacao.vue';

const cursos = ref([]);
const notificacao = ref(null);

const mostrarFormulario = ref(false);
const pesquisa = ref('');

const cursoSelecionado = ref(null);
const mostrarFicha = ref(false);

const cursoEmEdicao = ref(null);
const idCursoEmEdicao = ref(null);
const idCursoEliminar = ref(null);

const novoCurso = ref({
    nome: '',
    codigo: '',
    descricao: '',
    ativo: true
});

// Filtrar cursos
const cursosFiltrados = computed(() => {
    const termo = pesquisa.value.toLowerCase();

    return cursos.value.filter(curso =>
        (curso.nome || '').toLowerCase().includes(termo) ||
        (curso.codigo || '').toLowerCase().includes(termo)
    );
});

// Totais
const totalCursos = computed(() => cursos.value.length);

const cursosAtivos = computed(() =>
    cursos.value.filter(c => c.ativo).length
);

const cursosInativos = computed(() =>
    cursos.value.filter(c => !c.ativo).length
);

// Listar cursos
async function listarCursos() {
    try {
        const resposta = await api.get('/cursos');
        cursos.value = resposta.data;
    } catch (erro) {
        console.error('Erro ao carregar cursos:', erro);

        notificacao.value.notificar(
            'Não foi possível carregar os cursos!',
            'erro'
        );
    }
}

onMounted(() => {
    listarCursos();
});

// Formulário
function abrirFormulario() {
    mostrarFormulario.value = true;
}

function fecharFormulario() {
    mostrarFormulario.value = false;
}

function limparFormulario() {
    novoCurso.value = {
        nome: '',
        codigo: '',
        descricao: '',
        ativo: true
    };
}

// Registar curso
async function guardarCurso() {
    if (!novoCurso.value.nome || !novoCurso.value.codigo) {
        notificacao.value.notificar(
            'Preencha o nome e o código do curso!',
            'erro'
        );
        return;
    }

    try {
        const resposta = await api.post('/cursos', novoCurso.value);

        cursos.value.push(resposta.data);

        limparFormulario();
        fecharFormulario();

        notificacao.value.notificar(
            'Curso registado com sucesso!',
            'sucesso'
        );

    } catch (erro) {
        console.error('Erro ao registar curso:', erro);

        notificacao.value.notificar(
            'Não foi possível registar o curso!',
            'erro'
        );
    }
}

// Visualizar curso
function visualizarCurso(curso) {
    cursoSelecionado.value = curso;
    mostrarFicha.value = true;
}

function fecharFicha() {
    mostrarFicha.value = false;
    cursoSelecionado.value = null;
}

// Editar curso
function editarCurso(curso) {
    idCursoEmEdicao.value = curso.id;
    cursoEmEdicao.value = { ...curso };
}

function cancelarEdicao() {
    cursoEmEdicao.value = null;
    idCursoEmEdicao.value = null;
}

// Guardar edição
async function guardarEdicao() {
    try {
        const resposta = await api.put(
            `/cursos/${idCursoEmEdicao.value}`,
            cursoEmEdicao.value
        );

        const index = cursos.value.findIndex(
            c => c.id === idCursoEmEdicao.value
        );

        if (index !== -1) {
            cursos.value[index] = resposta.data;
        }

        cancelarEdicao();

        notificacao.value.notificar(
            'Curso actualizado com sucesso!',
            'sucesso'
        );

    } catch (erro) {
        console.error('Erro ao actualizar curso:', erro);

        notificacao.value.notificar(
            'Não foi possível actualizar o curso!',
            'erro'
        );
    }
}

// Eliminar curso
function confirmarEliminacao(id) {
    idCursoEliminar.value = id;
}

function cancelarEliminacao() {
    idCursoEliminar.value = null;
}

async function eliminarCurso(id) {
    try {
        await api.delete(`/cursos/${id}`);

        cursos.value = cursos.value.filter(c => c.id !== id);

        idCursoEliminar.value = null;

        notificacao.value.notificar(
            'Curso eliminado com sucesso!',
            'sucesso'
        );

    } catch (erro) {
        console.error('Erro ao eliminar curso:', erro);

        notificacao.value.notificar(
            'Não foi possível eliminar o curso!',
            'erro'
        );
    }
}
</script>


<template>
    <div class="pagina-cursos">
        <Notificacao ref="notificacao" />

        <!-- Cabeçalho -->
        <div class="cabecalho">
            <div>
                <h1>Gestão de Cursos</h1>
                <p>Gere os cursos disponíveis no II Ciclo.</p>
            </div>

            <button class="btn-adicionar" @click="abrirFormulario">
                + Novo Curso
            </button>
        </div>

        <!-- Cartões de resumo -->
        <div class="cartoes-resumo">
            <div class="cartao-resumo">
                <div class="icone icone-total">📚</div>
                <div>
                    <span>Total de Cursos</span>
                    <h2>{{ totalCursos }}</h2>
                </div>
            </div>

            <div class="cartao-resumo">
                <div class="icone icone-ativo">✓</div>
                <div>
                    <span>Cursos Activos</span>
                    <h2>{{ cursosAtivos }}</h2>
                </div>
            </div>

            <div class="cartao-resumo">
                <div class="icone icone-inativo">Ⅱ</div>
                <div>
                    <span>Cursos Inactivos</span>
                    <h2>{{ cursosInativos }}</h2>
                </div>
            </div>
        </div>

        <!-- Lista de cursos -->
        <div class="conteudo-cursos">
            <div class="topo-lista">
                <div>
                    <h2>Lista de Cursos</h2>
                    <p>Consulte e actualize os cursos registados.</p>
                </div>

                <div class="campo-pesquisa">
                    <span>⌕</span>
                    <input
                        v-model="pesquisa"
                        type="text"
                        placeholder="Pesquisar por nome ou código..."
                    />
                </div>
            </div>

            <div class="tabela-container">
                <table>
                    <thead>
                        <tr>
                            <th>Código</th>
                            <th>Nome do Curso</th>
                            <th>Descrição</th>
                            <th>Nível</th>
                            <th>Estado</th>
                            <th>Acções</th>
                        </tr>
                    </thead>

                    <tbody>
                        <tr v-for="curso in cursosFiltrados" :key="curso.id">

                            <!-- Modo normal -->
                            <template v-if="idCursoEmEdicao !== curso.id">
                                <td>
                                    <span class="codigo-curso">
                                        {{ curso.codigo }}
                                    </span>
                                </td>

                                <td class="nome-curso">
                                    {{ curso.nome }}
                                </td>

                                <td class="descricao-curso">
                                    {{ curso.descricao || 'Sem descrição' }}
                                </td>

                                <td>
                                    <span class="nivel-badge">
                                        II Ciclo
                                    </span>
                                </td>

                                <td>
                                    <span
                                        :class="curso.ativo ? 'estado-ativo' : 'estado-inativo'"
                                    >
                                        {{ curso.ativo ? 'Activo' : 'Inactivo' }}
                                    </span>
                                </td>

                                <td>
                                    <div class="acoes">
                                        <button
                                            class="btn-ver"
                                            @click="visualizarCurso(curso)"
                                        >
                                            Ver
                                        </button>

                                        <button
                                            class="btn-editar"
                                            @click="editarCurso(curso)"
                                        >
                                            Editar
                                        </button>

                                        <button
                                            class="btn-eliminar"
                                            @click="confirmarEliminacao(curso.id)"
                                        >
                                            Eliminar
                                        </button>
                                    </div>
                                </td>
                            </template>

                            <!-- Modo de edição -->
                            <template v-else>
                                <td>
                                    {{ cursoEmEdicao.codigo }}
                                </td>

                                <td>
                                    <input
                                        v-model="cursoEmEdicao.nome"
                                        class="input-edicao"
                                        type="text"
                                    />
                                </td>

                                <td>
                                    <input
                                        v-model="cursoEmEdicao.descricao"
                                        class="input-edicao"
                                        type="text"
                                    />
                                </td>

                                <td>II Ciclo</td>

                                <td>
                                    <select
                                        v-model="cursoEmEdicao.ativo"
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

                        <tr v-if="cursosFiltrados.length === 0">
                            <td colspan="6" class="sem-resultados">
                                Nenhum curso encontrado.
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
                        <h2>Registar Novo Curso</h2>
                        <p>Preencha os dados do curso.</p>
                    </div>

                    <button class="btn-fechar" @click="fecharFormulario">
                        ×
                    </button>
                </div>

                <form @submit.prevent="guardarCurso">
                    <div class="formulario-grid">
                        <div class="campo">
                            <label>Nome do Curso *</label>
                            <input
                                v-model="novoCurso.nome"
                                type="text"
                                placeholder="Ex.: Informática"
                                required
                            />
                        </div>

                        <div class="campo">
                            <label>Código do Curso *</label>
                            <input
                                v-model="novoCurso.codigo"
                                type="text"
                                placeholder="Ex.: INF"
                                required
                            />
                        </div>

                        <div class="campo campo-completo">
                            <label>Descrição</label>
                            <textarea
                                v-model="novoCurso.descricao"
                                placeholder="Descreva brevemente o curso..."
                                rows="4"
                            ></textarea>
                        </div>

                        <div class="campo campo-completo">
                            <label>Estado do Curso</label>
                            <select v-model="novoCurso.ativo">
                                <option :value="true">Activo</option>
                                <option :value="false">Inactivo</option>
                            </select>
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
                            Registar Curso
                        </button>
                    </div>
                </form>
            </div>
        </div>

        <!-- Modal de visualização -->
        <div
            v-if="mostrarFicha && cursoSelecionado"
            class="modal-fundo"
            @click.self="fecharFicha"
        >
            <div class="modal modal-ficha">
                <div class="modal-cabecalho">
                    <div>
                        <h2>Detalhes do Curso</h2>
                        <p>Informações completas do curso.</p>
                    </div>

                    <button class="btn-fechar" @click="fecharFicha">
                        ×
                    </button>
                </div>

                <div class="ficha-conteudo">
                    <div class="ficha-icone">📚</div>

                    <h2>{{ cursoSelecionado.nome }}</h2>

                    <span class="codigo-curso">
                        {{ cursoSelecionado.codigo }}
                    </span>

                    <div class="ficha-dados">
                        <div>
                            <span>Nível de Ensino</span>
                            <strong>II Ciclo</strong>
                        </div>

                        <div>
                            <span>Estado</span>
                            <strong>
                                {{ cursoSelecionado.ativo ? 'Activo' : 'Inactivo' }}
                            </strong>
                        </div>

                        <div class="ficha-descricao">
                            <span>Descrição</span>
                            <strong>
                                {{ cursoSelecionado.descricao || 'Sem descrição disponível.' }}
                            </strong>
                        </div>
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
            v-if="idCursoEliminar !== null"
            class="modal-fundo"
            @click.self="cancelarEliminacao"
        >
            <div class="modal modal-confirmacao">
                <div class="confirmacao-icone">!</div>

                <h2>Eliminar Curso?</h2>

                <p>
                    Tens a certeza de que pretendes eliminar este curso?
                    Esta acção não poderá ser desfeita.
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
                        @click="eliminarCurso(idCursoEliminar)"
                    >
                        Sim, eliminar
                    </button>
                </div>
            </div>
        </div>
    </div>

</template>

<style scoped>
.pagina-cursos {
    padding: 25px;
    color: #193e53;
    background: #f5f8fa;
    min-height: 100vh;
}

/* CABEÇALHO */
.cabecalho {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 28px;
    gap: 15px;
}

.cabecalho h1 {
    font-size: 26px;
    font-weight: 700;
    margin: 0 0 6px;
}

.cabecalho p,
.topo-lista p {
    color: #8995a5;
    margin: 0;
    font-size: 14px;
}

.btn-adicionar {
    background: #193e53;
    color: white;
    border: none;
    padding: 12px 20px;
    border-radius: 8px;
    font-weight: 600;
    cursor: pointer;
    transition: .3s;
}

.btn-adicionar:hover {
    background: #70cfc3;
    color: #193e53;
}

/* CARTÕES */
.cartoes-resumo {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 20px;
    margin-bottom: 28px;
}

.cartao-resumo {
    background: white;
    padding: 22px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    gap: 16px;
    box-shadow: 0 3px 12px rgba(25, 62, 83, .06);
    border: 1px solid #edf1f4;
}

.icone {
    width: 50px;
    height: 50px;
    border-radius: 12px;
    display: flex;
    justify-content: center;
    align-items: center;
    font-size: 22px;
    font-weight: bold;
}

.icone-total {
    background: #e7f2f8;
    color: #193e53;
}

.icone-ativo {
    background: #e3f8f3;
    color: #159b7d;
}

.icone-inativo {
    background: #fff0e9;
    color: #df8055;
}

.cartao-resumo span {
    color: #8995a5;
    font-size: 13px;
}

.cartao-resumo h2 {
    margin: 5px 0 0;
    font-size: 25px;
    font-weight: 700;
}

/* CONTEÚDO DA LISTA */
.conteudo-cursos {
    background: white;
    border-radius: 12px;
    padding: 24px;
    box-shadow: 0 3px 12px rgba(25, 62, 83, .05);
    border: 1px solid #edf1f4;
}

.topo-lista {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 20px;
    margin-bottom: 22px;
}

.topo-lista h2 {
    font-size: 19px;
    margin: 0 0 6px;
    font-weight: 700;
}

.campo-pesquisa {
    display: flex;
    align-items: center;
    gap: 10px;
    border: 1px solid #e2e8ed;
    border-radius: 8px;
    padding: 0 13px;
    width: 310px;
    background: #fafcfd;
}

.campo-pesquisa span {
    font-size: 22px;
    color: #8995a5;
}

.campo-pesquisa input {
    border: none;
    outline: none;
    background: transparent;
    padding: 12px 0;
    width: 100%;
    font-size: 13px;
    color: #193e53;
}

/* TABELA */
.tabela-container {
    width: 100%;
    overflow-x: auto;
    max-height: 480px;
    overflow-y: auto;
    border: 1px solid #edf1f4;
    border-radius: 8px;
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
}

thead th {
    background: #193e53;
    color: white;
    padding: 15px 13px;
    text-align: left;
    font-size: 12px;
    font-weight: 600;
    white-space: nowrap;
}

tbody td {
    padding: 14px 13px;
    border-bottom: 1px solid #edf1f4;
    font-size: 13px;
    color: #536575;
}

tbody tr:hover {
    background: #f8fbfc;
}

.nome-curso {
    color: #193e53;
    font-weight: 600;
}

.descricao-curso {
    max-width: 220px;
}

.codigo-curso {
    display: inline-block;
    background: #e8f5f3;
    color: #188b7d;
    padding: 6px 10px;
    border-radius: 6px;
    font-size: 12px;
    font-weight: 700;
}

.nivel-badge {
    background: #edf2f8;
    color: #193e53;
    padding: 6px 10px;
    border-radius: 6px;
    font-size: 11px;
    font-weight: 600;
}

.estado-ativo,
.estado-inativo {
    padding: 6px 10px;
    border-radius: 20px;
    font-size: 11px;
    font-weight: 600;
}

.estado-ativo {
    background: #e3f8f0;
    color: #159b7d;
}

.estado-inativo {
    background: #fff0ed;
    color: #d65c50;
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
    padding: 7px 11px;
    border-radius: 6px;
    font-size: 11px;
    font-weight: 600;
    cursor: pointer;
    transition: .2s;
}

.btn-ver {
    background: #e3f8f3;
    color: #168b79;
}

.btn-editar {
    background: #e9f0fa;
    color: #3974b8;
}

.btn-eliminar {
    background: #fff0ed;
    color: #d65c50;
}

.btn-ver:hover,
.btn-editar:hover,
.btn-eliminar:hover {
    filter: brightness(.95);
}

/* EDIÇÃO */
.input-edicao {
    width: 100%;
    min-width: 100px;
    padding: 8px;
    border: 1px solid #cbd8df;
    border-radius: 6px;
    outline: none;
    color: #193e53;
    background: white;
    font-size: 12px;
}

.input-edicao:focus {
    border-color: #70cfc3;
}

.btn-guardar,
.btn-cancelar {
    border: none;
    padding: 10px 16px;
    border-radius: 7px;
    cursor: pointer;
    font-weight: 600;
    font-size: 12px;
}

.btn-guardar {
    background: #193e53;
    color: white;
}

.btn-guardar:hover {
    background: #70cfc3;
    color: #193e53;
}

.btn-cancelar {
    background: #edf1f4;
    color: #536575;
}

.btn-cancelar:hover {
    background: #dfe6eb;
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
    background: rgba(12, 31, 43, .62);
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 20px;
    z-index: 1000;
    overflow-y: auto;
}

.modal {
    background: white;
    width: 100%;
    max-width: 600px;
    border-radius: 13px;
    padding: 27px;
    box-shadow: 0 15px 50px rgba(0, 0, 0, .18);
    max-height: 90vh;
    overflow-y: auto;
}

.modal-cabecalho {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 25px;
}

.modal-cabecalho h2 {
    margin: 0 0 6px;
    color: #193e53;
    font-size: 21px;
}

.modal-cabecalho p {
    margin: 0;
    color: #8995a5;
    font-size: 13px;
}

.btn-fechar {
    border: none;
    background: #f0f3f5;
    color: #536575;
    width: 32px;
    height: 32px;
    border-radius: 50%;
    font-size: 23px;
    cursor: pointer;
}

.btn-fechar:hover {
    background: #ffe8e5;
    color: #d65c50;
}

/* FORMULÁRIO */
.formulario-grid {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 20px;
}

.campo {
    display: flex;
    flex-direction: column;
    gap: 8px;
}

.campo-completo {
    grid-column: 1 / -1;
}

.campo label {
    color: #193e53;
    font-size: 13px;
    font-weight: 600;
}

.campo input,
.campo select,
.campo textarea {
    width: 100%;
    box-sizing: border-box;
    border: 1px solid #dce4e9;
    border-radius: 7px;
    padding: 12px;
    font-size: 13px;
    outline: none;
    color: #193e53;
    background: #fbfcfd;
    font-family: inherit;
}

.campo input:focus,
.campo select:focus,
.campo textarea:focus {
    border-color: #70cfc3;
    box-shadow: 0 0 0 3px rgba(112, 207, 195, .13);
}

.campo textarea {
    resize: vertical;
}

.modal-accoes {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
    margin-top: 25px;
}

/* FICHA DO CURSO */
.modal-ficha {
    max-width: 480px;
}

.ficha-conteudo {
    text-align: center;
}

.ficha-icone {
    width: 75px;
    height: 75px;
    border-radius: 18px;
    background: #e8f5f3;
    color: #193e53;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 35px;
    margin: 0 auto 15px;
}

.ficha-conteudo h2 {
    margin: 0 0 10px;
    color: #193e53;
}

.ficha-dados {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 13px;
    margin-top: 25px;
    text-align: left;
}

.ficha-dados div {
    background: #f6f9fa;
    padding: 14px;
    border-radius: 8px;
}

.ficha-dados span {
    display: block;
    color: #8995a5;
    font-size: 11px;
    margin-bottom: 7px;
}

.ficha-dados strong {
    color: #193e53;
    font-size: 13px;
}

.ficha-dados .ficha-descricao {
    grid-column: 1 / -1;
}

/* CONFIRMAÇÃO */
.modal-confirmacao {
    max-width: 420px;
    text-align: center;
}

.confirmacao-icone {
    width: 55px;
    height: 55px;
    border-radius: 50%;
    background: #fff0ed;
    color: #d65c50;
    font-size: 30px;
    font-weight: bold;
    display: flex;
    justify-content: center;
    align-items: center;
    margin: 0 auto 15px;
}

.modal-confirmacao h2 {
    color: #193e53;
    margin-bottom: 10px;
}

.modal-confirmacao p {
    color: #8995a5;
    font-size: 13px;
    line-height: 1.6;
}

.modal-confirmacao .modal-accoes {
    justify-content: center;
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
    .pagina-cursos {
        padding: 15px;
    }

    .cabecalho {
        align-items: flex-start;
        flex-direction: column;
    }

    .cartoes-resumo {
        grid-template-columns: 1fr;
    }

    .conteudo-cursos {
        padding: 15px;
    }

    .formulario-grid {
        grid-template-columns: 1fr;
    }

    .campo-completo {
        grid-column: auto;
    }

    .modal {
        padding: 20px;
    }

    .ficha-dados {
        grid-template-columns: 1fr;
    }

    .ficha-dados .ficha-descricao {
        grid-column: auto;
    }
}
</style>