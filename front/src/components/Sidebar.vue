
<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'

const perfil = ref(localStorage.getItem('perfil'))
const router = useRouter()

const menuItems = [
    { nome: 'Painel', icone: '▦', rota: '/' },
    { nome: 'Alunos', icone: '👨‍🎓', rota: '/alunos' },
    { nome: 'Matrículas', icone: '📋', rota: '/matriculas' },
    { nome: 'Turmas', icone: '🏫', rota: '/turmas' },
    { nome: 'Trabalhadores', icone: '👨‍💼', rota: '/trabalhadores' },
    { nome: 'Cursos', icone: '🎓', rota: '/cursos' },
    { nome: 'Preçário', icone: '💵', rota: '/precario' },
    { nome: 'Disciplinas', icone: '📚', rota: '/disciplinas' },
    { nome: 'Pagamentos', icone: '💰', rota: '/pagamentos' }
]

const menuSistema = computed(() => {
    const itens = [
        { nome: 'Definições', icone: '⚙️', rota: '/definicoes' }
    ]

    if (perfil.value === 'ADMIN') {
        itens.unshift({
            nome: 'Gestão de Utilizadores',
            icone: '👥',
            rota: '/usuarios'
        })
    }

    return itens
})

const terminarSessao = () => {
    localStorage.removeItem('token')
    localStorage.removeItem('perfil')
    router.push('/login')
}
</script>

<template>
    <aside class="sidebar">

        <!-- LOGO -->
        <div class="logo">
            <h2>🎓 JASMY</h2>
            <span>Gestão Escolar</span>
        </div>

        <!-- MENU COM ROLAGEM INDEPENDENTE -->
        <nav class="sidebar-nav">
            <p class="menu-title">MENU PRINCIPAL</p>

            <router-link
                v-for="item in menuItems"
                :key="item.rota"
                :to="item.rota"
                class="menu-link"
                active-class="active"
                exact-active-class="active"
            >
                <span class="menu-icon">{{ item.icone }}</span>
                <span>{{ item.nome }}</span>
            </router-link>

            <p class="menu-title">SISTEMA</p>

            <router-link
                v-for="item in menuSistema"
                :key="item.rota"
                :to="item.rota"
                class="menu-link"
                active-class="active"
                exact-active-class="active"
            >
                <span class="menu-icon">{{ item.icone }}</span>
                <span>{{ item.nome }}</span>
            </router-link>
        </nav>

        <!-- TERMINAR SESSAO -->
        <div class="sidebar-footer">
            <button
                @click="terminarSessao"
                class="logout-button"
            >
                <span class="logout-icon">↪</span>
                <span>Terminar Sessão</span>
            </button>
        </div>

    </aside>
</template>

<style scoped>
.sidebar {
    width: 250px;
    height: 100vh;
    position: relative;
    flex-shrink: 0;

    display: flex;
    flex-direction: column;

    background: #172b4d;
    color: white;
    padding: 25px 15px 15px;
    overflow: hidden;
}

.logo {
    flex-shrink: 0;
    text-align: center;
    margin-bottom: 25px;
}

.logo h2 {
    font-size: 25px;
    letter-spacing: 2px;
}

.logo span {
    display: block;
    margin-top: 5px;
    color: #aab8cc;
    font-size: 12px;
}

.sidebar-nav {
    flex: 1;
    min-height: 0;
    overflow-y: auto;
    overflow-x: hidden;
    padding-bottom: 15px;

    scrollbar-width: thin;
    scrollbar-color: #405575 transparent;
}

.sidebar-nav::-webkit-scrollbar {
    width: 5px;
}

.sidebar-nav::-webkit-scrollbar-thumb {
    background: #405575;
    border-radius: 10px;
}

.menu-title {
    color: #8fa1bb;
    font-size: 11px;
    font-weight: 600;
    letter-spacing: 1px;
    margin: 20px 10px 12px;
}

.menu-link {
    display: flex;
    align-items: center;
    gap: 12px;
    color: #dce5f1;
    text-decoration: none;
    padding: 13px;
    border-radius: 8px;
    margin-bottom: 5px;
    font-size: 14px;
    transition: all 0.2s ease;
}

.menu-icon {
    width: 22px;
    flex-shrink: 0;
    text-align: center;
    font-size: 17px;
}

.menu-link:hover {
    background: rgba(255, 255, 255, 0.08);
    color: white;
}

.menu-link.active {
    background: #2563eb;
    color: white;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
}

.sidebar-footer {
    flex-shrink: 0;
    padding-top: 12px;
    border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.logout-button {
    display: flex;
    align-items: center;
    gap: 12px;
    width: 100%;
    padding: 12px;
    border: 1px solid rgba(248, 113, 113, 0.15);
    border-radius: 10px;
    background: rgba(248, 113, 113, 0.07);
    color: #fca5a5;
    font-size: 14px;
    font-weight: 500;
    text-align: left;
    cursor: pointer;
    transition: all 0.25s ease;
}

.logout-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 30px;
    height: 30px;
    border-radius: 8px;
    background: rgba(248, 113, 113, 0.12);
    font-size: 20px;
}

.logout-button:hover {
    background: rgba(220, 38, 38, 0.2);
    border-color: rgba(248, 113, 113, 0.35);
    color: #fff;
}

.logout-button:hover .logout-icon {
    background: #dc2626;
    color: white;
}

@media (max-width: 650px) {
    .sidebar {
        width: 100%;
        height: auto;
        max-height: 45vh;
    }
}
</style>
