
<script setup>
import { onMounted } from 'vue';
import api from '../services/api';

onMounted(async () => {
    try {
        const response = await api.get('/ola');
        console.log(response.data);
    } catch (error) {
        console.error('Erro na comunicação:', error);
    }
});
</script>

<template>
    <section class="dashboard">
        <h2>Visão geral</h2>
        <p class="subtitle">Resumo da situação escolar</p>

        <div class="cards">
            <div class="card">
                <span>👨‍🎓</span>
                <h3>0</h3>
                <p>Total de alunos</p>
            </div>

            <div class="card">
                <span>👨‍🏫</span>
                <h3>0</h3>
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

        <div class="info-section">
            <div class="info-card">
                <h3>Alunos por nível de ensino</h3>

                <div class="level">
                    <p>Primário</p>
                    <div class="progress">
                        <div style="width: 75%"></div>
                    </div>
                </div>

                <div class="level">
                    <p>I Ciclo</p>
                    <div class="progress">
                        <div style="width: 55%"></div>
                    </div>
                </div>

                <div class="level">
                    <p>II Ciclo</p>
                    <div class="progress">
                        <div style="width: 35%"></div>
                    </div>
                </div>
            </div>

            <div class="info-card">
                <h3>Actividades recentes</h3>
                <p class="empty">Ainda não existem actividades.</p>
            </div>
        </div>
    </section>
</template>

<style scoped>
.dashboard {
    padding: 30px;
}

.dashboard h2 {
    margin-bottom: 8px;
    color: #263449;
}

.subtitle {
    color: #8995a5;
    font-size: 13px;
    margin-bottom: 25px;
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
    margin-bottom: 20px;
}

.level p {
    font-size: 13px;
    margin-bottom: 8px;
}

.progress {
    height: 9px;
    background: #e8edf5;
    border-radius: 10px;
    overflow: hidden;
}

.progress div {
    height: 100%;
    background: #2563eb;
    border-radius: 10px;
}

.empty {
    color: #8995a5;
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
}
</style>
