

<script setup>
import { ref, computed, onMounted } from 'vue';
import api from '../services/api';

// Lista de alunos
const alunos = ref([]);

// Lista de professores
const professores = ref([]);

const carregando = ref(true);
const erro = ref('');

// Total de alunos
const totalAlunos = computed(() => alunos.value.length);

// Total de professores
const totalProfessores = computed(() => professores.value.length);

// Contagem por nível de ensino
const totalPrimario = computed(() =>
    alunos.value.filter(a => a.nivelEnsino === 'Primário').length
);

const totalICiclo = computed(() =>
    alunos.value.filter(a => a.nivelEnsino === 'I Ciclo').length
);

const totalIICiclo = computed(() =>
    alunos.value.filter(a => a.nivelEnsino === 'II Ciclo').length
);

// Calcular percentagem de cada nível
function percentagemNivel(total) {
    if (totalAlunos.value === 0) return 0;

    return Math.round((total / totalAlunos.value) * 100);
}

// Buscar alunos e professores
async function carregarDados() {
    carregando.value = true;
    erro.value = '';

    try {
        const [respostaAlunos, respostaProfessores] = await Promise.all([
            api.get('/alunos'),
            api.get('/professores')
        ]);

        alunos.value = respostaAlunos.data;
        professores.value = respostaProfessores.data;

    } catch (error) {
        console.error('Erro ao carregar dados:', error);
        erro.value = 'Não foi possível carregar os dados do Dashboard.';
    } finally {
        carregando.value = false;
    }
}

onMounted(() => {
    carregarDados();
});
</script>


<template>
    <section class="dashboard">

        <div class="cabecalho-dashboard">
            <div>
                <h2>Visão geral</h2>
                <p class="subtitle">Resumo da situação escolar</p>
            </div>

             <button class="btn-atualizar" @click="carregarDados">
                ↻ Atualizar dados
            </button>

             
          
        </div>

        <!-- CARTÕES PRINCIPAIS -->
        <div class="cards">

            <div class="card">
                <span>👨‍🎓</span>
                <h3>{{ carregando ? '...' : totalAlunos }}</h3>
                <p>Total de alunos</p>
            </div>


        <div class="card">
             <span>👨‍🏫</span>
            <h3>{{ carregando ? '...' : totalProfessores }}</h3>
            <p>Professores</p>
      </div>

            <div class="card">
                <span>🏫</span>
                <h3>0</h3>
                <p>Turmas</p>
            </div>

            <div class="card">
                <span>📋</span>
                <h3>0</h3>
                <p>Matrículas</p>
            </div>

        </div>

        <!-- INFORMAÇÕES -->
        <div class="info-section">

            <div class="info-card">
                <h3>Alunos por nível de ensino</h3>

                <p v-if="carregando" class="empty">
                    A carregar dados...
                </p>

                <p v-else-if="erro" class="erro">
                    {{ erro }}
                </p>

                <p v-else-if="totalAlunos === 0" class="empty">
                    Ainda não existem alunos registados.
                </p>

                <template v-else>

                    <!-- PRIMÁRIO -->
                    <div class="level">
                        <div class="level-info">
                            <p>Primário</p>
                            <strong>{{ totalPrimario }} alunos</strong>
                        </div>

                        <div class="progress">
                            <div
                                :style="{
                                    width: percentagemNivel(totalPrimario) + '%'
                                }"
                            ></div>
                        </div>

                        <small>{{ percentagemNivel(totalPrimario) }}%</small>
                    </div>

                    <!-- I CICLO -->
                    <div class="level">
                        <div class="level-info">
                            <p>I Ciclo</p>
                            <strong>{{ totalICiclo }} alunos</strong>
                        </div>

                        <div class="progress">
                            <div
                                :style="{
                                    width: percentagemNivel(totalICiclo) + '%'
                                }"
                            ></div>
                        </div>

                        <small>{{ percentagemNivel(totalICiclo) }}%</small>
                    </div>

                    <!-- II CICLO -->
                    <div class="level">
                        <div class="level-info">
                            <p>II Ciclo</p>
                            <strong>{{ totalIICiclo }} alunos</strong>
                        </div>

                        <div class="progress">
                            <div
                                :style="{
                                    width: percentagemNivel(totalIICiclo) + '%'
                                }"
                            ></div>
                        </div>

                        <small>{{ percentagemNivel(totalIICiclo) }}%</small>
                    </div>

                </template>
            </div>

            <!-- ACTIVIDADES -->
            <div class="info-card">
                <h3>Actividades recentes</h3>

                <p class="empty">
                    Ainda não existem actividades.
                </p>
            </div>

        </div>

    </section>
</template>

<style scoped>
.dashboard {
    padding: 30px;
}

.cabecalho-dashboard {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 15px;
    margin-bottom: 25px;
}

.dashboard h2 {
    margin-bottom: 8px;
    color: #263449;
}

.subtitle {
    color: #8995a5;
    font-size: 13px;
}

.btn-atualizar {
    padding: 10px 16px;
    background: #193e53;
    color: white;
    border: none;
    border-radius: 8px;
    cursor: pointer;
    font-size: 12px;
    transition: 0.2s;
}

.btn-atualizar:hover {
    background: #70cfc3;
    color: #193e53;
}

.cards {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 20px;
}

.card,
.info-card {
    background: white;
    padding: 22px;
    border-radius: 10px;
    box-shadow: 0 2px 10px #00000008;
}

.card span {
    font-size: 25px;
}

.card h3 {
    font-size: 27px;
    margin: 15px 0 5px;
    color: #2563eb;
}

.card p {
    color: #8995a5;
    font-size: 13px;
}

.info-section {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 20px;
    margin-top: 25px;
}

.info-card h3 {
    margin-bottom: 25px;
    font-size: 16px;
    color: #263449;
}

.level {
    margin-bottom: 22px;
}

.level-info {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 9px;
    gap: 10px;
}

.level-info p {
    font-size: 13px;
    color: #263449;
}

.level-info strong {
    font-size: 12px;
    color: #193e53;
}

.progress {
    height: 9px;
    background: #e8edf5;
    border-radius: 10px;
    overflow: hidden;
}

.progress div {
    height: 100%;
    background: #70cfc3;
    border-radius: 10px;
    transition: width 0.5s ease;
}

.level small {
    display: block;
    text-align: right;
    color: #8995a5;
    font-size: 11px;
    margin-top: 5px;
}

.empty {
    color: #8995a5;
    font-size: 13px;
}

.erro {
    color: #dc2626;
    font-size: 13px;
}

@media (max-width: 900px) {
    .cards {
        grid-template-columns: repeat(2, 1fr);
    }
}

@media (max-width: 650px) {
    .info-section {
        grid-template-columns: 1fr;
    }

    .dashboard {
        padding: 15px;
    }

    .cabecalho-dashboard {
        align-items: flex-start;
        flex-direction: column;
    }
}
</style>
