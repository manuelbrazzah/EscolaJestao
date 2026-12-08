
<script setup>
const menuItems = [
    { nome: 'Painel', icone: '▦', rota: '/' },
    { nome: 'Alunos', icone: '👨‍🎓', rota: '/alunos' },
    { nome: 'Matrículas', icone: '📋', rota: '/matriculas' },
    { nome: 'Turmas', icone: '🏫', rota: '/turmas' },
    { nome: 'Professores', icone: '👨‍🏫', rota: '/professores' },
    { nome: 'Cursos', icone: '🎓', rota: '/cursos' },
    { nome: 'Preçário', icone: '💵', rota: '/precario' },
    { nome: 'Disciplinas', icone: '📚', rota: '/disciplinas' },
    { nome: 'Pagamentos', icone: '💰', rota: '/pagamentos' }
];
</script>

<template>
    <aside class="sidebar">
        <div class="logo">
            <h2>🎓 JASMY</h2>
            <span>Gestão Escolar</span>
        </div>

        <nav>
            <p class="menu-title">MENU PRINCIPAL</p>

            <router-link
                v-for="item in menuItems"
                :key="item.rota"
                :to="item.rota"
                class="menu-link"
                active-class="active"
                exact-active-class="active"
            >
                <span>{{ item.icone }}</span>
                {{ item.nome }}
            </router-link>

            <p class="menu-title">SISTEMA</p>

            <router-link to="/definicoes" class="menu-link" active-class="active">
                <span>⚙️</span>
                Definições
            </router-link>
        </nav>
    </aside>
</template>

<style scoped>
.sidebar {
    width: 250px;
    min-height: 100vh;
    background: #172b4d;
    color: white;
    padding: 25px 15px;
    flex-shrink: 0;
}

.logo {
    text-align: center;
    margin-bottom: 40px;
}

.logo h2 {
    font-size: 25px;
    letter-spacing: 2px;
}

.logo span {
    color: #aab8cc;
    font-size: 12px;
}

.menu-title {
    color: #8fa1bb;
    font-size: 11px;
    margin: 20px 10px 12px;
}

.menu-link {
    display: flex;
    align-items: center;
    gap: 10px;
    color: #dce5f1;
    text-decoration: none;
    padding: 13px;
    border-radius: 7px;
    margin-bottom: 5px;
    font-size: 14px;
}

.menu-link:hover,
.menu-link.active {
    background: #2563eb;
    color: white;
}
</style>
