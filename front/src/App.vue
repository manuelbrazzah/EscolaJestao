
<script setup>
import Sidebar from './components/Sidebar.vue'
import Topbar from './components/Topbar.vue'
import { useRoute } from 'vue-router'

const route = useRoute()
</script>

<template>
    <!-- Paginas publicas -->
    <RouterView v-if="route.meta.publica" />

    <!-- Layout administrativo -->
    <div v-else class="app">
        <Sidebar />

        <main class="main-content">
            <header class="topbar-container">
                <Topbar
                    :titulo="route.meta.titulo || 'Painel Principal'"
                    :descricao="route.meta.descricao || 'Bem-vindo ao sistema Jasmy'"
                />
            </header>

            <section class="page-content">
                <RouterView />
            </section>
        </main>
    </div>
</template>

<style>
* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
}

html,
body,
#app {
    width: 100%;
    min-height: 100%;
}

body {
    font-family: Arial, sans-serif;
    background: #f3f6fa;
    color: #263449;
}

.app {
    display: flex;
    width: 100%;
    height: 100vh;
    overflow: hidden;
}

.main-content {
    display: flex;
    flex: 1;
    flex-direction: column;
    min-width: 0;
    height: 100vh;
    overflow: hidden;
    background: #f3f6fa;
}

.topbar-container {
    flex-shrink: 0;
    position: relative;
    z-index: 10;
}

.page-content {
    flex: 1;
    min-height: 0;
    overflow-y: auto;
    overflow-x: hidden;
    scrollbar-width: thin;
    scrollbar-color: #cbd5e1 transparent;
}

.page-content::-webkit-scrollbar {
    width: 7px;
}

.page-content::-webkit-scrollbar-thumb {
    background: #cbd5e1;
    border-radius: 10px;
}

@media (max-width: 650px) {
    .app {
        height: 100vh;
    }
}
</style>
